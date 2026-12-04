package com.gleam.client.module.impl;

import com.gleam.client.mixin.KeyBindingAccessor;
import com.gleam.client.module.ModuleCategory;
import com.gleam.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_1304;
import net.minecraft.class_1738;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;

@Environment(EnvType.CLIENT)
public class ElytraSwapModule extends Module {
   private final class_310 mc = class_310.method_1551();
   private int originalSlot = -1;
   private int tickCounter = 0;
   private boolean wasWearingElytra = false;
   private static final int MAX_WAIT_TICKS = 10;

   public ElytraSwapModule() {
      super("elytraswap", "ElytraSwap", "Swaps between Elytra and Chestplate.", ModuleCategory.PLAYER);
   }

   protected void onEnable(class_310 client) {
      if (this.mc.field_1724 == null) {
         this.toggle();
      } else {
         class_1799 chestStack = this.mc.field_1724.method_6118(class_1304.field_6174);
         this.wasWearingElytra = chestStack.method_7909() == class_1802.field_8833;
         int targetSlot = this.findSwapSlot();
         if (targetSlot != -1) {
            this.originalSlot = this.mc.field_1724.method_31548().field_7545;
            this.mc.field_1724.method_31548().field_7545 = targetSlot;
            this.tickCounter = 0;
         } else {
            this.toggle();
         }

      }
   }

   public void onTick(class_310 client) {
      if (this.mc.field_1724 != null && this.originalSlot != -1) {
         if (this.tickCounter == 0) {
            KeyBindingAccessor useKey = (KeyBindingAccessor)this.mc.field_1690.field_1904;
            useKey.setTimesPressed(useKey.getTimesPressed() + 1);
         }

         ++this.tickCounter;
         class_1799 chestStack = this.mc.field_1724.method_6118(class_1304.field_6174);
         boolean isNowWearingElytra = chestStack.method_7909() == class_1802.field_8833;
         boolean swapComplete = this.wasWearingElytra && !isNowWearingElytra && chestStack.method_7909() instanceof class_1738 || !this.wasWearingElytra && isNowWearingElytra;
         if (swapComplete || this.tickCounter >= 10) {
            this.toggle();
         }

      }
   }

   protected void onDisable(class_310 client) {
      if (this.originalSlot != -1 && this.mc.field_1724 != null) {
         this.mc.field_1724.method_31548().field_7545 = this.originalSlot;
      }

      this.originalSlot = -1;
      this.tickCounter = 0;
      this.wasWearingElytra = false;
   }

   private int findSwapSlot() {
      class_1799 chestStack = this.mc.field_1724.method_6118(class_1304.field_6174);
      boolean currentlyWearingElytra = chestStack.method_7909() == class_1802.field_8833;

      for(int i = 0; i < 9; ++i) {
         class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
         if (currentlyWearingElytra) {
            class_1792 var6 = stack.method_7909();
            if (var6 instanceof class_1738) {
               class_1738 armor = (class_1738)var6;
               if (armor.method_7685() == class_1304.field_6174) {
                  return i;
               }
            }
         } else if (stack.method_7909() == class_1802.field_8833) {
            return i;
         }
      }

      return -1;
   }

   private void toggle() {
      this.setEnabled(!this.isEnabled());
   }
}
