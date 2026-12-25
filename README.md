# Fluti Visuals 0.7.0 — SoundFX development snapshot

Full standalone project archive based on the supplied Fluti Visuals 0.7.0 development project.

## SoundFX additions

- Added human-like player pain/groan presets for hit sounds (`HUMAN_GROAN`, `DEEP_GROAN`, `DROWN_GROAN`, `FREEZE_GROAN`, `FIRE_GROAN`).
- Added creature-voice variants (`ZOMBIE_GROAN`, `HUSK_GROAN`, `PIGLIN_GROAN`, `ENDERMAN_GROAN`, `WARDEN_GROAN`).
- Added stone, deepslate, anvil, metal, glass, amethyst, electric, ender, fire and explosion impact presets.
- Presets use Minecraft's built-in sound events; no external sound assets are required for these options.
- Existing `.ogg` custom sound support remains available in `config/fluti/sounds/`.

In ClickGUI open the audio/sound section, select a hit sound and use the hit-pitch and volume controls to tune it. Select kill sounds separately.

## Important

This is a development source snapshot, not a prebuilt release JAR. Run the repository's GitHub Actions Build workflow to compile it. Minecraft launch/runtime behavior has not been tested in this environment.
