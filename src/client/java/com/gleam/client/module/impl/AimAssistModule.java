package com.gleam.client.module.impl;

import com.gleam.client.module.Module;
import com.gleam.client.module.ModuleCategory;
import com.gleam.client.module.setting.BoolSetting;
import com.gleam.client.module.setting.NumberSetting;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1829;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_268;
import net.minecraft.class_310;

/** Ported from the original Gleam AimAssist; logic unchanged, settings moved onto the Module framework. */
@Environment(EnvType.CLIENT)
public class AimAssistModule extends Module {
   private static AimAssistModule instance;

   private final NumberSetting fov = add(new NumberSetting("FOV", 90.0F, 1.0F, 360.0F));
   private final NumberSetting aimReach = add(new NumberSetting("Reach", 6.0F, 1.0F, 20.0F));
   // Always on and hidden: not registered with add(), so it is not shown in the GUI or saved in configs.
   private final BoolSetting smoothAim = new BoolSetting("Smooth Aim", true);
   private final NumberSetting speedYaw = add(new NumberSetting("Speed Yaw", 45.0F, 5.0F, 100.0F));
   private final NumberSetting speedPitch = add(new NumberSetting("Speed Pitch", 45.0F, 5.0F, 100.0F));
   private final BoolSetting aimHorizontal = add(new BoolSetting("Horizontal", true));
   private final BoolSetting aimVertical = add(new BoolSetting("Vertical", true));
   // Multipoint: 0% = hitbox center, 100% = point of the hitbox closest to you. Per axis.
   private final NumberSetting multipointHorizontal = add(new NumberSetting("Multipoint Horizontal", 0.0F, 0.0F, 100.0F));
   private final NumberSetting multipointVertical = add(new NumberSetting("Multipoint Vertical", 0.0F, 0.0F, 100.0F));
   private final BoolSetting targetPlayers = add(new BoolSetting("Target Players", true));
   private final BoolSetting targetMobs = add(new BoolSetting("Target Mobs", true));
   private final BoolSetting targetAnimals = add(new BoolSetting("Target Animals", false));
   private final BoolSetting pBot = add(new BoolSetting("Filter Bots", true));
   private final BoolSetting onlyOnClick = add(new BoolSetting("Only On Click", false));
   private final BoolSetting onlyOnSword = add(new BoolSetting("Only On Sword", false));
   private final BoolSetting ignoreTeam = add(new BoolSetting("Ignore Team", false));
   private long lastFrameNanos = 0L;
   private volatile boolean aimActive = false;
   private volatile class_1297 lockedTarget = null;

   public AimAssistModule() {
      super("aimassist", "Aim Assist", "Aim assist combat module", ModuleCategory.COMBAT);
      instance = this;
   }

   public static AimAssistModule getInstance() {
      return instance;
   }

