# Versioning and Compatibility

## 1.2 landmark API

The preset API remains version 1. IDLE 1.2 adds the independently versioned `CinematicLandmarks` API version 1.
Landmark definitions are source-compatible across the 26.1.2 and 1.21.1 branches; only target-mod block IDs may
differ between game versions.

## 1.3 structure API

IDLE 1.3 adds `CinematicStructures.API_VERSION == 1`. Structure definitions are client-side presentation rules
matched against exact structure registry IDs and bounding boxes supplied by an optional IDLE server endpoint.
The network channel is optional: its absence disables only structure scenes and never prevents a connection.

## API version

IDLE 1.2 exposes preset API version 1:

```java
if (CinematicPresets.API_VERSION != 1) {
    throw new IllegalStateException("Unsupported IDLE preset API");
}
```

Prefer a compatible range check if a future add-on can support multiple revisions. API version changes are reserved
for source or behavioral contract breaks; adding context data or helper factories does not necessarily require one.

## Minecraft branches

The API packages, semantic behavior, and tests are kept in parity between Minecraft 26.1.2 and 1.21.1. Compile a
separate add-on artifact against each matching IDLE/Minecraft branch because Minecraft and NeoForge class names can
differ even when the preset source itself is shared.

Keep shared presets in a common source set and isolate only bootstrap or mapping differences in platform source
sets. Do not bundle either IDLE JAR inside the add-on.

## Optional-server contract

The IDLE client, preset API, landmark API, settings, and camera remain client-side. The same JAR may optionally be
installed on a dedicated server to expose already-loaded structure starts. Java add-ons that only register visual
definitions should still register their API events on `Dist.CLIENT`; they do not require a server component.

## Compatibility rules

- Never call `Options.setCameraType` or change perspective.
- Never set camera fields directly; return `CinematicRigState` values.
- Never trigger chunk loading during scoring or motion sampling.
- Never retain live entity objects; retain the supplied semantic subject.
- Never use `ThreadLocalRandom`; use the injected `RandomGenerator`.
- Avoid rendering mixins. IDLE exposes the active player/entity subjects to its narrow renderer integration.
- Treat `contextScore`, subject selection, and motion sampling as fast client-thread operations.

## Failure behavior

Invalid namespaced identifiers fail when constructed. Duplicate identifiers fail during registration. Late
registration fails after client setup. A motion returning non-finite scalar values is sanitized where possible, but
add-ons should test finite output and treat malformed vectors as programming errors.
