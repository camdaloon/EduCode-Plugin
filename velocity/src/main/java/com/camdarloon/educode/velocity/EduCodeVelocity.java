package com.camdarloon.educode.velocity;

import com.camdarloon.educode.common.EduCodeClient;
import com.camdarloon.educode.common.EduGeyserReader;
import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

@Plugin(id = "educode", name = "EduCode", version = "1.0.0-beta", authors = {"camdaloon"})
public final class EduCodeVelocity {
    private final ProxyServer proxy;
    private final Logger logger;
    private final Path dataDirectory;
    private EduCodeClient client;
    private String lastSnapshot = "";

    @Inject
    public EduCodeVelocity(ProxyServer proxy, Logger logger, @DataDirectory Path dataDirectory) {
        this.proxy = proxy;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        try {
            client = new EduCodeClient(dataDirectory);
        } catch (IOException ex) {
            logger.error("Could not load EduCode configuration.", ex);
            return;
        }
        CommandMeta meta = proxy.getCommandManager().metaBuilder("educode").plugin(this).build();
        proxy.getCommandManager().register(meta, new SimpleCommand() {
            @Override
            public void execute(Invocation invocation) {
                CommandSource source = invocation.source();
                String[] args = invocation.arguments();
                if (args.length != 1) {
                    source.sendMessage(Component.text("Usage: /educode connect|disconnect"));
                    return;
                }
                if (args[0].equalsIgnoreCase("connect")) {
                    source.sendMessage(Component.text("Starting EduCode connection..."));
                    proxy.getScheduler().buildTask(EduCodeVelocity.this, () -> startPairing(source)).schedule();
                    return;
                }
                if (args[0].equalsIgnoreCase("disconnect")) {
                    source.sendMessage(Component.text("Disconnecting EduCode..."));
                    proxy.getScheduler().buildTask(EduCodeVelocity.this, () -> disconnect(source)).schedule();
                    return;
                }
                source.sendMessage(Component.text("Usage: /educode connect|disconnect"));
            }

            @Override
            public boolean hasPermission(Invocation invocation) {
                String[] args = invocation.arguments();
                String permission = args.length == 1 && args[0].equalsIgnoreCase("disconnect") ? "educode.disconnect" : "educode.connect";
                return invocation.source().hasPermission(permission);
            }
        });
        proxy.getScheduler().buildTask(this, this::monitor).repeat(Duration.ofSeconds(10)).schedule();
    }

    private void startPairing(CommandSource source) {
        try {
            EduCodeClient.Pairing pairing = client.startPairing("Velocity Proxy");
            source.sendMessage(Component.text("Pairing code: " + pairing.code()));
            source.sendMessage(Component.text("In Discord, run: /educode connect code:" + pairing.code()));
            for (int i = 0; i < 120; i++) {
                String token = client.pollPairing(pairing.code());
                if (token != null && !token.isBlank()) {
                    client.saveToken(token);
                    source.sendMessage(Component.text("EduCode connected successfully!"));
                    monitor();
                    return;
                }
                Thread.sleep(5000);
            }
            source.sendMessage(Component.text("Pairing timed out. Run /educode connect again."));
        } catch (Exception ex) {
            source.sendMessage(Component.text("EduCode connection failed: " + ex.getMessage()));
            logger.warn("Pairing failed.", ex);
        }
    }

    private void disconnect(CommandSource source) {
        try {
            client.disconnect();
            lastSnapshot = "";
            source.sendMessage(Component.text("EduCode disconnected. This Minecraft server is no longer linked to Discord."));
        } catch (Exception ex) {
            source.sendMessage(Component.text("EduCode disconnect failed: " + ex.getMessage()));
            logger.warn("Disconnect failed.", ex);
        }
    }

    private void monitor() {
        try {
            Path file = EduGeyserReader.locate(Path.of("").toAbsolutePath());
            if (file == null || client == null || client.token().isBlank()) return;
            List<EduGeyserReader.JoinCode> codes = EduGeyserReader.read(file);
            String snapshot = codes.toString();
            if (codes.isEmpty() || snapshot.equals(lastSnapshot)) return;
            client.publishCodes(codes);
            lastSnapshot = snapshot;
            logger.info("EduGeyser join-code update sent to EduCode.");
        } catch (Exception ex) {
            logger.warn("Could not check EduGeyser join codes: {}", ex.getMessage());
        }
    }
}
