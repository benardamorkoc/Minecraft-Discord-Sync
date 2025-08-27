# MinecraftDiscordSync

A simple and lightweight Minecraft plugin that synchronizes server events with Discord using webhooks.

## Features

- 📝 **Chat Synchronization**: Send Minecraft chat messages to Discord
- 👋 **Join/Leave Notifications**: Notify Discord when players join or leave
- 🟢 **Server Status**: Send notifications when server starts or stops
- ⚙️ **Fully Configurable**: All messages and features can be customized via config
- 🔧 **Wide Compatibility**: Supports Minecraft 1.8 to latest versions
- 🚀 **Lightweight**: Minimal resource usage and dependencies

## Installation

1. Download the latest JAR file from [Releases](https://github.com/benardamorkoc/Minecraft-Discord-Sync/releases)
2. Place the JAR file in your server's `plugins` folder
3. Restart your server to generate the configuration files
4. Configure your Discord webhook URL in `plugins/MinecraftDiscordSync/config.yml`
5. Reload the plugin or restart your server

## Discord Setup

### Basic Setup (Single Webhook)
1. Go to your Discord server settings
2. Navigate to **Integrations** → **Webhooks**
3. Click **Create Webhook** or **New Webhook**
4. Choose the channel where you want messages to appear
5. Copy the **Webhook URL**
6. Paste the URL in the `discord.webhook-url` field in your config file

### Advanced Setup (Multiple Webhooks)
You can configure separate webhooks for different types of messages:

1. Create multiple webhooks in different Discord channels
2. Configure each webhook URL in the specific sections:
   - `discord.webhooks.chat` - For player chat messages
   - `discord.webhooks.join-leave` - For player join/leave notifications
   - `discord.webhooks.server-status` - For server start/stop messages

If any specific webhook is left empty, the plugin will use the main `webhook-url` as a fallback.

## Configuration

The plugin generates a `config.yml` file with the following structure:

```yaml
# Discord Webhook Configuration
discord:
  # Main webhook URL (fallback)
  webhook-url: "https://discord.com/api/webhooks/YOUR_MAIN_WEBHOOK_URL_HERE"
  
  # Specific webhooks for different features (optional)
  webhooks:
    chat: ""  # Leave empty to use main webhook
    join-leave: "https://discord.com/api/webhooks/YOUR_JOIN_LEAVE_WEBHOOK"
    server-status: "https://discord.com/api/webhooks/YOUR_STATUS_WEBHOOK"

# Feature Toggles
features:
  chat-sync: true
  join-leave-messages: true
  server-status: true

# Customizable Message Formats
messages:
  chat-format: "**{player}**: {message}"
  join-format: "✅ **{player}** joined the server! ({players}/{max_players})"
  leave-format: "❌ **{player}** left the server! ({players}/{max_players})"
  server-start: "🟢 **{server}** server is now **ONLINE**! ({players}/{max_players})"
  server-stop: "🔴 **{server}** server is now **OFFLINE**!"
```

### Available Placeholders

- `{player}` - Player name
- `{displayname}` - Player display name (with formatting)
- `{message}` - Chat message content
- `{server}` - Server name
- `{players}` - Current online players count
- `{max_players}` - Maximum server capacity

## Building from Source

### Requirements

- Java 8 or higher
- Maven 3.6.0 or higher

### Build Steps

```bash
git clone https://github.com/benardamorkoc/Minecraft-Discord-Sync.git
cd MinecraftDiscordSync
mvn clean package
```

The compiled JAR will be located in the `target` directory.

## Compatibility

- **Minecraft Versions**: 1.8.x - 1.20.x (and future versions)
- **Server Software**: Spigot, Paper, Bukkit, and other Bukkit-based servers
- **Java Version**: Java 8 or higher

## Permissions

This plugin does not require any specific permissions. All players can trigger Discord notifications through normal gameplay (chatting, joining, leaving).

## Support

If you encounter any issues or have suggestions:

1. Check the [Issues](https://github.com/benardamorkoc/Minecraft-Discord-Sync/issues) page
2. Create a new issue with detailed information about your problem
3. Include your server version, plugin version, and relevant error messages

## Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues for bugs and feature requests.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Changelog

### Version 1.0.0
- Initial release
- Chat synchronization to Discord
- Join/leave notifications
- Server status notifications
- Full configuration support
- Multi-version compatibility (1.8 to latest)