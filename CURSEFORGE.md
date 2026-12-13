# FastQuit (NeoForge)

An unofficial, standalone **NeoForge** port of [FastQuit](https://github.com/contariaa/FastQuit) (originally by **contaria**, MIT License) for **Minecraft 26.3 and 26.4** (Java 25).

## What It Does

Clicking **"Save and Quit to Title"** in singleplayer normally freezes you on the *"Saving world"* screen until every chunk and player file finishes flushing to disk. **FastQuit (NeoForge)** hands the Integrated Server off to a low-priority background thread and returns you to the Title Screen immediately.

### Key Features

- **Instant return to Title Screen**: Leave singleplayer worlds right away while chunks finish saving safely in the background.
- **Safe world lock management**: Synchronizes `LevelStorageAccess` operations and automatically displays a cancellable waiting screen if you re-open, edit, back up, optimize, upload to Realms, or close the game before saving completes.
- **Completion toast & live timer**: Displays a system toast when background saving finishes and shows the elapsed saving timer (`⌛`) directly next to saving worlds in the Singleplayer world list.
- **Built-in NeoForge Config GUI (Zero Extra Dependencies)**: Uses NeoForge's native `ModConfigSpec` and `ConfigurationScreen` (`Mods → FastQuit → Config`)—**no Cloth Config or extra library mods required**.
  - `renderSavingScreen`: Optional *"Saving world"* screen while clearing client chunks at high render distances.
  - `showToasts`: Toggle background-save completion toast notifications.
  - `showSavingTime`: Show elapsed save time on toasts and world list (`TRUE`, `TOAST_ONLY`, `FALSE`).
  - `backgroundPriority`: Background server thread priority (`0`–`10`, default `2`).
  - `allowMultipleServers`: Allow entering another world while the previous world finishes saving (automatically disabled if known incompatible mods are detected).
- **18 Languages Included**: Preserves all upstream community translations plus native NeoForge config screen labels.

## Technical Notes (NeoForge 26.3 & 26.4)

- **Single JAR for MC 26.3 & 26.4**: Includes an `IMixinConfigPlugin` bytecode check that automatically selects the matching `WorldSelectionList.WorldListEntry#extractContent` and `StringWidget#extractRenderState` hooks for both Minecraft `26.3` and `26.4`, alongside the `@Synchronized` session lock bytecode transformer.
- **Client-only**: Only needed on the Minecraft client; does not affect dedicated servers.
- **Standalone NeoForge Port**: Official Fabric builds are maintained separately by contaria; this project brings FastQuit to NeoForge `26.3` and `26.4` with zero extra mod dependencies.

## Credits & License

- **Original Mod & Author**: [contariaa/FastQuit](https://github.com/contariaa/FastQuit) by **contaria**
- **NeoForge 26.3 / 26.4 Port**: Maintained by **YuMageMC**
- **Source Code & Issues**: [github.com/MageY-mc/fastquit-neoforge](https://github.com/MageY-mc/fastquit-neoforge)
- **License**: MIT License (same as upstream)
