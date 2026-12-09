# EduCode-Plugin

[![Modrinth Downloads](https://img.shields.io/modrinth/dt/educode?logo=modrinth&label=Modrinth%20downloads)](https://modrinth.com/plugin/educode)
[![CurseForge Downloads](https://img.shields.io/curseforge/dt/1864388?logo=curseforge&label=CurseForge%20downloads)](https://www.curseforge.com/minecraft/bukkit-plugins/educode)

EduCode-Plugin connects Minecraft Education join-code updates from EduGeyser to a Discord channel through the EduCode Discord bot.

[**Invite EduCode to your Discord server.**](https://discord.com/oauth2/authorize?client_id=1575255117597253844)

**Status: Beta.** EduCode-Plugin has working Paper and Velocity builds and has been tested with a live server. Compatibility can vary with server software and Geyser/EduGeyser versions, so please report issues before relying on it for critical announcements.

## Features

- Supports Paper and Velocity through separate plugin JARs.
- Detects changes to locally saved EduGeyser join-code registrations.
- Posts the Education symbol images and the server's Connection ID to Discord.
- Replaces the previous announcement when the join-code data changes.
- Supports reconnecting and disconnecting a Minecraft server.
- Includes a Discord command to resend the most recently saved announcement.

The announcement does not include the Minecraft Education share link.

## Requirements

- Java 21 or newer.
- A Paper server or Velocity proxy.
- Geyser and EduGeyser installed on the same server software where the EduCode connector is installed.
- At least one active Education join-code registration in EduGeyser.
- The EduCode Discord bot invited to your Discord server.
- Outbound HTTPS access from the Minecraft host.

The connector reads EduGeyser's local session file. It checks the standard `education/sessions_joincode.yml` location and the older `extensions/edu/sessions_joincode.yml` location in the supported Geyser plugin folders.

## Downloads

GitHub Actions builds two separate JAR files:

- `EduCode-Paper.jar` — install on the Paper server where Geyser/EduGeyser runs.
- `EduCode-Velocity.jar` — install on the Velocity proxy where Geyser/EduGeyser runs.

To download a build:

1. Open the repository's **Actions** tab.
2. Select the latest successful **Build EduCode Plugins** workflow run.
3. Under **Artifacts**, download `EduCode-Plugin-JARs`.
4. Extract the downloaded ZIP and choose the JAR for your server software.

Build artifacts are temporary and are retained for 30 days. Release downloads will be provided here when published.

## Installation and Setup

### 1. Invite the Discord bot

[**Invite EduCode to your Discord server.**](https://discord.com/oauth2/authorize?client_id=1575255117597253844)

You do not need to host the Discord bot yourself.

### 2. Install the connector

Put only the matching JAR in the plugins folder of the server software where Geyser/EduGeyser is installed:

- Paper: `plugins/EduCode-Paper.jar`
- Velocity: `plugins/EduCode-Velocity.jar`

Restart the server or proxy.

### 3. Choose the Discord announcement channel

In Discord, run:

```text
/educode setup channel:#minecraft-codes
```

You can skip this step and select the channel during pairing instead.

### 4. Start pairing in Minecraft

Run this in the Minecraft server console, or in-game with the `educode.connect` permission:

```text
/educode connect
```

A temporary pairing code will appear. It expires after 10 minutes.

### 5. Finish pairing in Discord

If you already selected a channel, run:

```text
/educode connect code:YOUR-CODE
```

Otherwise, include the channel:

```text
/educode connect code:YOUR-CODE channel:#minecraft-codes
```

You need the **Manage Server** permission in Discord. Once pairing succeeds, the Minecraft connector completes the connection automatically.

## Commands

### Minecraft

| Command | Description | Permission |
| --- | --- | --- |
| `/educode connect` | Starts pairing with the Discord bot. | `educode.connect` |
| `/educode disconnect` | Disconnects this Minecraft server from EduCode. | `educode.disconnect` |

Both permissions default to server operators on Paper. On Velocity, grant the corresponding permission through your permissions setup.

### Discord

| Command | Description |
| --- | --- |
| `/educode setup channel:#channel` | Selects the announcement channel. |
| `/educode connect code:YOUR-CODE` | Pairs a Minecraft connector with the Discord server. |
| `/educode status` | Shows the Discord server's EduCode connection status. |
| `/educode test` | Sends a sample announcement. |
| `/educode images` | Lists the supported Education symbols. |
| `/educode resend` | Reposts the most recently saved join-code announcement. |

Discord setup, pairing, and resend actions require the appropriate Discord server permissions.

## Announcements

When EduGeyser's active join-code data changes, EduCode posts:

1. `The New Education Code is:`
2. A horizontal strip of the matching Education symbol images.
3. `Join from here if the JoinCode isn't working:` followed by the Connection ID.

The previous announcement is deleted after its replacement has been sent. The `/educode resend` command can repost the latest saved announcement.

## Security

- Pairing codes are single-use and expire after 10 minutes.
- The connector token is stored in the plugin's data folder.
- Do not share the plugin's `config.properties` file because it contains the connector token.
- EduCode does not send EduGeyser OAuth access tokens, refresh tokens, or Discovery server tokens to its Worker.

## Building from Source

This project uses Gradle's Groovy DSL and Java 21.

Build both connectors:

```text
gradle :paper:build :velocity:build
```

Output JARs:

- `paper/build/libs/EduCode-Paper.jar`
- `velocity/build/libs/EduCode-Velocity.jar`

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).
