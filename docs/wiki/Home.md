# IDLE Wiki

Pack developers can extend IDLE through the [Java add-on API](Addon-Developer-Guide) or the
[KubeJS integration](KubeJS-Integration).

IDLE exposes versioned Java APIs for adding cinematic scenes, landmarks, and server-authoritative structure types
without mixins or direct camera mutation, plus an optional KubeJS integration for pack-defined behavior.
An add-on supplies semantic camera compositions; IDLE remains responsible for selection, damping, interpolation,
collision, subject retention, detached-camera rendering, and immediate cleanup.

## Start here

- [Settings](Settings) — configuration layout, saving, cancellation, and reset behavior.
- [Add-on Developer Guide](Addon-Developer-Guide) — dependency setup, registration, and a complete first preset.
- [Preset API Reference](Preset-API-Reference) — every API type, pool, tag, transition, and safety field.
- [Scene Cookbook](Scene-Cookbook) — player, terrain, entity, cave, and celestial recipes.
- [Scene Settings](Scene-Settings) — enable built-in and addon scenes individually.
- [KubeJS Integration](KubeJS-Integration) — pack-defined landmarks and safe scene templates.
- [Structure Scenes and Server Support](Structure-Scenes-and-Server-Support) — deployment modes, exact structure data, registration, and safety.
- [Versioning and Compatibility](Versioning-and-Compatibility) — API version checks and dual-version support.

## Design contract

Add-ons describe what a shot means. They never set Minecraft's camera position directly. Each sampled
`CinematicRigState` contains an anchor, focus, distance, angles, offsets, roll, optional FOV, and subject.
IDLE resolves that state into world space and applies its safety pipeline.

The current public API version is `CinematicPresets.API_VERSION == 1`.
