# Structure Scenes and Server Support

IDLE can frame generated structures such as villages, Nether fortresses, bastions, End cities, ocean monuments,
ancient cities, strongholds, and trial chambers. Structure locations are authoritative server data, so this feature
uses an optional server endpoint instead of guessing from blocks on the client.

## Deployment modes

| Client | Server | Result |
|---|---|---|
| IDLE installed | No separate server (singleplayer) | The integrated server supplies exact structure data automatically. |
| IDLE installed | IDLE installed | Structure scenes and every ordinary client scene are available. |
| IDLE installed | IDLE absent | IDLE connects normally; structure scenes are unavailable and all other scenes continue. |
| IDLE absent | IDLE installed | The server sends no IDLE data and gameplay is unchanged. |

There is one JAR. No separate server addon is required. NeoForge's optional payload negotiation prevents IDLE from
making itself a connection requirement.

## Data and performance contract

The client periodically asks for structure starts near its current chunk only when the optional channel exists.
The server:

- reads only chunks already loaded by normal gameplay;
- never calls a structure-locate command or generates a chunk;
- caps the requested radius at 12 chunks;
- caps each response at 64 unique structure starts;
- sends the structure registry ID, dimension, overall bounds, and at most 64 generated-piece bounds/orientations
  per structure.

The client discards snapshots from another dimension. Scene analysis converts recognized entries into immutable
`CinematicStructure` subjects only when selecting a new shot; it does not scan or exchange packets every frame.

## Built-in structure scenes

- **Structure Perimeter** circles the full server-supplied bounds.
- **Structure Flyby** tracks across villages and other broad silhouettes.
- **Structure Swirl** combines an orbit and crane movement for tall subjects such as End cities.
- **Structure Flythrough** builds an adjacency graph from generated pieces, finds camera-sized air points, validates
  every connecting segment in loaded client chunks, and follows the best safe multi-piece route. Villages can use
  this for a street/compound pass; fortresses and strongholds can use connected corridors.

Every motion samples the normal semantic rig. Start, midpoint, and endpoint camera-volume collision and visibility
checks still apply in addition to the full route validation. Because generated layouts and loaded sections differ,
a structure can legitimately have no safe interior route. In that case Flythrough is ineligible and IDLE chooses an
exterior perimeter, flyby, or swirl instead.

All structure scenes appear in the searchable Cinematic Scenes list and can be toggled individually or by category.
While connected to a server without the channel, the category explicitly reports that server support is unavailable.

## Registering a structure type from Java

Definitions map one stable addon-owned type to one or more real structure registry IDs:

```java
event.register(CinematicStructureDefinition.builder("my_addon:sky_temple")
        .structure("examplemod:sky_temple")
        .structure("examplemod:ruined_sky_temple")
        .score(2.5)
        .searchRadius(160.0)
        .focusHeight(0.68)
        .tags("swirl", "temple")
        .build());
```

Register during `RegisterCinematicStructuresEvent`, or call `CinematicStructures.register` while registration is
still open. Duplicate definition IDs fail explicitly and the registry becomes immutable after client setup.

`focusHeight` is a fraction from the bottom to the top of the authoritative bounding box. `searchRadius` controls
client eligibility and cannot make the server load additional chunks. Tags let built-in or addon scenes select a
style; built-in definitions use `flyby`, `orbit`, `swirl`, or `flythrough` where appropriate.

For completely custom composition, register a normal `CinematicPreset` with pool `structure`, tags `environment`
and `structure`, and select `context.selectedStructure().orElseThrow().subject()`. The selected structure exposes
both the logical definition ID and the exact server structure ID.

## KubeJS

KubeJS startup scripts can register the same mapping and a safe parameterized scene:

```js
IdleEvents.register(event => {
  event.structure('my_pack:sky_temple', 'examplemod:sky_temple')
    .structure('examplemod:ruined_sky_temple')
    .score(2.5)
    .searchRadius(160)
    .focusHeight(0.68)
    .tag('swirl')

  event.structureScene('my_pack:sky_temple_swirl', 'my_pack:sky_temple', 'swirl')
    .weight(1.4)
    .distance(1.15)
    .speed(7.0)
    .elevation(12.0)
    .duration(10.0, 16.0)
    .transition('continue_orbit')
})
```

Available structure styles are `orbit`, `flyby`, `swirl`, `flythrough`, and `hold`. Scripts remain client startup
scripts. The server-side IDLE endpoint is generic and does not need the pack's presentation definitions; it reports
nearby structure registry entries and the client decides which registered types to recognize.

## Diagnosing availability

If the structure category says server support is unavailable, confirm the same IDLE JAR is in the dedicated
server's `mods` folder. This message is expected on servers where IDLE is intentionally client-only. If support is
present but no structure shot is chosen, verify the exact structure registry ID, that the structure's start chunk is
currently loaded, its definition range, and its individual scene toggles. The debug overlay identifies a selected
structure as `minecraft:id via server` without logging data every frame.
