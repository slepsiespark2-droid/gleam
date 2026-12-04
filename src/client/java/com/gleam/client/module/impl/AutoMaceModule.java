package com.gleam.client.module.impl;

import com.gleam.client.friend.FriendManager;
import com.gleam.client.mixin.KeyBindingAccessor;
import com.gleam.client.module.setting.BoolSetting;
import com.gleam.client.module.ModuleCategory;
import com.gleam.client.module.setting.ModeSetting;
import com.gleam.client.module.Module;
import com.gleam.client.module.setting.NumberSetting;
import com.gleam.client.util.RotationManager;
import java.util.Comparator;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1829;
import net.minecraft.class_1887;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_304;
import net.minecraft.class_332;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_3966;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_9304;
import net.minecraft.class_9334;
import net.minecraft.class_9362;

@Environment(EnvType.CLIENT)
public class AutoMaceModule extends Module {
   private final class_310 mc = class_310.method_1551();
   private final NumberSetting swingRange = add(new NumberSetting("Swing Range", 3.2F, 2.5F, 4.5F));
   private final NumberSetting aimRange = add(new NumberSetting("Aim Range", 15.0F, 0.0F, 15.0F));
   private final BoolSetting autoSwitch = add(new BoolSetting("Auto Switch", true));
   private final NumberSetting rotationSpeed = add(new NumberSetting("Aim Speed", 24.0F, 0.0F, 35.0F));
   private final NumberSetting minFallDist = add(new NumberSetting("Min Fall Dist", 1.5F, 0.0F, 5.0F));
   private final NumberSetting cooldown = add(new NumberSetting("Cooldown (ms)", 500.0F, 100.0F, 2000.0F));
   private final BoolSetting stunSlam = add(new BoolSetting("Stun Slam", true));
   private final BoolSetting weaponOnly = add(new BoolSetting("Weapon Only", false));
   private final ModeSetting aimMode = add(new ModeSetting("Aim Mode", "Strict", "Strict", "Loose"));
   private final BoolSetting ignoreFriends = add(new BoolSetting("Ignore Friends", true));
   private class_1657 currentTarget = null;
   private int maceClicksLeft = 0;
   private int originalSlot = -1;
   private long lastComboTime = 0L;
   private long axeHitTime = 0L;
   private int resetTimer = 0;
   private boolean hasAttackedThisCycle = false;
   private double highestY = (double)0.0F;
   private boolean wasOnGround = true;

   public AutoMaceModule() {
      super("automace", "AutoMace", "boing boing smash boing", ModuleCategory.COMBAT);
   }

   public void onRender(class_332 context, float tickDelta) {
      if (this.isEnabled()) {
         this.runLogic();
      }
   }

   public void onTick(class_310 client) {
      if (this.isEnabled()) {
         this.hasAttackedThisCycle = false;
      }
   }

   private double getSmartReach() {
      if (this.mc.field_1724 == null) {
         return this.swingRange.get();
      } else {
         double velocity = Math.abs(this.mc.field_1724.method_18798().field_1351);
         double minR = this.swingRange.get();
         double maxR = (double)3.0F;
         double factor = class_3532.method_15350((velocity - (double)0.5F) / (double)2.0F, (double)0.0F, (double)1.0F);
         return minR + factor * (maxR - minR);
      }
   }

   private class_243 getAimPos(class_1297 target) {
      if (target != null && this.mc.field_1724 != null) {
         class_243 eyePos = this.mc.field_1724.method_33571();
         class_238 targetBox = target.method_5829();
         double shrinkFactor = 0.3;
         class_243 center = targetBox.method_1005();
         double xSize = (targetBox.field_1320 - targetBox.field_1323) * shrinkFactor;
         double ySize = (targetBox.field_1325 - targetBox.field_1322) * shrinkFactor;
         double zSize = (targetBox.field_1324 - targetBox.field_1321) * shrinkFactor;
         class_238 shrunkBox = new class_238(center.field_1352 - xSize / (double)2.0F, center.field_1351 - ySize / (double)2.0F, center.field_1350 - zSize / (double)2.0F, center.field_1352 + xSize / (double)2.0F, center.field_1351 + ySize / (double)2.0F, center.field_1350 + zSize / (double)2.0F);
         class_243 closestPoint = new class_243(class_3532.method_15350(eyePos.field_1352, shrunkBox.field_1323, shrunkBox.field_1320), class_3532.method_15350(eyePos.field_1351, shrunkBox.field_1322, shrunkBox.field_1325), class_3532.method_15350(eyePos.field_1350, shrunkBox.field_1321, shrunkBox.field_1324));
         if ((double)this.mc.field_1724.method_5739(target) < (double)2.0F) {
            return closestPoint;
         } else {
            class_243 targetVel = target.method_18798();
            double timeToHit = 0.05;
            double prediction = (double)3.0F;
            return closestPoint.method_1019(targetVel.method_1021(timeToHit * prediction));
         }
      } else {
         return class_243.field_1353;
      }
   }

