package com.gleam.client.mixin;

import com.gleam.client.module.impl.AimAssistModule;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import com.gleam.client.util.RotationManager;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import net.minecraft.class_7833;
import org.joml.Quaternionf;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_757.class})
public class GameRendererMixin {
   @Inject(
      at = {@At("HEAD")},
      method = {"method_3192"}
   )
   private void onRenderFrame(class_9779 deltaTracker, boolean renderLevel, CallbackInfo ci) {
      AimAssistModule aimAssist = AimAssistModule.getInstance();
      if (aimAssist != null) {
         aimAssist.onRenderFrame(deltaTracker.method_60637(true));
      }
   }

   /** Ported from Cyemer: keeps the camera on the player's visual rotation while RotationManager (silent aim) is active. */
   @Redirect(
      method = {"method_3188"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_4184;method_23767()Lorg/joml/Quaternionf;"
      )
   )
   private Quaternionf redirectCameraRotation(class_4184 instance) {
      if (!RotationManager.isActive()) {
         return instance.method_23767();
      } else {
         float visualYaw = RotationManager.getVisualYaw() + 180.0F;
         float visualPitch = RotationManager.getVisualPitch();
         Quaternionf customRotation = new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F);
         customRotation.mul(class_7833.field_40716.rotationDegrees(-visualYaw));
         customRotation.mul(class_7833.field_40713.rotationDegrees(visualPitch));
         return customRotation;
      }
   }
}
