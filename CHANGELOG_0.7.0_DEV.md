# Fluti Visuals 0.7.0 — development fixes

This is a source-code development build, not a published release JAR.

## Changes in this pass
- Account Manager layout now has room for the launcher profile plus four additional nicknames; the fifth row no longer collides with the account counter.
- Account Manager rejects a nickname identical to the launcher nickname, keeps a strict four-additional-account limit, and handles null/corrupt account lists safely.
- Config writes use a temporary file and atomic replacement where supported. A malformed config is backed up as `config.json.broken` before defaults are saved.
- Waypoint HUD rendering was changed from repeated projected 3D rings/lines to a small 2D marker, with distance range and per-frame processing caps.
- Added red screen tint and red sky color options.
- Added a short combat readout for measured health/absorption loss and approximate target displacement after a hit.
- Updated README version and account-manager explanation.

## Important limitations
- Offline nickname switching changes only the local Minecraft session name/UUID. It does not create a paid account, authenticate with Microsoft, or bypass online-mode server authentication.
- The combat displacement value is an approximate position change over several ticks, not a server-reported knockback statistic.
- Red tint/sky are lightweight client-side color effects, not a full shader pack.
- This archive has passed source/JSON/ZIP structural checks. A Gradle build could not be run in the current environment because Gradle and network access to download it are unavailable. Run the GitHub Actions build before distributing the JAR.
