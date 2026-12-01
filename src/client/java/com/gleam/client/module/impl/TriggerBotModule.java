package com.gleam.client.module.impl;

import com.gleam.client.friend.FriendManager;
import com.gleam.client.mixin.KeyBindingAccessor;
import com.gleam.client.module.Module;
import com.gleam.client.module.ModuleCategory;
import com.gleam.client.module.setting.BoolSetting;
import com.gleam.client.module.setting.NumberSetting;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1835;
import net.minecraft.class_2246;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_9334;
import net.minecraft.class_9362;

@Environment(EnvType.CLIENT)
public class TriggerBotModule extends Module {
   private final class_310 mc = class_310.method_1551();
   private final BoolSetting critPrio = add(new BoolSetting("Crit Prio", true));
   private final BoolSetting onlyOnLmb = add(new BoolSetting("Only on LMB", false));
   private final BoolSetting ignoreShields = add(new BoolSetting("Ignore Shields", false));
   private final BoolSetting onlyWeapons = add(new BoolSetting("Only Weapons", false));
   private final BoolSetting tpsSync = add(new BoolSetting("TPS Sync", false));
   private final BoolSetting slotRestriction = add(new BoolSetting("Slot Restriction", false));
   private final NumberSetting restrictedSlot = add(new NumberSetting("Attack Slot", 1.0F, 1.0F, 9.0F));
   private final NumberSetting cooldownThreshold = add(new NumberSetting("Cooldown %", 100.0F, 0.0F, 100.0F));
   private boolean hitThisJump = false;
   private final NumberSetting critCooldown = add(new NumberSetting("Crit Cooldown", 100.0F, 0.0F, 100.0F));
   private final BoolSetting randomization = add(new BoolSetting("Randomization", false));
   private final NumberSetting randomDelayMs = add(new NumberSetting("Random Delay (ms)", 4.0F, 0.0F, 100.0F));
   private final BoolSetting ignoreFriends = add(new BoolSetting("Ignore Friends", true));
   private boolean wasInAir = false;
   private boolean hasPassedPeak = false;
   private int ticksAfterPeak = 0;
   private int lastAttackClientTick = -1;
   private int lastAttackServerTick = -1;
   private final Random random = new Random();
   private long nextAttackTime = 0L;

   public TriggerBotModule() {
      super("triggerbot", "TriggerBot", "Automatically attacks when looking at an entity", ModuleCategory.COMBAT);
   }

