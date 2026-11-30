package com.gleam.client.mixin;

import com.gleam.client.module.ModuleManager;
import com.gleam.client.module.impl.AimAssistModule;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_757;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_757.class})
public class GameRendererMixin {
   @Inject(
      at = {@At("HEAD")},
      method = {"method_3192"}
   )
   private void onRenderFrame(class_9779 deltaTracker, boolean renderLevel, CallbackInfo ci) {
      ModuleManager.frame(class_310.method_1551());
      AimAssistModule aimAssist = AimAssistModule.getInstance();
      if (aimAssist != null) {
         aimAssist.onRenderFrame(deltaTracker.method_60637(true));
      }
   }
}
