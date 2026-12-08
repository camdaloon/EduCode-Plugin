# EduCode-Plugin

Paper and Velocity connectors for EduCode. They watch EduGeyser's locally saved join-code registrations and send new join-code announcements to the EduCode Discord bot.

[**Invite EduCode to your Discord server.**](https://discord.com/oauth2/authorize?client_id=1575255117597253844)

> **Status: Beta development.** The first implementation is in place, but it still needs a successful build and real-server testing before it should be used on a production server.

## Downloads

GitHub Actions builds two separate plugin JARs:

- `EduCode-Paper.jar` — for Paper servers where Geyser/EduGeyser runs on Paper.
- `EduCode-Velocity.jar` — for Velocity proxies where Geyser/EduGeyser runs on Velocity.

After a successful workflow run, download the `EduCode-Plugin-JARs` artifact from the repository's **Actions** tab.

## Requirements

- Java 21 or newer.
- Paper or Velocity.
- EduGeyser with at least one active Education join-code registration.
- The EduCode Discord bot installed in your Discord server.
- Outbound HTTPS access from the Minecraft host.

The connector checks the EduGeyser session file in the standard Geyser folder. It supports the current `education/sessions_joincode.yml` location and the older `extensions/edu/sessions_joincode.yml` location.

## Setup

### 1. Install the Discord bot

[**Invite EduCode to your Discord server.**](https://discord.com/oauth2/authorize?client_id=1575255117597253844)

### 2. Configure the announcement channel (optional)

In Discord, run:

```text
/educode setup channel:#minecraft-codes
```

You can skip this step and choose the channel during pairing instead.

### 3. Install the correct Minecraft plugin

Put only the JAR matching your server software into its plugins folder:

- Paper: `plugins/EduCode-Paper.jar`
- Velocity: `plugins/EduCode-Velocity.jar`

Restart the server or proxy.

### 4. Start pairing in Minecraft

Run this from the server console or as an administrator with the `educode.connect` permission:

```text
/educode connect
```

The plugin displays a temporary pairing code. It expires after 10 minutes.

### 5. Finish pairing in Discord

If you already ran `/educode setup`, use:

```text
/educode connect code:YOUR-CODE
```

If you did not configure a channel first, include one:

```text
/educode connect code:YOUR-CODE channel:#minecraft-codes
```

You need the **Manage Server** permission in Discord. The plugin completes the pairing automatically.

## Announcements

When EduGeyser's active join-code data changes, EduCode posts:

1. `The New Education Code is:`
2. A horizontal strip of the matching symbol images.
3. The full Minecraft Education join link.

The previous announcement from that connected server is deleted after the replacement message is sent.

## Security

Pairing codes are single-use and expire after 10 minutes. The plugin stores its connector token in its own plugin data folder. It reads the join-code passcode from EduGeyser's session file to construct the public Education join link; it does not send EduGeyser OAuth access tokens, refresh tokens, or Discovery server tokens to the Worker.

Do not share the plugin's `config.properties` file because it contains the connector token.

## Building

This project uses Gradle's Groovy DSL.

```text
gradle :paper:build :velocity:build
```

The output files are:

- `paper/build/libs/EduCode-Paper.jar`
- `velocity/build/libs/EduCode-Velocity.jar`

## Project pages

CurseForge, SpigotMC, and Modrinth pages are planned for a future release.

## License

MIT. See [LICENSE](LICENSE).
