package com.gleam.client.module.impl;

import com.gleam.client.module.Module;
import com.gleam.client.module.ModuleCategory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

/** Auto sprint: holds the sprint key while you move forward (logic from cyemer's AutoSprint). */
@Environment(EnvType.CLIENT)
public class SprintModule extends Module {
   public SprintModule() {
      super("sprint", "Sprint", "Automatically sprints while moving forward", ModuleCategory.MOVEMENT);
   }

   public void onTick(class_310 mc) {
      if (mc.field_1724 != null && mc.field_1690 != null) {
         boolean canSprint = mc.field_1724.method_7344().method_7586() > 6;
         boolean shouldSprint = mc.field_1724.field_3913.field_3905 > 0.0F && !mc.field_1724.method_5715() && !mc.field_1724.method_6115() && canSprint;
         mc.field_1690.field_1867.method_23481(shouldSprint);
      }
   }

   protected void onDisable(class_310 mc) {
      if (mc.field_1690 != null) {
         mc.field_1690.field_1867.method_23481(false);
      }
   }
}
