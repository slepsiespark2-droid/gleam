package com.gleam.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_304;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Ported from Cyemer. field_1661 = KeyBinding.timesPressed (intermediary, since this project maps against intermediary). */
@Environment(EnvType.CLIENT)
@Mixin({class_304.class})
public interface KeyBindingAccessor {
   @Accessor("field_1661")
   int getTimesPressed();

   @Accessor("field_1661")
   void setTimesPressed(int var1);
}
