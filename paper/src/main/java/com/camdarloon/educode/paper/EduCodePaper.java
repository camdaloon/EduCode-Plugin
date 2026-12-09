package com.camdarloon.educode.paper;

import com.camdarloon.educode.common.EduCodeClient;
import com.camdarloon.educode.common.EduGeyserReader;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public final class EduCodePaper extends JavaPlugin implements CommandExecutor {
    private EduCodeClient client;
    private Path sessionFile;
    private String lastSnapshot = "";

    @Override
    public void onEnable() {
        try {
            client = new EduCodeClient(getDataFolder().toPath());
        } catch (IOException ex) {
            getLogger().severe("Could not load EduCode configuration: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getCommand("educode").setExecutor(this);
        getServer().getScheduler().runTaskTimerAsynchronously(this, this::monitor, 100L, 200L);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            sender.sendMessage("§eUsage: /educode connect|disconnect");
            return true;
        }
        if (args[0].equalsIgnoreCase("disconnect")) {
            if (!sender.hasPermission("educode.disconnect")) {
                sender.sendMessage("§cYou do not have permission to disconnect this server.");
                return true;
            }
            sender.sendMessage("§eDisconnecting EduCode...");
            getServer().getScheduler().runTaskAsynchronously(this, () -> {
                try {
                    client.disconnect();
                    lastSnapshot = "";
                    Bukkit.getScheduler().runTask(this, () -> sender.sendMessage("§aEduCode disconnected. This Minecraft server is no longer linked to Discord."));
                } catch (Exception ex) {
                    Bukkit.getScheduler().runTask(this, () -> sender.sendMessage("§cEduCode disconnect failed: " + ex.getMessage()));
                    getLogger().warning("Disconnect failed: " + ex.getMessage());
                }
            });
            return true;
        }
        if (!args[0].equalsIgnoreCase("connect")) {
            sender.sendMessage("§eUsage: /educode connect|disconnect");
            return true;
        }
        if (!sender.hasPermission("educode.connect")) {
            sender.sendMessage("§cYou do not have permission to connect this server.");
            return true;
        }
        sender.sendMessage("§eStarting EduCode connection...");
        getServer().getScheduler().runTaskAsynchronously(this, () -> {
            try {
                EduCodeClient.Pairing pairing = client.startPairing(getServer().getName());
                Bukkit.getScheduler().runTask(this, () -> sender.sendMessage("§aPairing code: §f" + pairing.code()));
                Bukkit.getScheduler().runTask(this, () -> sender.sendMessage("§eIn Discord, run: §f/educode connect code:" + pairing.code()));
                for (int i = 0; i < 120; i++) {
                    String token = client.pollPairing(pairing.code());
                    if (token != null && !token.isBlank()) {
                        client.saveToken(token);
                        Bukkit.getScheduler().runTask(this, () -> sender.sendMessage("§aEduCode connected successfully!"));
                        monitor();
                        return;
                    }
                    Thread.sleep(5000);
                }
                Bukkit.getScheduler().runTask(this, () -> sender.sendMessage("§cPairing timed out. Run /educode connect again."));
            } catch (Exception ex) {
                Bukkit.getScheduler().runTask(this, () -> sender.sendMessage("§cEduCode connection failed: " + ex.getMessage()));
                getLogger().warning("Pairing failed: " + ex.getMessage());
            }
        });
        return true;
    }

    private void monitor() {
        try {
            Path located = EduGeyserReader.locate(Path.of("").toAbsolutePath());
            if (located == null) return;
            sessionFile = located;
            List<EduGeyserReader.JoinCode> codes = EduGeyserReader.read(sessionFile);
            String snapshot = codes.toString();
            if (codes.isEmpty() || snapshot.equals(lastSnapshot) || client.token().isBlank()) return;
            client.publishCodes(codes);
            lastSnapshot = snapshot;
            getLogger().info("EduGeyser join-code update sent to EduCode.");
        } catch (Exception ex) {
            getLogger().warning("Could not check EduGeyser join codes: " + ex.getMessage());
        }
    }
}
