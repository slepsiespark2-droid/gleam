# Gleam Client (recovered source)

Recovered by decompiling `gleam-1_0_0.jar` (Fabric, Minecraft 1.21, Java 21, Loom split-environment).

## Layout
- `src/main`   : `GleamMod`, `GleamMixin`, `fabric.mod.json`, `gleam.mixins.json`, icon, lang
- `src/client` : everything client-only (modules, GUI, commands, config, keybinds, client mixins, background texture)

## Build
1. Add the Gradle wrapper (no wrapper is included): `gradle wrapper --gradle-version 9.4.1`
2. `./gradlew build` -> `build/libs/gleam-1.0.0.jar`

## Notes
- Names are intermediary (`class_310`, `method_1551`, `field_1690`). `build.gradle` maps against
  intermediary so it compiles as-is. To get readable Yarn names, try:
  `./gradlew migrateMappings --mappings "1.21+build.9"` (output goes to `remappedSrc/`).
- Local variable names, comments and some lambda/switch structure were lost in the jar; fix any compile errors by hand.
- `KeyboardMixin` exists but is NOT listed in `gleam.client.mixins.json` (same as in the jar), so the Right Shift
  handler in it is inactive; the ClickGUI key is presumably handled by `GleamKeybindManager`.
