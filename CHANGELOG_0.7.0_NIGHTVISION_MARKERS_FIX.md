# Fluti Visuals 0.7.0 — Night Vision & Marker Fix

- Replaced the ineffective gamma-only Night Vision implementation with a client-side mixin that forces vanilla night-vision lightmap strength while the option is enabled.
- Removed shutdown logic that forcibly reset the Night Vision option.
- Persisted ClickGUI setting changes immediately.
- Changed B so it always places the currently selected marker type; marker deletion remains in the GUI list `x` action.
- Added NORMAL/TRAP marker type storage and TRAP color/opacity controls.
- Added RU/UK/EN/PL labels for the new controls.

Validation: JSON files and ZIP structure checked. Gradle compilation and in-game behavior have not been run in this environment.
