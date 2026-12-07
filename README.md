# EduCode-Plugin

Paper and Velocity connectors for [EduCode](https://github.com/camdaloon/EduCode), a Discord bot that announces Minecraft Education join-code updates from EduGeyser.

[![Invite EduCode to Discord](https://img.shields.io/badge/Discord-Invite%20EduCode-5865F2?logo=discord&logoColor=white)](https://discord.com/oauth2/authorize?client_id=1575255117597253844)

> **Status: In development.** The Paper and Velocity plugins, secure pairing flow, and automatic build workflow are being developed. Do not install this project on a production server yet.

## What this project will provide

- **EduCode-Paper** — connector for Paper servers.
- **EduCode-Velocity** — connector for Velocity proxies.
- **GitHub Actions** — builds both JAR files and publishes them as downloadable workflow artifacts.
- **Discord setup** — connect a Minecraft server to a Discord channel through the EduCode bot.

## Requirements

The intended setup requires:

- A Minecraft server running Paper or a Velocity proxy.
- Geyser and the EduGeyser extension, installed in the appropriate server/proxy environment.
- The EduCode Discord bot installed in your Discord server.
- Outbound internet access from the Minecraft host to communicate with EduCode.

Exact supported Minecraft, Paper, Velocity, Geyser, and EduGeyser versions will be documented after compatibility testing.

## Installation guide

Installation instructions will be added when the first plugin builds are ready.

### 1. Invite the Discord bot

[**Click here to invite EduCode to your Discord server.**](https://discord.com/oauth2/authorize?client_id=1575255117597253844)

### 2. Download the correct plugin

When releases are available, choose the JAR that matches your server software:

- Paper server: `EduCode-Paper.jar`
- Velocity proxy: `EduCode-Velocity.jar`

Do not install both unless the final setup guide specifically tells you to.

### 3. Install and pair

The exact plugin installation, configuration, and Discord pairing steps will be published here after the connection flow is implemented and tested.

## Building from source

This repository uses Gradle with the Groovy DSL. GitHub Actions will build both plugin JARs automatically when changes are pushed and will make the build artifacts available from the repository's **Actions** tab.

Local build instructions will be added once the Gradle projects are in place.

## Security

Join codes are access credentials. The connector will be designed to send updates securely to the configured EduCode service and Discord destination. Never publish pairing tokens, API secrets, or private server credentials.

## Project links

- [EduCode Discord bot repository](https://github.com/camdaloon/EduCode)
- [Invite EduCode to Discord](https://discord.com/oauth2/authorize?client_id=1575255117597253844)

## License

A license will be selected before the first public release.
