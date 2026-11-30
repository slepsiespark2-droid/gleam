package com.gleam.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_304;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes KeyBinding.timesPressed (field_1661) so a module can queue a click the game will consume next tick. */
@Environment(EnvType.CLIENT)
@Mixin({class_304.class})
public interface KeyBindingAccessor {
   @Accessor("field_1661")
   int getTimesPressed();

   @Accessor("field_1661")
   void setTimesPressed(int var1);
}
