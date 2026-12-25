# Fluti Visuals 0.7.0 (Fabric, Minecraft 1.21.11)

Client-side visual, HUD, audio and creator tools. Requires Java 21 and Fabric Loader.

## Controls and configuration
- ClickGUI: Right Shift.
- Configuration: `.minecraft/config/fluti/config.json`.
- Custom hit/kill sounds: `.minecraft/config/fluti/sounds/*.ogg`.
- Music: `.minecraft/config/fluti/songs/*.ogg`; optional subtitles use matching `.lrc` files.

## Account manager
The account screen stores up to four additional offline nicknames plus the launcher's current profile. It stores nicknames only, never passwords or access tokens. Nick switching only changes the local session name/UUID and works only on servers configured for offline authentication; it does not create or authenticate paid Microsoft/Minecraft accounts.

## Build
Use Java 21 and run `gradle build` (or the Gradle task in GitHub Actions). The distributable JAR is created in `build/libs/`.
