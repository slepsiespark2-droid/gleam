package com.gleam.client.module;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/** Tabs shown in the ClickGUI (the GUI tab itself is the config/keybind panel). */
@Environment(EnvType.CLIENT)
public enum ModuleCategory {
   COMBAT,
   MOVEMENT,
   PLAYER
}
