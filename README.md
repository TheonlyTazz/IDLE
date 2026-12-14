# Idle Cinematics

A client-side cinematic camera for Minecraft 26.1.2 on NeoForge. After 25 seconds without keyboard or
mouse input, the camera begins collision-aware, context-aware shots. Any input exits at once.

Version 1.2 adds landmark-focused scenes, a public landmark compatibility API, optional KubeJS integration for
pack-defined landmarks, and searchable per-scene controls with category-wide toggles.

Inspired by [AFK Cinematics](https://www.curseforge.com/minecraft/mc-mods/afk-cinematics) for Fabric. Idle Cinematics
is a fresh implementation for NeoForge.

## Controls

- `F8`: enable or disable automatic activation
- `F9`: start or stop cinematic mode immediately
- `F10`: open settings (an active cinematic is suspended and resumes when the screen closes)

Client configuration is written by NeoForge to `config/idlecinematics-client.toml`. It includes the AFK timeout,
pan speed, individual scenes, transition intensity, overlays, and conservative temporary profiles.
Optional profiles cover FPS, render distance, FOV, and master volume; completed AFK sessions are stored separately
from preferences in a bounded local history file.

Add-on authors can start with the [IDLE Add-on Developer Wiki](docs/wiki/Home.md).

## Development

Minecraft 26.1.2 requires Java 25. Run `./gradlew build` (or `gradlew.bat build` on Windows). The distributable JAR
is produced under `build/libs`. Version-neutral state, selection, collision, and damping logic is kept in parity
with the Java 21 / Minecraft 1.21.1 branch; platform adapters contain mapping-specific code.

## CurseForge publishing

Create the CurseForge project, copy `.env.example` to `.env`, and set the upload token, project ID, and project slug.
The `.env` file is ignored. Each release also requires a matching file under `metadata/changelogs`.

```powershell
.\gradlew.bat publishCurseforge
```


## Experimental STICK options (Minecraft 26.1.2)

This branch uses Java 25 and NeoForge 26.1.2.130. It doesn't alter the camera, the
client config schema, or multiplayer requirements.

1. For the integration build, put the separately supplied STICK Alpha.80 development
   JAR at `libs/stick-0.1.0-alpha.80.jar`, then run `./gradlew clean build`.
   No STICK classes or binaries are bundled in IDLE. A checkout without that JAR
   still builds the original menu, which is also the runtime fallback if STICK is
   not installed.
2. Install both JARs on the Minecraft client, **replacing**, not keeping, any
   existing IDLE JAR. Open the menu with **F10**, or **Mods → Idle Cinematics →
   Config**. A server doesn't need STICK for this screen.
3. Edit General, Camera, HUD, Performance Profiles, or Debug; search the Scenes
   catalogue or read AFK history. Scene group toggles cover the entire group,
   including matches hidden by search. Pause over or focus a category for its hint.
4. **Back to options** keeps your draft; **Apply & close** saves it. **Cancel** or
   **Esc** on the main menu discards the draft. Resets require confirmation and
   change only the draft until you apply. Drag any numeric slider, or focus it and use Left/Right for one step.
   Home and End go to the ends of the range.
5. Drag the title bar to move an options page or drag its bottom-right corner
   to resize it. You can also use **Alt + arrow keys** to move and
   **Alt + Shift + arrow keys** to resize. Returning from a submenu restores
   the main window where you left it. Reopening Options starts with the default
   size and position.

`src/main/resources/assets/idlecinematics/stick` contains the shared layout,
views, and stylesheet. `src/stick` has the explicit Java bindings.
The build with STICK runs the authored UI lint, sample binding checks, and
numeric boundary tests in addition to IDLE's normal tests.
