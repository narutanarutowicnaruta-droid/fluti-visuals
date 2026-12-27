# Fluti Visuals 0.7.0 — development snapshot

This is an in-progress source update based on the uploaded 0.7.0 project.

## Changes in this snapshot

- Replaced the cosmetic hat, halo and wings particle-spawning code with a client-side projected geometry overlay. These cosmetics no longer create vanilla particle entities.
- Replaced kill-beam and kill-burst particle spawning with projected geometric beam, lightning and impact-ring drawing. Ambient trail/halo particle helpers remain unchanged because they are separate existing options.
- Added custom hit visuals drawn on the HUD, including a damage number and critical-hit accent. The hit visuals do not spawn vanilla particles.
- Reduced waypoint workload: 24 ring segments instead of 40, 512-block render limit, smaller distance-scaled geometry, and a capped line raster length.
- Fixed Accounts screen layout so the fifth (primary + four additional) row no longer collides with the account counter; moved input and buttons lower.
- Replaced plain ON/OFF text in ClickGUI toggles with compact visual switches.
- Added cleanup for the dedicated generated `FlutiCosmetics` resource-pack folder when the feature is disabled and at normal client shutdown; unrelated resource packs are not touched.

## Important limitations / remaining validation

- The custom cosmetics are a 2D screen-space projection overlay, not a 3D model attached to the player renderer. They are local-client visuals and currently render for the local player in third person.
- A local client cannot reliably know which remote players have Fluti installed on arbitrary multiplayer servers. Showing an F tag for other Fluti users requires a server-supported client-mod handshake or compatible server plugin/mod. This snapshot does not pretend to detect remote mods.
- A custom Tab prefix for the local player has not been added in this snapshot; it needs a verified 1.21.11 PlayerListHud injection and in-game test.
- Ambient trails, step effects and ambient halos still use their existing particle effects; they are separate from the cosmetics and kill effects changed above.
- If the JAR is deleted while Minecraft is still running or the process is force-killed before the shutdown callback, no mod code can guarantee cleanup. Existing user resource packs are never deleted.
- This snapshot has not been Gradle-compiled or launched in Minecraft in this environment. Run the included GitHub Actions build and test in Minecraft 1.21.11 before publishing.