   private boolean canExecuteAttack() {
      if (this.mc.field_1724 != null && this.currentTarget != null) {
         double effectiveRange = this.getSmartReach();
         class_239 hit = this.mc.field_1765;
         if (hit instanceof class_3966) {
            class_3966 ehr = (class_3966)hit;
            if (ehr.method_17782() == this.currentTarget) {
               return (double)this.mc.field_1724.method_5739(this.currentTarget) <= effectiveRange;
            }
         }

         class_243 eyePos = this.mc.field_1724.method_33571();
         class_243 lookVec = this.mc.field_1724.method_5828(1.0F);
         class_243 reachVec = eyePos.method_1019(lookVec.method_1021(effectiveRange));
         class_238 box = this.currentTarget.method_5829().method_1014((double)0.0F);
         Optional<class_243> intercept = box.method_992(eyePos, reachVec);
         return intercept.isPresent();
      } else {
         return false;
      }
   }

   private boolean shouldRotate() {
      return this.aimRange.get() > 0.1;
   }

   private void runLogic() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         if (this.isInLiquidOrWeb()) {
            this.stopAiming();
         } else {
            boolean isOnGroundNow = this.mc.field_1724.method_24828();
            if (isOnGroundNow) {
               this.highestY = this.mc.field_1724.method_23318();
            } else {
               this.highestY = Math.max(this.highestY, this.mc.field_1724.method_23318());
            }

            double manualFallDist = Math.max((double)0.0F, this.highestY - this.mc.field_1724.method_23318());
            this.wasOnGround = isOnGroundNow;
            int bestMaceSlot = this.findBestMace();
            boolean isHoldingMace = this.mc.field_1724.method_6047().method_7909() instanceof class_9362;
            boolean canUseMace = isHoldingMace || this.autoSwitch.get() && bestMaceSlot != -1;
            if (!canUseMace) {
               this.stopAiming();
            } else if (this.weaponOnly.get() && !this.isHoldingWeapon()) {
               this.stopAiming();
            } else if (this.resetTimer > 0) {
               this.handleResetSequence();
            } else if (this.maceClicksLeft > 0) {
               this.doMace();
            } else if (!((double)(System.currentTimeMillis() - this.lastComboTime) < this.cooldown.get())) {
               this.currentTarget = this.findTarget();
               if (this.currentTarget == null) {
                  this.stopAiming();
               } else {
                  boolean gameSaysFalling = (double)this.mc.field_1724.field_6017 >= this.minFallDist.get();
                  boolean manualSaysFalling = manualFallDist >= this.minFallDist.get();
                  boolean isFalling = gameSaysFalling || manualSaysFalling;
                  if (!isFalling && this.minFallDist.get() > 0.1) {
                     this.stopAiming();
                  } else {
                     boolean isBlocking = this.currentTarget.method_6039();
                     boolean canStunSlam = this.stunSlam.get() && isBlocking;
                     if (canStunSlam) {
                        this.stunSlam();
                     } else {
                        this.runDirectMaceLogic();
                     }

                  }
               }
            }
         }
      }
   }

   private boolean isInLiquidOrWeb() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         class_238 box = this.mc.field_1724.method_5829();
         class_2338 min = class_2338.method_49637(box.field_1323, box.field_1322, box.field_1321);
         class_2338 max = class_2338.method_49637(box.field_1320, box.field_1325, box.field_1324);
         class_2338.class_2339 mutable = new class_2338.class_2339();

         for(int x = min.method_10263(); x <= max.method_10263(); ++x) {
            for(int y = min.method_10264(); y <= max.method_10264(); ++y) {
               for(int z = min.method_10260(); z <= max.method_10260(); ++z) {
                  mutable.method_10103(x, y, z);
                  class_2680 state = this.mc.field_1687.method_8320(mutable);
                  if (state.method_26227().method_15767(class_3486.field_15517) || state.method_26204() == class_2246.field_10343) {
                     return true;
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void stunSlam() {
      if ((double)this.mc.field_1724.method_5739(this.currentTarget) > this.aimRange.get()) {
         this.stopAiming();
         this.currentTarget = null;
         this.maceClicksLeft = 0;
         this.originalSlot = -1;
      } else {
         class_243 aimPos = this.getAimPos(this.currentTarget);
         if (this.shouldRotate()) {
            RotationManager.setRotationSupplier(this, RotationManager.Priority.HIGH, () -> aimPos, this.rotationSpeed.get(), false);
         }

         if (!this.hasAttackedThisCycle && this.canExecuteAttack()) {
            int axeSlot = this.findAxe();
            int maceSlot = this.findBestMace();
            if (axeSlot != -1 && maceSlot != -1) {
               this.breakShield(axeSlot, maceSlot);
            }
         }

      }
   }

   private void breakShield(int axeSlot, int maceSlot) {
      if (this.currentTarget != null) {
         this.originalSlot = maceSlot;
         if (this.autoSwitch.get()) {
            this.mc.field_1724.method_31548().field_7545 = axeSlot;
         }

         this.attackTarget();
         this.hasAttackedThisCycle = true;
         this.maceClicksLeft = 1;
         this.axeHitTime = System.currentTimeMillis();
      }
   }

   private void doMace() {
      if (this.currentTarget != null && this.currentTarget.method_5805() && !((double)this.mc.field_1724.method_5739(this.currentTarget) > this.aimRange.get())) {
         class_243 aimPos = this.getAimPos(this.currentTarget);
         if (this.shouldRotate()) {
            RotationManager.setRotationSupplier(this, RotationManager.Priority.HIGHEST, () -> aimPos, this.rotationSpeed.get(), false);
         }

         long timeSinceAxe = System.currentTimeMillis() - this.axeHitTime;
         if (timeSinceAxe >= 55L) {
            if (timeSinceAxe > 1500L) {
               this.resetSlot();
               this.maceClicksLeft = 0;
               this.originalSlot = -1;
               this.stopAiming();
            } else {
               if (!this.hasAttackedThisCycle && this.canExecuteAttack()) {
                  if (this.autoSwitch.get() && this.originalSlot >= 0 && this.originalSlot < 9) {
                     this.mc.field_1724.method_31548().field_7545 = this.originalSlot;
                  }

                  this.attackTarget();
                  this.hasAttackedThisCycle = true;
                  this.maceClicksLeft = 0;
                  this.resetTimer = 8;
                  this.lastComboTime = System.currentTimeMillis();
               }

            }
         }
      } else {
         this.resetSlot();
         this.maceClicksLeft = 0;
         this.originalSlot = -1;
         this.stopAiming();
      }
   }

   private void runDirectMaceLogic() {
      class_243 aimPos = this.getAimPos(this.currentTarget);
      if (this.shouldRotate()) {
         RotationManager.setRotationSupplier(this, RotationManager.Priority.HIGH, () -> aimPos, this.rotationSpeed.get(), false);
      }

      if (!this.hasAttackedThisCycle && this.canExecuteAttack()) {
         int maceSlot = this.findBestMace();
         if (maceSlot != -1) {
            this.performDirectMaceSmash(maceSlot);
         }
      }

   }

   private void performDirectMaceSmash(int maceSlot) {
      if (this.autoSwitch.get()) {
         this.mc.field_1724.method_31548().field_7545 = maceSlot;
      }

      this.attackTarget();
      this.hasAttackedThisCycle = true;
      this.lastComboTime = System.currentTimeMillis();
      this.resetTimer = 5;
   }

   private void resetSlot() {
      if (this.autoSwitch.get() && this.originalSlot >= 0 && this.originalSlot < 9) {
         this.mc.field_1724.method_31548().field_7545 = this.originalSlot;
      }

   }

   private void handleResetSequence() {
      --this.resetTimer;
      if (this.currentTarget != null && this.currentTarget.method_5805() && (double)this.mc.field_1724.method_5739(this.currentTarget) <= this.aimRange.get() && this.shouldRotate()) {
         class_243 aimPos = this.getAimPos(this.currentTarget);
         RotationManager.setRotationSupplier(this, RotationManager.Priority.HIGH, () -> aimPos, this.rotationSpeed.get(), false);
      }

      if (this.resetTimer <= 0) {
         this.stopAiming();
      }

   }

   private boolean isHoldingWeapon() {
      if (this.mc.field_1724 == null) {
         return false;
      } else {
         class_1792 item = this.mc.field_1724.method_6047().method_7909();
         return item instanceof class_9362 || item instanceof class_1743 || item instanceof class_1829;
      }
   }

   private int findBestMace() {
      int bestSlot = -1;
      int maxDensity = -1;

      for(int i = 0; i < 9; ++i) {
         class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
         if (stack.method_7909() instanceof class_9362) {
            int densityLevel = this.getDensityLevel(stack);
            if (densityLevel > maxDensity) {
               maxDensity = densityLevel;
               bestSlot = i;
            }
         }
      }

      return bestSlot;
   }

   private int getDensityLevel(class_1799 stack) {
      if (stack.method_7960()) {
         return 0;
      } else {
         class_9304 enchantments = (class_9304)stack.method_57824(class_9334.field_49633);
         if (enchantments == null) {
            return 0;
         } else {
            for(class_6880<class_1887> entry : enchantments.method_57534()) {
               if (entry.method_40230().isPresent()) {
                  String id = ((class_5321)entry.method_40230().get()).method_29177().method_12832();
                  if (id.contains("density")) {
                     return enchantments.method_57536(entry);
                  }
               }
            }

            return 0;
         }
      }
   }

   private int findAxe() {
      for(int i = 0; i < 9; ++i) {
         if (this.mc.field_1724.method_31548().method_5438(i).method_7909() instanceof class_1743) {
            return i;
         }
      }

      return -1;
   }

   private void attackTarget() {
      if (!this.hasAttackedThisCycle) {
         this.pressAttackKey();
         this.hasAttackedThisCycle = true;
      }
   }

   private void pressAttackKey() {
      class_304 var2 = this.mc.field_1690.field_1886;
      if (var2 instanceof KeyBindingAccessor accessor) {
         accessor.setTimesPressed(accessor.getTimesPressed() + 1);
      }

   }

   private void stopAiming() {
      RotationManager.clearTarget(this);
      this.originalSlot = -1;
   }

   private class_1657 findTarget() {
      return this.mc.field_1724 != null && this.mc.field_1687 != null ? (class_1657)this.mc.field_1687.method_18456().stream().filter((p) -> p != this.mc.field_1724 && p.method_5805() && !p.method_7337() && !p.method_7325()).filter((p) -> (double)this.mc.field_1724.method_5739(p) <= this.aimRange.get()).filter((p) -> !this.ignoreFriends.get() || !FriendManager.getInstance().isFriend(p.method_5667())).min(Comparator.comparingDouble((p) -> (double)this.mc.field_1724.method_5739(p))).orElse(null) : null;
   }

   protected void onEnable(class_310 client) {
      if (this.mc.field_1724 != null) {
         this.highestY = this.mc.field_1724.method_23318();
         this.wasOnGround = this.mc.field_1724.method_24828();
      }

   }

   protected void onDisable(class_310 client) {
      RotationManager.stop(this);
      this.currentTarget = null;
      this.maceClicksLeft = 0;
      this.lastComboTime = 0L;
      this.resetTimer = 0;
      this.originalSlot = -1;
      this.wasOnGround = true;
      this.hasAttackedThisCycle = false;
   }

   private void toggle() {
      this.setEnabled(!this.isEnabled());
   }
}
