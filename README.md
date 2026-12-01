# Gleam Client

Fabric 1.21 client, Java 21, Loom split-environment. Source uses **intermediary** names (`class_310`, ...) because the
ClickGUI came from the decompiled jar; `build.gradle` maps against intermediary so it compiles as-is.

## What's here
- `gui/GleamClickGui`: the original ClickGUI (tabs, module cards, settings, config + keybind panel)
- `config/GleamConfig`, `keybind/GleamKeybindManager`: the two classes the ClickGUI needs (save/load configs, keybinds)
- `module/`: small module framework (`Module`, `ModuleManager`, `setting/*`)
- `module/impl/FullbrightModule`: client-side Night Vision
- `module/impl/SprintModule` (Movement): auto sprint
- `module/impl/AimAssistModule` + `mixin/GameRendererMixin`: ported from the original Gleam (Combat tab)

Right Shift opens the ClickGUI. Every module gets a toggle keybind (unbound by default; middle-click a module in the GUI to bind).

## Adding a module
Copy `FullbrightModule`, add settings with `add(new BoolSetting/NumberSetting/ModeSetting(...))`, register it in
`ModuleManager.init()`, add `"key.gleam.toggle_<id>"` to `lang/en_us.json`.

## Build
`gradle wrapper --gradle-version 9.4.1` once, then `./gradlew build`.

## Unverified
Not compiled. The five intermediary names in `FullbrightModule` are from memory (listed in its header comment).

## Added
- `module/impl/TriggerBotModule` (Combat): cyemer TriggerBot, copied with only the framework glue changed. Runs per frame via `Module.onFrame`.
- `friend/FriendManager` + `/friend add|remove|list <name>`: name-based friend list (`config/gleam/friends.json`) used by Ignore Friends.
- `mixin/KeyBindingAccessor`: lets TriggerBot queue an attack click.
