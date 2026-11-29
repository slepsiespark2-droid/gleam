package com.gleam.client.mixin;

import com.gleam.client.gui.GleamClickGui;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_309;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_309.class})
public class KeyboardMixin {
   @Inject(
      at = {@At("HEAD")},
      method = {"method_1466"}
   )
   private void onKeyPress(long window, int key, int scancode, int action, int mods, CallbackInfo ci) {
      if (action == 1) {
         if (key == 344) {
            class_310 mc = class_310.method_1551();
            if (mc.field_1755 == null) {
               mc.execute(() -> mc.method_1507(GleamClickGui.create()));
            }

         }
      }
   }
}
