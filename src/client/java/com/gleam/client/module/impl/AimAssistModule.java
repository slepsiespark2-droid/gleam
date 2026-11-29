package com.gleam.client.module.impl;

import com.gleam.client.module.Module;
import com.gleam.client.module.ModuleCategory;
import com.gleam.client.module.setting.BoolSetting;
import com.gleam.client.module.setting.NumberSetting;
import com.google.gson.JsonObject;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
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
   private final BoolSetting smoothAim = add(new BoolSetting("Smooth Aim", true));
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
   // Not shown in the GUI (config-file only, like the original).
   private float complimentYaw = 15.0F;
   private float complimentPitch = 15.0F;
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
   }

   /** Called every rendered frame by GameRendererMixin. */
   public void onRenderFrame(float partialTick) {
      if (this.isEnabled() && this.aimActive && this.lockedTarget != null) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null && mc.field_1755 == null) {
            this.aimAtEntity(mc, this.lockedTarget, partialTick);
         }
      }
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

   private void aimAtEntity(class_310 mc, class_1297 target, float partialTick) {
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
      ThreadLocalRandom rng = ThreadLocalRandom.current();
      if (this.aimHorizontal.get()) {
         double n = (double)wrapDegrees((double)(targetYaw - currentYaw));
         if (this.smoothAim.get()) {
            if (Math.abs(n) > 0.05) {
               double compliment = n * (rng.nextDouble((double)this.complimentYaw - 1.47328, (double)this.complimentYaw + 2.48293) / (double)100.0F);
               double primary = n / ((double)101.0F - rng.nextDouble((double)this.speedYaw.get() - 4.723847, (double)this.speedYaw.get()));
               newYaw = currentYaw + (float)(compliment + primary);
            }
         } else {
            newYaw = targetYaw;
         }
      }

      if (this.aimVertical.get()) {
         double p = (double)wrapDegrees((double)(targetPitch - currentPitch));
         if (this.smoothAim.get()) {
            if (Math.abs(p) > 0.05) {
               double compliment = p * (rng.nextDouble((double)this.complimentPitch - 1.47328, (double)this.complimentPitch + 2.48293) / (double)100.0F);
               double primary = p / ((double)101.0F - rng.nextDouble((double)this.speedPitch.get() - 4.723847, (double)this.speedPitch.get()));
               newPitch = currentPitch + (float)(compliment + primary);
            }
         } else {
            newPitch = targetPitch;
         }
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

   public JsonObject toJson() {
      JsonObject o = super.toJson();
      o.addProperty("complimentYaw", this.complimentYaw);
      o.addProperty("complimentPitch", this.complimentPitch);
      return o;
   }

   public void fromJson(JsonObject o) {
      super.fromJson(o);
      if (o.has("complimentYaw")) {
         this.complimentYaw = o.get("complimentYaw").getAsFloat();
      }
      if (o.has("complimentPitch")) {
         this.complimentPitch = o.get("complimentPitch").getAsFloat();
      }
   }
}
