package com.gleam.client.mixin;

import com.gleam.client.module.combat.BacktrackModule;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2684;
import net.minecraft.class_2743;
import net.minecraft.class_2777;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_634.class})
public class BacktrackPacketMixin {
   @Inject(
      method = {"method_11155"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void gleam$backtrackMoveEntity(class_2684 packet, CallbackInfo ci) {
      if (BacktrackModule.getInstance().queueMoveEntity(packet)) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"method_11086"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void gleam$backtrackTeleportEntity(class_2777 packet, CallbackInfo ci) {
      if (BacktrackModule.getInstance().queueTeleportEntity(packet)) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"method_11132"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void gleam$backtrackEntityMotion(class_2743 packet, CallbackInfo ci) {
      if (BacktrackModule.getInstance().queueEntityMotion(packet)) {
         ci.cancel();
      }

   }
}
