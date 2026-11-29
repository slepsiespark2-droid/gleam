package com.gleam.client.module.combat;

import com.gleam.client.config.GleamConfig;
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
import net.minecraft.class_243;
import net.minecraft.class_268;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class AimAssistModule implements GleamConfig.ConfigSerializable {
   private boolean enabled = false;
   private float fov = 90.0F;
   private float aimReach = 6.0F;
   private boolean aimVertical = true;
   private boolean aimHorizontal = true;
   private boolean smoothAim = true;
   private float speedYaw = 45.0F;
   private float complimentYaw = 15.0F;
   private float speedPitch = 45.0F;
   private float complimentPitch = 15.0F;
   private boolean targetPlayers = true;
   private boolean targetMobs = true;
   private boolean targetAnimals = false;
   private boolean pBot = true;
   private boolean onlyOnClick = false;
   private boolean onlyOnSword = false;
   private boolean ignoreTeam = false;
   private static final AimAssistModule INSTANCE = new AimAssistModule();
   private volatile boolean aimActive = false;
   private volatile class_1297 lockedTarget = null;

   public static AimAssistModule getInstance() {
      return INSTANCE;
   }

   private AimAssistModule() {
      GleamConfig.register("aimassist", this);
   }

   public void onTick(boolean isAttackDown) {
      if (this.enabled && (!this.onlyOnClick || isAttackDown)) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null) {
            if (this.onlyOnSword && !this.isHoldingSword(mc)) {
               this.aimActive = false;
               this.lockedTarget = null;
            } else {
               this.lockedTarget = this.findBestTarget(mc);
               this.aimActive = this.lockedTarget != null;
            }
         } else {
            this.aimActive = false;
            this.lockedTarget = null;
         }
      } else {
         this.aimActive = false;
         this.lockedTarget = null;
      }
   }

   public void onRenderFrame(float partialTick) {
      if (this.aimActive && this.lockedTarget != null) {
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
            if (!(dist > (double)this.aimReach)) {
               double angle = this.angleTo(mc, e, 1.0F);
               if (!(angle > (double)this.fov / (double)2.0F) && angle < bestAngle) {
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
               if (!this.targetPlayers) {
                  return false;
               }

               if (this.pBot && this.isBotPlayer(p)) {
                  return false;
               }

               if (this.ignoreTeam && this.isTeammate(self, p)) {
                  return false;
               }
            } else if (e instanceof class_1588) {
               if (!this.targetMobs) {
                  return false;
               }
            } else {
               if (!(e instanceof class_1429)) {
                  return false;
               }

               if (!this.targetAnimals) {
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
      class_243 tEye = target.method_5836(partialTick);
      class_243 diff = tEye.method_1020(eye);
      double hDist = diff.method_37267();
      float targetYaw = (float)Math.toDegrees(Math.atan2(-diff.field_1352, diff.field_1350));
      float targetPitch = (float)Math.toDegrees(-Math.atan2(diff.field_1351, hDist));
      float currentYaw = self.method_36454();
      float currentPitch = self.method_36455();
      float newYaw = currentYaw;
      float newPitch = currentPitch;
      ThreadLocalRandom rng = ThreadLocalRandom.current();
      if (this.aimHorizontal) {
         double n = (double)wrapDegrees((double)(targetYaw - currentYaw));
         if (this.smoothAim) {
            if (Math.abs(n) > 0.05) {
               double compliment = n * (rng.nextDouble((double)this.complimentYaw - 1.47328, (double)this.complimentYaw + 2.48293) / (double)100.0F);
               double primary = n / ((double)101.0F - rng.nextDouble((double)this.speedYaw - 4.723847, (double)this.speedYaw));
               newYaw = currentYaw + (float)(compliment + primary);
            }
         } else {
            newYaw = targetYaw;
         }
      }

      if (this.aimVertical) {
         double p = (double)wrapDegrees((double)(targetPitch - currentPitch));
         if (this.smoothAim) {
            if (Math.abs(p) > 0.05) {
               double compliment = p * (rng.nextDouble((double)this.complimentPitch - 1.47328, (double)this.complimentPitch + 2.48293) / (double)100.0F);
               double primary = p / ((double)101.0F - rng.nextDouble((double)this.speedPitch - 4.723847, (double)this.speedPitch));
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
      JsonObject o = new JsonObject();
      o.addProperty("enabled", this.enabled);
      o.addProperty("fov", this.fov);
      o.addProperty("aimReach", this.aimReach);
      o.addProperty("aimVertical", this.aimVertical);
      o.addProperty("aimHorizontal", this.aimHorizontal);
      o.addProperty("smoothAim", this.smoothAim);
      o.addProperty("speedYaw", this.speedYaw);
      o.addProperty("complimentYaw", this.complimentYaw);
      o.addProperty("speedPitch", this.speedPitch);
      o.addProperty("complimentPitch", this.complimentPitch);
      o.addProperty("targetPlayers", this.targetPlayers);
      o.addProperty("targetMobs", this.targetMobs);
      o.addProperty("targetAnimals", this.targetAnimals);
      o.addProperty("pBot", this.pBot);
      o.addProperty("onlyOnClick", this.onlyOnClick);
      o.addProperty("onlyOnSword", this.onlyOnSword);
      o.addProperty("ignoreTeam", this.ignoreTeam);
      return o;
   }

   public void fromJson(JsonObject o) {
      if (o.has("enabled")) {
         this.enabled = o.get("enabled").getAsBoolean();
      }

      if (o.has("fov")) {
         this.fov = o.get("fov").getAsFloat();
      }

      if (o.has("aimReach")) {
         this.aimReach = o.get("aimReach").getAsFloat();
      }

      if (o.has("aimVertical")) {
         this.aimVertical = o.get("aimVertical").getAsBoolean();
      }

      if (o.has("aimHorizontal")) {
         this.aimHorizontal = o.get("aimHorizontal").getAsBoolean();
      }

      if (o.has("smoothAim")) {
         this.smoothAim = o.get("smoothAim").getAsBoolean();
      }

      if (o.has("speedYaw")) {
         this.speedYaw = o.get("speedYaw").getAsFloat();
      }

      if (o.has("complimentYaw")) {
         this.complimentYaw = o.get("complimentYaw").getAsFloat();
      }

      if (o.has("speedPitch")) {
         this.speedPitch = o.get("speedPitch").getAsFloat();
      }

      if (o.has("complimentPitch")) {
         this.complimentPitch = o.get("complimentPitch").getAsFloat();
      }

      if (o.has("smoothSpeed") && !o.has("speedYaw")) {
         float legacy = o.get("smoothSpeed").getAsFloat() * 10.0F;
         this.speedYaw = this.speedPitch = legacy;
         this.complimentYaw = this.complimentPitch = Math.max(2.0F, legacy / 3.0F);
      }

      if (o.has("targetPlayers")) {
         this.targetPlayers = o.get("targetPlayers").getAsBoolean();
      }

      if (o.has("targetMobs")) {
         this.targetMobs = o.get("targetMobs").getAsBoolean();
      }

      if (o.has("targetAnimals")) {
         this.targetAnimals = o.get("targetAnimals").getAsBoolean();
      }

      if (o.has("pBot")) {
         this.pBot = o.get("pBot").getAsBoolean();
      }

      if (o.has("onlyOnClick")) {
         this.onlyOnClick = o.get("onlyOnClick").getAsBoolean();
      }

      if (o.has("onlyOnSword")) {
         this.onlyOnSword = o.get("onlyOnSword").getAsBoolean();
      }

      if (o.has("ignoreTeam")) {
         this.ignoreTeam = o.get("ignoreTeam").getAsBoolean();
      }

   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean v) {
      this.enabled = v;
   }

   public float getFov() {
      return this.fov;
   }

   public void setFov(float v) {
      this.fov = Math.max(1.0F, Math.min(360.0F, v));
   }

   public float getAimReach() {
      return this.aimReach;
   }

   public void setAimReach(float v) {
      this.aimReach = Math.max(1.0F, Math.min(100.0F, v));
   }

   public boolean isAimVertical() {
      return this.aimVertical;
   }

   public void setAimVertical(boolean v) {
      this.aimVertical = v;
   }

   public boolean isAimHorizontal() {
      return this.aimHorizontal;
   }

   public void setAimHorizontal(boolean v) {
      this.aimHorizontal = v;
   }

   public boolean isSmoothAim() {
      return this.smoothAim;
   }

   public void setSmoothAim(boolean v) {
      this.smoothAim = v;
   }

   public float getSpeedYaw() {
      return this.speedYaw;
   }

   public void setSpeedYaw(float v) {
      this.speedYaw = Math.max(5.0F, Math.min(100.0F, v));
   }

   public float getComplimentYaw() {
      return this.complimentYaw;
   }

   public void setComplimentYaw(float v) {
      this.complimentYaw = Math.max(2.0F, Math.min(97.0F, v));
   }

   public float getSpeedPitch() {
      return this.speedPitch;
   }

   public void setSpeedPitch(float v) {
      this.speedPitch = Math.max(5.0F, Math.min(100.0F, v));
   }

   public float getComplimentPitch() {
      return this.complimentPitch;
   }

   public void setComplimentPitch(float v) {
      this.complimentPitch = Math.max(2.0F, Math.min(97.0F, v));
   }

   public boolean isTargetPlayers() {
      return this.targetPlayers;
   }

   public void setTargetPlayers(boolean v) {
      this.targetPlayers = v;
   }

   public boolean isTargetMobs() {
      return this.targetMobs;
   }

   public void setTargetMobs(boolean v) {
      this.targetMobs = v;
   }

   public boolean isTargetAnimals() {
      return this.targetAnimals;
   }

   public void setTargetAnimals(boolean v) {
      this.targetAnimals = v;
   }

   public boolean isPBot() {
      return this.pBot;
   }

   public void setPBot(boolean v) {
      this.pBot = v;
   }

   public boolean isOnlyOnClick() {
      return this.onlyOnClick;
   }

   public void setOnlyOnClick(boolean v) {
      this.onlyOnClick = v;
   }

   public boolean isOnlyOnSword() {
      return this.onlyOnSword;
   }

   public void setOnlyOnSword(boolean v) {
      this.onlyOnSword = v;
   }

   public boolean isIgnoreTeam() {
      return this.ignoreTeam;
   }

   public void setIgnoreTeam(boolean v) {
      this.ignoreTeam = v;
   }

   public String statusString() {
      return String.format("[AimAssist] %s | FOV:%.0f Reach:%.1f | H:%s V:%s | Smooth:%s(Y:%.0f/%.0f P:%.0f/%.0f) | Targets:%s%s%s | PBot:%s | Click:%s | Sword:%s | Team:%s", this.enabled ? "§aON§r" : "§cOFF§r", this.fov, this.aimReach, this.aimHorizontal ? "§aY§r" : "§cN§r", this.aimVertical ? "§aY§r" : "§cN§r", this.smoothAim ? "§aON§r" : "§cOFF§r", this.speedYaw, this.complimentYaw, this.speedPitch, this.complimentPitch, this.targetPlayers ? "Players " : "", this.targetMobs ? "Mobs " : "", this.targetAnimals ? "Animals" : "", this.pBot ? "§aON§r" : "§cOFF§r", this.onlyOnClick ? "§aON§r" : "§cOFF§r", this.onlyOnSword ? "§aON§r" : "§cOFF§r", this.ignoreTeam ? "§aIgnore§r" : "§cTarget§r");
   }
}
