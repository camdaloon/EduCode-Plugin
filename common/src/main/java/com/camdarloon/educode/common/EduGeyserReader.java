package com.camdarloon.educode.common;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class EduGeyserReader {
    private static final String[] SYMBOLS = {
        "Book", "Balloon", "Rail", "Alex", "Cookie", "Fish", "Agent", "Cake", "Pickaxe",
        "WaterBucket", "Steve", "Apple", "Carrot", "Panda", "Sign", "Potion", "Map", "Llama"
    };
    private static final Pattern PASSCODE = Pattern.compile("(?m)^\\s*passcode:\\s*\"?([0-9,]+)\"?\\s*$");
    private static final Pattern SERVER_TOKEN = Pattern.compile("(?m)^\\s*server-token:\\s*\"?([^\"\\r\\n]+)\"?\\s*$");

    private static final Pattern CONNECTION_NUMBER = Pattern.compile("(?m)^\\s*(?:connection-id|id|number):\\s*\"?([0-9]{10,18})\"?\\s*$");
    private static final Pattern ACCOUNT_ID = Pattern.compile("(?m)^\\s*(?:pmid|account-id|accountId):\\s*\"?([0-9a-fA-F]{32})\"?\\s*$");

    public static Path locate(Path serverRoot) {
        List<Path> candidates = List.of(
            serverRoot.resolve("plugins/geyser/education/sessions_joincode.yml"),
            serverRoot.resolve("plugins/geyser/extensions/edu/sessions_joincode.yml"),
            serverRoot.resolve("plugins/Geyser-Velocity/education/sessions_joincode.yml"),
            serverRoot.resolve("plugins/Geyser-Velocity/extensions/edu/sessions_joincode.yml"),
            serverRoot.resolve("plugins/Geyser-Spigot/education/sessions_joincode.yml"),
            serverRoot.resolve("plugins/Geyser-Spigot/extensions/edu/sessions_joincode.yml"),
            serverRoot.resolve("plugins/Geyser/education/sessions_joincode.yml"),
            serverRoot.resolve("plugins/Geyser/extensions/edu/sessions_joincode.yml")
        );
        return candidates.stream().filter(Files::isRegularFile).findFirst().orElse(null);
    }

    public static List<JoinCode> read(Path file) throws IOException {
        if (file == null || !Files.isRegularFile(file)) return List.of();
        String yaml = Files.readString(file, StandardCharsets.UTF_8);
        String connectionId = readConnectionId(file.getParent());
        String[] entries = yaml.split("(?m)^\\s{2}-\\s+");
        List<JoinCode> result = new ArrayList<>();
        for (String entry : entries) {
            Matcher passcodeMatcher = PASSCODE.matcher(entry);
            Matcher tokenMatcher = SERVER_TOKEN.matcher(entry);
            if (!passcodeMatcher.find() || !tokenMatcher.find()) continue;
            String passcode = passcodeMatcher.group(1);
            List<String> symbols = new ArrayList<>();
            boolean valid = true;
            for (String part : passcode.split(",")) {
                try {
                    int index = Integer.parseInt(part.trim());
                    if (index < 0 || index >= SYMBOLS.length) {
                        valid = false;
                        break;
                    }
                    symbols.add(SYMBOLS[index]);
                } catch (NumberFormatException ex) {
                    valid = false;
                    break;
                }
            }
            if (!valid || symbols.isEmpty()) continue;
            String link = "https://education.minecraft.net/joinworld/" +
                Base64.getEncoder().encodeToString(passcode.getBytes(StandardCharsets.UTF_8));
            result.add(new JoinCode(List.copyOf(symbols), link, connectionId));
        }
        return List.copyOf(result);
    }

    private static String readConnectionId(Path geyserDirectory) throws IOException {
        Path root = geyserDirectory;
        Path file = null;
        for (int i = 0; i < 4 && root != null; i++, root = root.getParent()) {
            Path candidate = root.resolve("nethernet/connection-id.yml");
            if (Files.isRegularFile(candidate)) {
                file = candidate;
                break;
            }
        }
        if (file == null) return "";
        String yaml = Files.readString(file, StandardCharsets.UTF_8);
        Matcher number = CONNECTION_NUMBER.matcher(yaml);
        Matcher account = ACCOUNT_ID.matcher(yaml);
        if (!number.find() || !account.find()) return "";
        return number.group(1) + account.group(1).toLowerCase();
    }

    public record JoinCode(List<String> symbols, String shareLink, String connectionId) {}
}