   public void onTick(class_310 mc) {
      boolean isAttackDown = mc.field_1690.field_1886.method_1434();
      if (this.onlyOnClick.get() && !isAttackDown) {
         this.reset();
      } else if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null) {
         if (this.onlyOnSword.get() && !this.isHoldingSword(mc)) {
            this.reset();
         } else {
            this.lockedTarget = this.findBestTarget(mc);
            this.aimActive = this.lockedTarget != null;
         }
      } else {
         this.reset();
      }
   }

   protected void onDisable(class_310 mc) {
      this.reset();
   }

   private void reset() {
      this.aimActive = false;
      this.lockedTarget = null;
      this.lastFrameNanos = 0L;
   }

   /** Called every rendered frame by GameRendererMixin. */
   public void onRenderFrame(float partialTick) {
      if (this.isEnabled() && this.aimActive && this.lockedTarget != null) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null && mc.field_1755 == null) {
            long now = System.nanoTime();
            // Real frame time, so turning speed does not depend on FPS (first frame assumes 60 FPS).
            float dt = this.lastFrameNanos == 0L ? 1.0F / 60.0F : Math.min(0.1F, (float)(now - this.lastFrameNanos) / 1.0E9F);
            this.lastFrameNanos = now;
            this.aimAtEntity(mc, this.lockedTarget, partialTick, dt);
            return;
         }
      }

      this.lastFrameNanos = 0L;
   }

   private boolean isHoldingSword(class_310 mc) {
      class_1799 held = mc.field_1724.method_6047();
      return held.method_7909() instanceof class_1829;
   }

   private class_1297 findBestTarget(class_310 mc) {
      class_1657 self = mc.field_1724;
      class_243 eyePos = self.method_5836(1.0F);
      class_1297 best = null;
      double bestAngle = Double.MAX_VALUE;

      for(class_1297 e : mc.field_1687.method_18112()) {
         if (this.isValidTarget(self, e)) {
            class_243 entityEye = e.method_5836(1.0F);
            double dist = eyePos.method_1022(entityEye);
            if (!(dist > (double)this.aimReach.get())) {
               double angle = this.angleTo(mc, e, 1.0F);
               if (!(angle > (double)this.fov.get() / (double)2.0F) && angle < bestAngle) {
                  bestAngle = angle;
                  best = e;
               }
            }
         }
      }

      return best;
   }

   private boolean isValidTarget(class_1657 self, class_1297 e) {
      if (e == self) {
         return false;
      } else if (e instanceof class_1309) {
         class_1309 living = (class_1309)e;
         if (!living.method_5805()) {
            return false;
         } else {
            if (e instanceof class_1657) {
               class_1657 p = (class_1657)e;
               if (!this.targetPlayers.get()) {
                  return false;
               }

               if (this.pBot.get() && this.isBotPlayer(p)) {
                  return false;
               }

               if (this.ignoreTeam.get() && this.isTeammate(self, p)) {
                  return false;
               }
            } else if (e instanceof class_1588) {
               if (!this.targetMobs.get()) {
                  return false;
               }
            } else {
               if (!(e instanceof class_1429)) {
                  return false;
               }

               if (!this.targetAnimals.get()) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private boolean isTeammate(class_1657 self, class_1657 other) {
      class_268 selfTeam = self.method_5781();
      class_268 otherTeam = other.method_5781();
      if (selfTeam != null && otherTeam != null) {
         return selfTeam == otherTeam;
      } else {
         return false;
      }
   }

   private boolean isBotPlayer(class_1657 p) {
      if (p.field_6012 < 20) {
         return true;
      } else {
         String name = p.method_5477().getString().toLowerCase(Locale.ROOT);
         return name.contains("bot");
      }
   }

   private double angleTo(class_310 mc, class_1297 e, float partialTick) {
      class_1657 self = mc.field_1724;
      class_243 eye = self.method_5836(partialTick);
      class_243 eEye = e.method_5836(partialTick);
      class_243 diff = eEye.method_1020(eye).method_1029();
      float yawRad = (float)Math.toRadians((double)self.method_36454());
      float pitchRad = (float)Math.toRadians((double)self.method_36455());
      class_243 look = new class_243(-Math.sin((double)yawRad) * Math.cos((double)pitchRad), -Math.sin((double)pitchRad), Math.cos((double)yawRad) * Math.cos((double)pitchRad));
      double dot = look.method_1026(diff);
      dot = Math.max((double)-1.0F, Math.min((double)1.0F, dot));
      return Math.toDegrees(Math.acos(dot));
   }

   private void aimAtEntity(class_310 mc, class_1297 target, float partialTick, float dt) {
      class_1657 self = mc.field_1724;
      class_243 eye = self.method_5836(partialTick);
      class_243 tEye = this.aimPoint(eye, target);
      class_243 diff = tEye.method_1020(eye);
      double hDist = diff.method_37267();
      float targetYaw = (float)Math.toDegrees(Math.atan2(-diff.field_1352, diff.field_1350));
      float targetPitch = (float)Math.toDegrees(-Math.atan2(diff.field_1351, hDist));
      float currentYaw = self.method_36454();
      float currentPitch = self.method_36455();
      float newYaw = currentYaw;
      float newPitch = currentPitch;
      boolean smooth = this.smoothAim.get();
      if (this.aimHorizontal.get()) {
         float n = wrapDegrees((double)(targetYaw - currentYaw));
         newYaw = smooth ? currentYaw + smoothStep(n, this.speedYaw.get(), dt) : targetYaw;
      }

      if (this.aimVertical.get()) {
         float p = wrapDegrees((double)(targetPitch - currentPitch));
         newPitch = smooth ? currentPitch + smoothStep(p, this.speedPitch.get(), dt) : targetPitch;
      }

      newPitch = Math.max(-90.0F, Math.min(90.0F, newPitch));
      self.method_36456(newYaw);
      self.method_36457(newPitch);
      if (mc.field_1719 == self) {
         mc.field_1719.method_36456(newYaw);
         mc.field_1719.method_36457(newPitch);
      }

   }

   /**
    * Picks the aim position inside the target's hitbox. 0% = hitbox center, 100% = the point of the hitbox
    * closest to the player's eyes; values in between interpolate. Horizontal controls X/Z (yaw), vertical controls Y (pitch).
    *
    * Intermediary names (from memory, check if the compiler complains): method_5829 = Entity.getBoundingBox,
    * class_238 = Box with field_1323/1322/1321 = minX/minY/minZ and field_1320/1325/1324 = maxX/maxY/maxZ.
    */
   private class_243 aimPoint(class_243 eye, class_1297 target) {
      class_238 box = target.method_5829();
      double cx = (box.field_1323 + box.field_1320) / 2.0;
      double cy = (box.field_1322 + box.field_1325) / 2.0;
      double cz = (box.field_1321 + box.field_1324) / 2.0;
      double nx = Math.max(box.field_1323, Math.min(box.field_1320, eye.field_1352));
      double ny = Math.max(box.field_1322, Math.min(box.field_1325, eye.field_1351));
      double nz = Math.max(box.field_1321, Math.min(box.field_1324, eye.field_1350));
      double h = (double)this.multipointHorizontal.get() / 100.0;
      double v = (double)this.multipointVertical.get() / 100.0;
      return new class_243(cx + (nx - cx) * h, cy + (ny - cy) * v, cz + (nz - cz) * h);
   }

   /**
    * One frame of smooth turning: eases toward the target (exponential, frame-rate independent) and caps the
    * turn rate, so even a 180 degree turn (e.g. FOV 360 locking onto someone behind you) is a smooth sweep
    * that never overshoots. speed 5..100 -> response rate speed*0.25 per second, max turn rate speed*8 deg/s.
    */
   private static float smoothStep(float delta, float speed, float dt) {
      if (Math.abs(delta) <= 0.05F) {
         return 0.0F;
      }

      float factor = 1.0F - (float)Math.exp(-(double)(speed * 0.25F) * (double)dt);
      float step = delta * factor;
      float max = speed * 8.0F * dt;
      return Math.max(-max, Math.min(max, step));
   }

   private static float wrapDegrees(double degrees) {
      degrees %= (double)360.0F;
      if (degrees > (double)180.0F) {
         degrees -= (double)360.0F;
      }

      if (degrees < (double)-180.0F) {
         degrees += (double)360.0F;
      }

      return (float)degrees;
   }
}
