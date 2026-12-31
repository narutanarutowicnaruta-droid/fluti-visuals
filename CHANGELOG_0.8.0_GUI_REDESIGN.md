# Fluti Visuals 0.8.0 — GUI redesign

## Included in this source snapshot
- Project metadata version changed to `0.8.0`.
- ClickGUI restyled as a dark blue control center with a larger layout, revised category sidebar, updated cards, switches, and accent colors. Existing category and feature actions are retained.
- Fluti custom title screen restyled with a blue/graphite palette, larger navigation tiles, and 0.8.0 branding.
- Accounts screen restyled and resized while preserving the launcher account and up to four additional offline nickname entries.
- HUD editor restyled with a dark grid workspace and a new title bar; widget dragging and snap behavior are retained.
- Existing Night Vision and NORMAL/TRAP waypoint changes from the supplied 0.7.0 source archive are retained.

## Verification status
- Source archive extracted successfully.
- Project version metadata and required source/resource files checked.
- ZIP archive integrity checked after packaging.
- **Gradle compilation and Minecraft runtime were not tested** in this environment because a Gradle executable/wrapper is not available. Treat this as a GUI-redesign development snapshot, not a verified release build.

## Scope note
This snapshot updates the main custom GUI surfaces and the shared visual style used by ClickGUI feature rows. Some screens invoked from Minecraft itself still use vanilla Minecraft screens, and some feature-specific panels remain tabs inside ClickGUI rather than independent custom screens. A full in-game visual/interaction pass is still required before publishing.
