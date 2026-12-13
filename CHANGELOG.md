# Changelog

## 3.1.5+26.3

- Initial NeoForge port of FastQuit (`3.1.5`) for **Minecraft 26.3 and 26.4** (Java 25).
- Migrated configuration to native NeoForge `ModConfigSpec` (`config/fastquit-client.toml`) and built-in `ConfigurationScreen` with zero external mod dependencies.
- Added runtime bytecode detection in `FastQuitMixinConfigPlugin` so the same JAR works on both MC `26.3` and MC `26.4` (`WorldSelectionList.WorldListEntry#extractContent` signature change).
- Verified all Mixin targets, synthetic lambdas (`EditWorldScreen`, `LevelStorageSource`), and session synchronization against NeoForge `26.3` and `26.4`.
