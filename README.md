# Idle Cinematics

A cinematic camera for Minecraft 1.21.1 on NeoForge. After 25 seconds without keyboard or
mouse input, the camera begins collision-aware, context-aware shots. Any input exits at once.

The client works by itself. Installing the same JAR on a dedicated server additionally enables exact nearby
structure scenes; servers without IDLE remain fully compatible and simply do not provide those scenes. Singleplayer
uses its integrated server automatically.

Inspired by [AFK Cinematics](https://www.curseforge.com/minecraft/mc-mods/afk-cinematics) for Fabric. Idle Cinematics
is a fresh implementation for NeoForge.

## Controls

- `F8`: enable or disable automatic activation
- `F9`: start or stop cinematic mode immediately
- `F10`: open settings (an active cinematic is suspended and resumes when the screen closes)

Client configuration is written by NeoForge to `config/idlecinematics-client.toml`. It includes the AFK timeout,
pan speed, individual scenes, transition intensity, overlays, and conservative temporary profiles.

Add-on authors and pack developers can start with the [IDLE Wiki](https://github.com/TheonlyTazz/IDLE/wiki).

## Development

Minecraft 1.21.1 requires Java 21. Run `./gradlew build` (or `gradlew.bat build` on Windows). The distributable JAR
is produced under `build/libs`. Version-neutral state, selection, collision, and damping logic is shared with the
Minecraft 26.1.2 branch; platform adapters contain the mapping-specific code.

## CurseForge publishing

Create the CurseForge project, copy `.env.example` to `.env`, and set the upload token, project ID, and project slug.
The `.env` file is ignored. Each release also requires a matching file under `metadata/changelogs`.

```powershell
.\gradlew.bat publishCurseforge
```

