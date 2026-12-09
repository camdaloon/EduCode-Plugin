package com.camdarloon.educode.common;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Properties;

public final class EduCodeClient {
    private static final String DEFAULT_API = "https://educode.camdarloo8.workers.dev";
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Path configPath;
    private final Properties properties = new Properties();

    public EduCodeClient(Path dataDirectory) throws IOException {
        Files.createDirectories(dataDirectory);
        configPath = dataDirectory.resolve("config.properties");
        if (Files.exists(configPath)) {
            try (var input = Files.newInputStream(configPath)) {
                properties.load(input);
            }
        }
        if (properties.getProperty("api-url") == null) {
            properties.setProperty("api-url", DEFAULT_API);
            save();
        }
    }

    public synchronized String token() {
        return properties.getProperty("connector-token", "");
    }

    public synchronized void saveToken(String token) throws IOException {
        properties.setProperty("connector-token", token);
        save();
    }


    public synchronized void disconnect() throws IOException, InterruptedException {
        String currentToken = token();
        if (currentToken.isBlank()) return;
        HttpRequest request = HttpRequest.newBuilder(uri("/api/connect/disconnect"))
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", "Bearer " + currentToken)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("EduCode returned HTTP " + response.statusCode());
        properties.remove("connector-token");
        save();
    }

    public Pairing startPairing(String serverName) throws IOException, InterruptedException {
        String body = "{\"serverName\":\"" + escape(serverName) + "\"}";
        HttpRequest request = HttpRequest.newBuilder(uri("/api/connect/start"))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("EduCode returned HTTP " + response.statusCode());
        String code = jsonString(response.body(), "code");
        if (code == null) throw new IOException("EduCode returned an invalid pairing response.");
        return new Pairing(code);
    }

    public String pollPairing(String code) throws IOException, InterruptedException {
        String encoded = URLEncoder.encode(code, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder(uri("/api/connect/status?code=" + encoded))
                .timeout(Duration.ofSeconds(15))
                .GET().build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("EduCode returned HTTP " + response.statusCode());
        if (response.body().contains("\"status\":\"pending\"")) return null;
        if (response.body().contains("\"status\":\"expired\"")) throw new IOException("The pairing code expired.");
        return jsonString(response.body(), "token");
    }

    public void publishCodes(List<EduGeyserReader.JoinCode> codes) throws IOException, InterruptedException {
        if (codes.isEmpty() || token().isBlank()) return;
        StringBuilder body = new StringBuilder("{\"codes\":[");
        for (int i = 0; i < codes.size(); i++) {
            if (i > 0) body.append(',');
            EduGeyserReader.JoinCode code = codes.get(i);
            body.append("{\"symbols\":[");
            for (int j = 0; j < code.symbols().size(); j++) {
                if (j > 0) body.append(',');
                body.append('\"').append(escape(code.symbols().get(j))).append('\"');
            }
            body.append("],\"link\":\"").append(escape(code.shareLink())).append("\",\"connectionId\":\"").append(escape(code.connectionId())).append("\"}");
        }
        body.append("]}");
        HttpRequest request = HttpRequest.newBuilder(uri("/api/join-code"))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + token())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("EduCode returned HTTP " + response.statusCode());
    }

    private URI uri(String path) {
        return URI.create(properties.getProperty("api-url", DEFAULT_API).replaceAll("/+$", "") + path);
    }

    private synchronized void save() throws IOException {
        try (var output = Files.newOutputStream(configPath)) {
            properties.store(output, null);
        }
    }

    private static String jsonString(String json, String key) {
        var matcher = java.util.regex.Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"\\\\]*(?:\\\\.[^\"\\\\]*)*)\"").matcher(json);
        if (!matcher.find()) return null;
        return matcher.group(1).replace("\\/", "/").replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    public record Pairing(String code) {}
}
