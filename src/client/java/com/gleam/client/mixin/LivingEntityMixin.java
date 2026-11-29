package com.gleam.client.mixin;

import com.gleam.client.module.movement.VelocityModule;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1282;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_1309.class})
public class LivingEntityMixin {
   @Inject(
      method = {"method_5643"},
      at = {@At("TAIL")}
   )
   private void onHurt(class_1282 source, float amount, CallbackInfoReturnable<Boolean> cir) {
      if ((Boolean)cir.getReturnValue()) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null) {
            if (this instanceof class_1657) {
               class_1657 p = (class_1657)this;
               if (p == mc.field_1724) {
                  VelocityModule.getInstance().onHurt();
               }
            }
         }
      }
   }
}