   public void onFrame(class_310 mcIgnored) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.field_1755 == null) {
         class_239 hitResult = this.mc.field_1765;
         if (hitResult instanceof class_3966) {
            class_3966 entityHit = (class_3966)hitResult;
            class_1297 var4 = entityHit.method_17782();
            if (var4 instanceof class_1309) {
               class_1309 target = (class_1309)var4;
               if (!target.method_5805() || target.method_6032() <= 0.0F) {
                  this.resetCritState();
                  return;
               }

               if (this.ignoreFriends.get() && target instanceof class_1657) {
                  class_1657 player = (class_1657)target;
                  if (FriendManager.getInstance().isFriend(player.method_7334().getName())) {
                     this.resetCritState();
                     return;
                  }
               }

               if (this.ignoreShields.get() && target.method_6039()) {
                  this.resetCritState();
                  return;
               }

               if (this.onlyWeapons.get() && !this.isHoldingWeapon()) {
                  this.resetCritState();
                  return;
               }

               if (this.slotRestriction.get()) {
                  int selectedSlot = this.mc.field_1724.method_31548().field_7545 + 1;
                  if ((double)selectedSlot != (double)this.restrictedSlot.get()) {
                     this.resetCritState();
                     return;
                  }
               }

               if (this.onlyOnLmb.get() && !this.mc.field_1690.field_1886.method_1434()) {
                  this.resetCritState();
                  return;
               }

               boolean jumpHeld = this.mc.field_1690.field_1903.method_1434();
               if (jumpHeld) {
                  // Space held: only hit while airborne, and at most once per jump (no ground hits at low cooldown).
                  if (this.mc.field_1724.method_24828()) {
                     this.hitThisJump = false;
                     return;
                  }

                  if (this.hitThisJump) {
                     return;
                  }
               } else {
                  this.hitThisJump = false;
               }

               // Holding space (jump key) uses Crit Cooldown instead of Cooldown %.
               double threshold = (double)(jumpHeld ? this.critCooldown.get() : this.cooldownThreshold.get()) / (double)100.0F;
               if ((double)this.mc.field_1724.method_7261(0.5F) < threshold) {
                  return;
               }

               if (this.randomization.get()) {
                  long currentTime = System.currentTimeMillis();
                  if (currentTime < this.nextAttackTime) {
                     return;
                  }
               }

               if (this.critPrio.get() && this.shouldWaitForCrit()) {
                  return;
               }

               this.executeAttack();
               if (jumpHeld) {
                  this.hitThisJump = true;
               }

               return;
            }
         }

         this.resetCritState();
      }
   }

   private boolean isHoldingWeapon() {
      class_1799 mainHandStack = this.mc.field_1724.method_6047();
      if (mainHandStack.method_7960()) {
         return false;
      } else {
         class_1792 item = mainHandStack.method_7909();
         if (item.method_57347().method_57832(class_9334.field_50077) && item.method_57347().method_57832(class_9334.field_49636)) {
            return true;
         } else {
            return item instanceof class_1743 || item instanceof class_1835 || item instanceof class_9362 || item.toString().toLowerCase().contains("sword");
         }
      }
   }

   private void generateRandomDelay() {
      if (this.randomization.get()) {
         int maxDelay = (int)(double)this.randomDelayMs.get();
         int randomDelay = this.random.nextInt(maxDelay * 2 + 1) - maxDelay;
         this.nextAttackTime = System.currentTimeMillis() + (long)randomDelay;
      }

   }

   private int getServerTick() {
      return this.mc.field_1724.field_6012;
   }

   private boolean shouldWaitForCrit() {
      if (this.isInWeb()) {
         this.resetCritState();
         return false;
      } else if (!this.mc.field_1724.method_24828() && !this.mc.field_1724.method_6101() && !this.mc.field_1724.method_5799() && !this.mc.field_1724.method_31549().field_7479) {
         double velocityY = this.mc.field_1724.method_18798().field_1351;
         if (!this.wasInAir && !this.mc.field_1724.method_24828()) {
            this.wasInAir = true;
            this.hasPassedPeak = false;
         }

         if (this.wasInAir && !this.hasPassedPeak && velocityY < (double)0.0F) {
            this.hasPassedPeak = true;
            this.ticksAfterPeak = 0;
         }

         if (this.hasPassedPeak) {
            ++this.ticksAfterPeak;
         }

         if (this.mc.field_1724.method_24828()) {
            this.resetCritState();
         }

         boolean isCritValid = this.wasInAir && this.hasPassedPeak && velocityY < -0.1;
         return !isCritValid;
      } else {
         this.resetCritState();
         return false;
      }
   }

   private void resetCritState() {
      this.wasInAir = false;
      this.hasPassedPeak = false;
      this.ticksAfterPeak = 0;
   }

   private boolean isInWeb() {
      return this.mc.field_1687.method_8320(this.mc.field_1724.method_24515()).method_27852(class_2246.field_10343) || this.mc.field_1687.method_8320(this.mc.field_1724.method_24515().method_10084()).method_27852(class_2246.field_10343);
   }

   private void executeAttack() {
      int clientTick = this.mc.field_1724.field_6012;
      if (clientTick != this.lastAttackClientTick) {
         if (this.tpsSync.get()) {
            int serverTick = this.getServerTick();
            if (serverTick == this.lastAttackServerTick) {
               return;
            }

            this.lastAttackServerTick = serverTick;
         }

         this.lastAttackClientTick = clientTick;
         KeyBindingAccessor attack = (KeyBindingAccessor)this.mc.field_1690.field_1886;
         attack.setTimesPressed(attack.getTimesPressed() + 1);
         if (!this.onlyOnLmb.get()) {
            this.mc.field_1690.field_1886.method_23481(true);
            this.mc.field_1690.field_1886.method_23481(false);
         }

         this.generateRandomDelay();
      }
   }

   private void stopMining() {
      if (this.mc.field_1690.field_1886.method_1434()) {
         this.mc.field_1690.field_1886.method_23481(false);
      }

   }

   protected void onDisable(class_310 mcIgnored) {
      this.stopMining();
      this.resetCritState();
   }
}
