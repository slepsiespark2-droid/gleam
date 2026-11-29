package com.gleam.client.module.impl;

import com.gleam.client.module.Module;
import com.gleam.client.module.ModuleCategory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_310;

/**
 * Fullbright via a client-side infinite Night Vision effect (no gamma hacks, no mixins).
 *
 * Intermediary names used here (look these up if the compiler complains):
 *   class_1293 = StatusEffectInstance, class_1294 = StatusEffects, field_5925 = NIGHT_VISION,
 *   method_6112 = getStatusEffect, method_6092 = addStatusEffect, method_6016 = removeStatusEffect
 */
@Environment(EnvType.CLIENT)
public class FullbrightModule extends Module {
   private boolean applied;

   public FullbrightModule() {
      super("fullbright", "Fullbright", "Lights up everything (client-side night vision)", ModuleCategory.PLAYER);
   }

   public void onTick(class_310 mc) {
      // (Re)apply when missing, e.g. after respawn or when the server clears effects.
      if (mc.field_1724.method_6112(class_1294.field_5925) == null) {
         mc.field_1724.method_6092(new class_1293(class_1294.field_5925, -1, 0, false, false, false));
         this.applied = true;
      }
   }

   protected void onDisable(class_310 mc) {
      // Only remove the effect we added ourselves, never a real potion's.
      if (this.applied && mc.field_1724 != null) {
         mc.field_1724.method_6016(class_1294.field_5925);
      }
      this.applied = false;
   }
}
