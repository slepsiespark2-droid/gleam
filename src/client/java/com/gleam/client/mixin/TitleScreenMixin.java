package com.gleam.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_442.class})
public class TitleScreenMixin {
   private static final class_2960 GLEAM_BACKGROUND = class_2960.method_60655("gleam", "textures/gui/gleam-background.png");
   private static final int TEX_W = 342;
   private static final int TEX_H = 192;

   @Inject(
      method = {"method_25420"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void gleam$renderCustomTitleBackground(class_332 graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
      this.gleam$drawBackground(graphics);
      ci.cancel();
   }

   @Inject(
      method = {"method_57728"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void gleam$replacePanorama(class_332 graphics, float partialTick, CallbackInfo ci) {
      this.gleam$drawBackground(graphics);
      ci.cancel();
   }

   private void gleam$drawBackground(class_332 graphics) {
      int screenW = ((class_442)(Object)this).field_22789;
      int screenH = ((class_442)(Object)this).field_22790;
      float screenAspect = (float)screenW / (float)Math.max(1, screenH);
      float textureAspect = 1.78125F;
      int drawW = screenW;
      int drawH = screenH;
      int drawX = 0;
      int drawY = 0;
      if (screenAspect > textureAspect) {
         drawH = Math.round((float)screenW / textureAspect);
         drawY = (screenH - drawH) / 2;
      } else {
         drawW = Math.round((float)screenH * textureAspect);
         drawX = (screenW - drawW) / 2;
      }

      graphics.method_25293(GLEAM_BACKGROUND, drawX, drawY, drawW, drawH, 0.0F, 0.0F, 342, 192, 342, 192);
      graphics.method_25294(0, 0, screenW, screenH, 855638016);
   }
}
