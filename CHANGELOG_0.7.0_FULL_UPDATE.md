# Fluti Visuals 0.7.0 — FULL UPDATE
- Збережено всі існуючі модулі, міксини, переклади (uk/ru/en/pl) та налаштування з `Fluti-Visuals-0.7.0-SOUNDFX-DEV.zip`.
- Додано `NightVisionFx` (локальне нічне бачення з відновленням початкової `gamma`).
- Додано `CustomEffectEngine` (власна система ефектів з лімітом кількості та очищенням).
- Додано `SoundFxManager` (окремі події `HIT`, `HURT_GROAN`, `CRIT`, `KILL`, `BEAM_SHOT`, `BEAM_HIT`, анти-спам cooldown, підтримка власних `.ogg` у `config/fluti/sounds/`).
- Додано `MusicPlayerManager` (сезонні плейлисти `WINTER_NEW_YEAR`, `SUMMER`, `HALLOWEEN`, `CUSTOM` та підтримка локальних файлів у `config/fluti/music/`).
- Розширено `FlutiConfig` параметрами 3D-косметики, ефектів, трап-міток (`NORMAL`/`TRAP`), нічного бачення та плеєра.


## Additional work in this source update
- Added Models and Friends ClickGUI sections.
- Added a model gallery/settings flow for the headband and existing cosmetics.
- Bundled the supplied Blockbench headband model and texture under assets/fluti/cosmetics.
- Added local friends list with online/offline status based on the current server player list.
- Reassigned key 0 to a configurable auction search command using the held item registry id.
- Assigned R to open the model gallery; Right Shift still opens ClickGUI.
- Added a Night Vision toggle to the visual effects section and restore-on-shutdown behavior.
- Fixed the duplicate hatScale/hatColor declarations, Cosmetics timestamp order, and OggPlayer call signature.
