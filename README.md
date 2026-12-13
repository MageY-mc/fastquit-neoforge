# FastQuit (NeoForge)

Unofficial, zero-dependency NeoForge port of [contariaa/FastQuit](https://github.com/contariaa/FastQuit) for **Minecraft 26.3 and 26.4** (Java 25, client-only).

## Highlights

- Returns immediately to the Title Screen while the integrated server finishes saving singleplayer worlds safely in the background.
- Replaces Fabric Loader / Cloth Config / ModMenu dependencies with native NeoForge `ModConfigSpec` + `ConfigurationScreen` (`config/fastquit-client.toml`).
- Uses `FastQuitMixinConfigPlugin` bytecode inspection to support both MC `26.3` (`extractContent(GuiGraphicsExtractor, int, int, boolean, float)`) and MC `26.4` (`extractContent(GuiGraphicsExtractor, boolean)`) in a single JAR.
- Preserves synchronized `LevelStorageAccess` session locking, cancellable `WaitingScreen`, world deletion short-circuiting, toast notifications, and all 18 upstream translations.

## Building

Requires **Java 25**:

```bash
./gradlew clean build
```

Output JARs are written to `build/libs/`.

## Credits & License

- Original mod by **contaria**: https://github.com/contariaa/FastQuit
- NeoForge 26.3 / 26.4 port by **YuMageMC**
- Licensed under the **MIT License** (see [LICENSE](LICENSE)).
