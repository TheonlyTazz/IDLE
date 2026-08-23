# Settings

IDLE's configuration uses the same full-screen hierarchy as Minecraft's vanilla options:

1. The main **Idle Cinematics Settings** screen is a two-column category hub.
2. Selecting General, Camera, Scenes, HUD, Debug, Profiles, or History opens that category's full-screen panel.
3. **Reset to Default** asks for confirmation, then restores only the open category's defaults in the draft.
4. **Done** in a category returns to the hub without saving yet.
5. **Done** on the hub validates, saves, and applies the complete settings draft.

Pressing Escape from a category returns to the hub. Pressing Escape from the hub cancels the draft and restores
the settings that were live when the screen opened. **Reset All** asks for confirmation, then changes only the
draft until the hub's **Done** button is pressed.

The darker central panel, fixed title area, and fixed footer follow vanilla's options-screen layout and keep the
controls readable over the blurred game background. The scene selector uses a scrolling list; see
[Scene Settings](Scene-Settings.md) for its preset and addon behavior.

The read-only History page shows the ten most recent completed AFK sessions. Up to 50 sessions are retained in
`config/idlecinematics-session-history.json`, separately from preferences and temporary-profile recovery data.

The optional temporary profile can cap FPS, reduce client render distance, set a cinematic FOV, and reduce master
volume while cinematic mode is active. Owned option values are restored conservatively on exit, and a small recovery
record repairs stale owned values after an interrupted shutdown. Render distance is applied before scene analysis so
wide-shot eligibility reflects the effective cinematic setting.

## Relevant defaults

- **Exit on focus regain:** Off. Returning to the window without providing input leaves IDLE running.
- **Countdown warning:** On, at 65% volume. One note sounds for each displayed countdown second.
- **Timer title:** Off. The elapsed time is shown without the `AFK ·` prefix.
- **Overlay anchor:** Top left.
- **FPS, render distance, FOV, and audio profiles:** Off until explicitly enabled.
