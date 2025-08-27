package arda.morkoc;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;

public class MinecraftDiscordSync extends JavaPlugin implements Listener {

    private String chatWebhookUrl;
    private String joinLeaveWebhookUrl;
    private String serverStatusWebhookUrl;
    private boolean chatSyncEnabled;
    private boolean joinLeaveEnabled;
    private boolean serverStatusEnabled;
    private String chatFormat;
    private String joinFormat;
    private String leaveFormat;
    private String serverStartFormat;
    private String serverStopFormat;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfig();

        getServer().getPluginManager().registerEvents(this, this);

        if (serverStatusEnabled && serverStatusWebhookUrl != null && !serverStatusWebhookUrl.isEmpty()) {
            sendDiscordMessage(serverStatusWebhookUrl, serverStartFormat
                    .replace("{server}", getServer().getName())
                    .replace("{players}", String.valueOf(getServer().getOnlinePlayers().size()))
                    .replace("{max_players}", String.valueOf(getServer().getMaxPlayers())));
        }

        getLogger().info("MinecraftDiscordSync has been enabled!");
    }

    @Override
    public void onDisable() {
        if (serverStatusEnabled && serverStatusWebhookUrl != null && !serverStatusWebhookUrl.isEmpty()) {
            sendDiscordMessage(serverStatusWebhookUrl, serverStopFormat
                    .replace("{server}", getServer().getName())
                    .replace("{players}", String.valueOf(getServer().getOnlinePlayers().size()))
                    .replace("{max_players}", String.valueOf(getServer().getMaxPlayers())));
        }

        getLogger().info("MinecraftDiscordSync has been disabled!");
    }

    private void loadConfig() {
        reloadConfig();
        chatWebhookUrl = getConfig().getString("discord.webhooks.chat", "");
        joinLeaveWebhookUrl = getConfig().getString("discord.webhooks.join-leave", "");
        serverStatusWebhookUrl = getConfig().getString("discord.webhooks.server-status", "");

        // Fallback to main webhook if specific ones are not set
        String mainWebhookUrl = getConfig().getString("discord.webhook-url", "");
        if (chatWebhookUrl.isEmpty()) chatWebhookUrl = mainWebhookUrl;
        if (joinLeaveWebhookUrl.isEmpty()) joinLeaveWebhookUrl = mainWebhookUrl;
        if (serverStatusWebhookUrl.isEmpty()) serverStatusWebhookUrl = mainWebhookUrl;

        chatSyncEnabled = getConfig().getBoolean("features.chat-sync", true);
        joinLeaveEnabled = getConfig().getBoolean("features.join-leave-messages", true);
        serverStatusEnabled = getConfig().getBoolean("features.server-status", true);

        chatFormat = ChatColor.translateAlternateColorCodes('&',
                getConfig().getString("messages.chat-format", "**{player}**: {message}"));
        joinFormat = ChatColor.translateAlternateColorCodes('&',
                getConfig().getString("messages.join-format", "✅ **{player}** joined the server! ({players}/{max_players})"));
        leaveFormat = ChatColor.translateAlternateColorCodes('&',
                getConfig().getString("messages.leave-format", "❌ **{player}** left the server! ({players}/{max_players})"));
        serverStartFormat = ChatColor.translateAlternateColorCodes('&',
                getConfig().getString("messages.server-start", "🟢 **{server}** server is now **ONLINE**! ({players}/{max_players})"));
        serverStopFormat = ChatColor.translateAlternateColorCodes('&',
                getConfig().getString("messages.server-stop", "🔴 **{server}** server is now **OFFLINE**!"));
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        if (!chatSyncEnabled || chatWebhookUrl == null || chatWebhookUrl.isEmpty()) {
            return;
        }

        Player player = event.getPlayer();
        String message = event.getMessage();

        // Clean message from color codes for Discord
        String cleanMessage = ChatColor.stripColor(message);

        String discordMessage = chatFormat
                .replace("{player}", player.getName())
                .replace("{message}", cleanMessage)
                .replace("{displayname}", player.getDisplayName());

        new BukkitRunnable() {
            @Override
            public void run() {
                sendDiscordMessage(chatWebhookUrl, discordMessage);
            }
        }.runTaskAsynchronously(this);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!joinLeaveEnabled || joinLeaveWebhookUrl == null || joinLeaveWebhookUrl.isEmpty()) {
            return;
        }

        Player player = event.getPlayer();
        String discordMessage = joinFormat
                .replace("{player}", player.getName())
                .replace("{displayname}", player.getDisplayName())
                .replace("{players}", String.valueOf(getServer().getOnlinePlayers().size()))
                .replace("{max_players}", String.valueOf(getServer().getMaxPlayers()));

        new BukkitRunnable() {
            @Override
            public void run() {
                sendDiscordMessage(joinLeaveWebhookUrl, discordMessage);
            }
        }.runTaskAsynchronously(this);
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        if (!joinLeaveEnabled || joinLeaveWebhookUrl == null || joinLeaveWebhookUrl.isEmpty()) {
            return;
        }

        Player player = event.getPlayer();

        new BukkitRunnable() {
            @Override
            public void run() {
                String discordMessage = leaveFormat
                        .replace("{player}", player.getName())
                        .replace("{displayname}", player.getDisplayName())
                        .replace("{players}", String.valueOf(getServer().getOnlinePlayers().size() - 1))
                        .replace("{max_players}", String.valueOf(getServer().getMaxPlayers()));

                sendDiscordMessage(joinLeaveWebhookUrl, discordMessage);
            }
        }.runTaskAsynchronously(this);
    }

    private void sendDiscordMessage(String webhookUrl, String message) {
        try {
            URL url = new URL(webhookUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            String jsonPayload = String.format("{\"content\": \"%s\"}",
                    message.replace("\"", "\\\"").replace("\n", "\\n"));

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                getLogger().warning("Failed to send Discord message. Response code: " + responseCode);
            }

            connection.disconnect();

        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Error sending Discord message: " + e.getMessage(), e);
        }
    }
}