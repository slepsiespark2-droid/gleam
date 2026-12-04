package com.gleam.client.mixin;

import com.gleam.client.util.RotationManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_591.class})
public class PlayerEntityModelMixin<T extends class_1309> extends class_572<T> {
   public PlayerEntityModelMixin(class_630 root) {
      super(root);
   }

   @Inject(
      method = {"method_17087(Lnet/minecraft/class_1309;FFFFF)V"},
      at = {@At("TAIL")}
   )
   private void onSetAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
      if (RotationManager.isSilentRotationActive() && entity == class_310.method_1551().field_1724 && !class_310.method_1551().field_1690.method_31044().method_31034()) {
         float bodyYaw = class_3532.method_17821(class_310.method_1551().method_60646().method_60637(true), entity.field_6220, entity.field_6283);
         float yawOffset = class_3532.method_15393(RotationManager.getFinalYaw() - bodyYaw);
         this.field_3398.field_3675 = (float)Math.toRadians((double)yawOffset);
         this.field_3398.field_3654 = (float)Math.toRadians((double)RotationManager.getFinalPitch());
      }

   }
}
