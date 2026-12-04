package com.gleam.client.module.impl;

import com.gleam.client.module.setting.BoolSetting;
import com.gleam.client.module.ModuleCategory;
import com.gleam.client.module.setting.ModeSetting;
import com.gleam.client.module.Module;
import com.gleam.client.module.setting.NumberSetting;
import com.gleam.client.util.RotationManager;
import com.gleam.client.util.render.RenderUtils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;

@Environment(EnvType.CLIENT)
public class PearlCatchModule extends Module {
   private final class_310 mc = class_310.method_1551();
   private final NumberSetting rotationStrength = add(new NumberSetting("Rotation Speed", 15.0F, 1.0F, 20.0F));
   private final ModeSetting rotPattern = add(new ModeSetting("Pattern", "Sine", "Sine", "Smooth", "Linear", "Instant"));
   private final NumberSetting rotRandom = add(new NumberSetting("Randomness", 0.0F, 0.0F, 1.0F));
   private final BoolSetting silentRotation = add(new BoolSetting("Silent Aim", true));
   private final NumberSetting predictionTicks = add(new NumberSetting("Max Sim Ticks", 30.0F, 20.0F, 50.0F));
   private final BoolSetting showTrajectory = add(new BoolSetting("Show Trajectory", true));
   private static final double PEARL_GRAVITY = 0.03;
   private static final double PEARL_DRAG = 0.99;
   private static final double PEARL_INITIAL_SPEED = (double)1.5F;
   private static final double WIND_CHARGE_SPEED = (double)1.5F;
   private static final double WIND_CHARGE_DRAG = (double)1.0F;
   private static final double WIND_CHARGE_GRAVITY = (double)0.0F;
   private static final double WIND_CHARGE_ACCELERATION = (double)0.0F;
   private static final int THROW_DELAY_TICKS = 2;
   private State currentState;
   private int originalSlot;
   private int pearlThrowTick;
   private int executionTimer;
   private class_243 pearlStartPos;
   private class_243 pearlStartVel;
   private class_243 playerVelAtThrow;
   private List<class_243> predictedPearlPath;
   private class_243 renderIntercept;
   private class_243 renderAim;

   public PearlCatchModule() {
      super("pearlcatch", "PearlCatch", "BETA ASF.", ModuleCategory.MOVEMENT);
      this.currentState = PearlCatchModule.State.IDLE;
      this.originalSlot = -1;
      this.pearlThrowTick = 0;
      this.executionTimer = 0;
      this.pearlStartPos = class_243.field_1353;
      this.pearlStartVel = class_243.field_1353;
      this.playerVelAtThrow = class_243.field_1353;
      this.predictedPearlPath = new ArrayList();
      this.renderIntercept = null;
      this.renderAim = null;
   }

   protected void onEnable(class_310 client) {
      if (this.mc.field_1724 == null) {
         this.toggle();
      } else if (this.hasItem(class_1802.field_8634) && this.hasItem(class_1802.field_49098)) {
         this.currentState = PearlCatchModule.State.THROWING_PEARL;
         this.originalSlot = this.mc.field_1724.method_31548().field_7545;
         this.predictedPearlPath.clear();
         this.renderIntercept = null;
         this.renderAim = null;
         this.executionTimer = 0;
      } else {
         this.toggle();
      }
   }

   protected void onDisable(class_310 client) {
      if (this.mc.field_1724 != null && this.originalSlot != -1) {
         this.mc.field_1724.method_31548().field_7545 = this.originalSlot;
      }

      if (this.mc.field_1690 != null) {
         this.mc.field_1690.field_1904.method_23481(false);
      }

      RotationManager.stop(this);
      this.currentState = PearlCatchModule.State.IDLE;
      this.renderIntercept = null;
      this.renderAim = null;
   }

   public void onTick(class_310 client) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         switch (this.currentState.ordinal()) {
            case 1 -> this.handlePearlThrow();
            case 2 -> this.handleNormalThrow();
            case 3 -> this.handleTracking();
            case 4 -> this.handleExecution();
            case 5 -> this.handleReset();
         }

      }
   }

   private void handlePearlThrow() {
      int pearlSlot = this.findItemSlot(class_1802.field_8634);
      if (pearlSlot == -1) {
         this.toggle();
      } else {
         this.mc.field_1724.method_31548().field_7545 = pearlSlot;
         this.mc.field_1690.field_1904.method_23481(true);
         this.pearlStartPos = this.mc.field_1724.method_33571();
         this.playerVelAtThrow = this.mc.field_1724.method_18798();
         class_243 throwDirection = this.mc.field_1724.method_5828(1.0F);
         class_243 inheritedVelocity = new class_243(this.playerVelAtThrow.field_1352, this.mc.field_1724.method_24828() ? (double)0.0F : this.playerVelAtThrow.field_1351, this.playerVelAtThrow.field_1350);
         this.pearlStartVel = throwDirection.method_1021((double)1.5F).method_1019(inheritedVelocity);
         this.simulateProjectile(this.pearlStartPos, this.pearlStartVel, 0.99, 0.03, (double)0.0F, this.predictedPearlPath);
         if (!this.predictedPearlPath.isEmpty() && this.isInterceptPossible()) {
            this.currentState = PearlCatchModule.State.TRACKING;
            this.pearlThrowTick = this.mc.field_1724.field_6012;
         } else {
            this.currentState = PearlCatchModule.State.NORMAL_THROW;
            this.executionTimer = 0;
         }
      }
   }

   private void handleNormalThrow() {
      this.mc.field_1690.field_1904.method_23481(true);
      ++this.executionTimer;
      if (this.executionTimer > 1) {
         this.mc.field_1690.field_1904.method_23481(false);
         this.mc.field_1724.method_31548().field_7545 = this.originalSlot;
         this.toggle();
      }

   }

   private void handleTracking() {
      this.mc.field_1690.field_1904.method_23481(false);
      int ticksSinceThrow = this.mc.field_1724.field_6012 - this.pearlThrowTick;
      if (ticksSinceThrow >= this.predictedPearlPath.size() - 5) {
         RotationManager.clearTarget(this);
         this.currentState = PearlCatchModule.State.RESETTING;
      } else if (ticksSinceThrow >= 1) {
         if (ticksSinceThrow > 60) {
            RotationManager.clearTarget(this);
            this.currentState = PearlCatchModule.State.RESETTING;
         } else {
            SolverResult result = this.solveIntercept(ticksSinceThrow);
            if (result != null) {
               this.renderIntercept = result.interceptPos;
               this.renderAim = result.aimDirection;
               RotationManager.setRotationSupplier(this, RotationManager.Priority.HIGHEST, () -> result.aimDirection, this.rotationStrength.get(), this.getRotationMode(), this.rotRandom.get(), this.silentRotation.get(), false);
               if (RotationManager.isRotationComplete(1.5F)) {
                  int windSlot = this.findItemSlot(class_1802.field_49098);
                  if (windSlot != -1) {
                     this.mc.field_1724.method_31548().field_7545 = windSlot;
                     this.currentState = PearlCatchModule.State.EXECUTING_CATCH;
                     this.executionTimer = 0;
                  }
               }
            } else {
               this.renderIntercept = null;
               RotationManager.clearTarget(this);
            }

         }
      }
   }

   private void handleExecution() {
      int windSlot = this.findItemSlot(class_1802.field_49098);
      if (windSlot == -1) {
         RotationManager.clearTarget(this);
         this.currentState = PearlCatchModule.State.RESETTING;
      } else {
         this.mc.field_1724.method_31548().field_7545 = windSlot;
         this.mc.field_1690.field_1904.method_23481(true);
         ++this.executionTimer;
         if (this.executionTimer > 3) {
            RotationManager.clearTarget(this);
            this.currentState = PearlCatchModule.State.RESETTING;
         }

      }
   }

   private void handleReset() {
      this.mc.field_1690.field_1904.method_23481(false);
      if (RotationManager.isActive() && this.executionTimer <= 10) {
         ++this.executionTimer;
      } else {
         RotationManager.stop(this);
         this.mc.field_1724.method_31548().field_7545 = this.originalSlot;
         this.toggle();
      }

   }

   private RotationManager.RotationMode getRotationMode() {
      try {
         return RotationManager.RotationMode.valueOf(this.rotPattern.get().toUpperCase());
      } catch (Exception var2) {
         return RotationManager.RotationMode.SINE;
      }
   }

   private void simulateProjectile(class_243 startPos, class_243 startVel, double drag, double gravity, double acceleration, List<class_243> output) {
      output.clear();
      class_243 pos = startPos;
      class_243 vel = startVel;
      int maxTicks = (int)this.predictionTicks.get();

      for(int i = 0; i < maxTicks; ++i) {
         output.add(pos);
         vel = vel.method_1023((double)0.0F, gravity, (double)0.0F);
         if (acceleration != (double)0.0F) {
            vel = vel.method_1019(vel.method_1029().method_1021(acceleration));
         }

         vel = vel.method_1021(drag);
         pos = pos.method_1019(vel);
         if (pos.field_1351 < (double)-64.0F) {
            break;
         }
      }

   }

   private boolean isInterceptPossible() {
      class_243 windStartPos = this.mc.field_1724.method_33571();
      class_243 currentPlayerVel = this.mc.field_1724.method_18798();
      class_243 inheritedVelocity = new class_243(currentPlayerVel.field_1352, this.mc.field_1724.method_24828() ? (double)0.0F : currentPlayerVel.field_1351, currentPlayerVel.field_1350);

      for(int pearlTick = 5; pearlTick < Math.min(this.predictedPearlPath.size(), 50); ++pearlTick) {
         class_243 pearlPos = (class_243)this.predictedPearlPath.get(pearlTick);
         class_243 aimDir = pearlPos.method_1020(windStartPos).method_1029();
         List<class_243> windPath = new ArrayList();
         class_243 windVel = aimDir.method_1021((double)1.5F).method_1019(inheritedVelocity);
         this.simulateProjectile(windStartPos, windVel, (double)1.0F, (double)0.0F, (double)0.0F, windPath);

         for(int w = 0; w < Math.min(windPath.size(), pearlTick - 2); ++w) {
            int pearlIdx = w + 2;
            if (pearlIdx >= this.predictedPearlPath.size()) {
               break;
            }

            if (((class_243)windPath.get(w)).method_1022((class_243)this.predictedPearlPath.get(pearlIdx)) < (double)3.0F) {
               return true;
            }
         }
      }

      return false;
   }

   private SolverResult solveIntercept(int currentPearlTick) {
      class_243 windStartPos = this.mc.field_1724.method_33571();
      class_243 currentPlayerVel = this.mc.field_1724.method_18798();
      class_243 inheritedVelocity = new class_243(currentPlayerVel.field_1352, this.mc.field_1724.method_24828() ? (double)0.0F : currentPlayerVel.field_1351, currentPlayerVel.field_1350);
      SolverResult bestResult = null;
      double bestDistance = Double.MAX_VALUE;
      int searchStart = currentPearlTick + 2;
      int searchEnd = Math.min(this.predictedPearlPath.size(), currentPearlTick + 50);

      for(int targetPearlTick = searchStart; targetPearlTick < searchEnd; ++targetPearlTick) {
         class_243 targetPearlPos = (class_243)this.predictedPearlPath.get(targetPearlTick);
         class_243 baseAim = targetPearlPos.method_1020(windStartPos).method_1029();

         for(double yawOff = -0.3; yawOff <= 0.3; yawOff += 0.05) {
            for(double pitchOff = -0.3; pitchOff <= 0.3; pitchOff += 0.05) {
               class_243 testAim = this.rotateVector(baseAim, pitchOff, yawOff);
               List<class_243> windPath = new ArrayList();
               class_243 windVel = testAim.method_1021((double)1.5F).method_1019(inheritedVelocity);
               this.simulateProjectile(windStartPos, windVel, (double)1.0F, (double)0.0F, (double)0.0F, windPath);

               for(int w = 0; w < windPath.size(); ++w) {
                  int pearlIdx = currentPearlTick + w + 2;
                  if (pearlIdx >= this.predictedPearlPath.size()) {
                     break;
                  }

                  double dist = ((class_243)windPath.get(w)).method_1022((class_243)this.predictedPearlPath.get(pearlIdx));
                  if (dist < bestDistance && dist < (double)1.5F) {
                     bestDistance = dist;
                     class_243 aimPoint = windStartPos.method_1019(testAim.method_1021((double)100.0F));
                     bestResult = new SolverResult((class_243)this.predictedPearlPath.get(pearlIdx), aimPoint, pearlIdx - currentPearlTick);
                  }
               }
            }
         }
      }

      if (bestResult != null && bestDistance < 1.2) {
         return this.refineAim(windStartPos, inheritedVelocity, bestResult, currentPearlTick);
      } else {
         return bestResult;
      }
   }

   private SolverResult refineAim(class_243 windStartPos, class_243 inheritedVelocity, SolverResult coarse, int currentPearlTick) {
      class_243 coarseAim = coarse.aimDirection.method_1020(windStartPos).method_1029();
      SolverResult bestResult = coarse;
      double bestDistance = Double.MAX_VALUE;

      for(double yawOff = -0.04; yawOff <= 0.04; yawOff += 0.01) {
         for(double pitchOff = -0.04; pitchOff <= 0.04; pitchOff += 0.01) {
            class_243 testAim = this.rotateVector(coarseAim, pitchOff, yawOff);
            List<class_243> windPath = new ArrayList();
            class_243 windVel = testAim.method_1021((double)1.5F).method_1019(inheritedVelocity);
            this.simulateProjectile(windStartPos, windVel, (double)1.0F, (double)0.0F, (double)0.0F, windPath);

            for(int w = 0; w < windPath.size(); ++w) {
               int pearlIdx = currentPearlTick + w + 2;
               if (pearlIdx >= this.predictedPearlPath.size()) {
                  break;
               }

               double dist = ((class_243)windPath.get(w)).method_1022((class_243)this.predictedPearlPath.get(pearlIdx));
               if (dist < bestDistance) {
                  bestDistance = dist;
                  class_243 aimPoint = windStartPos.method_1019(testAim.method_1021((double)100.0F));
                  bestResult = new SolverResult((class_243)this.predictedPearlPath.get(pearlIdx), aimPoint, pearlIdx - currentPearlTick);
               }
            }
         }
      }

      return bestResult;
   }

   private class_243 rotateVector(class_243 vec, double pitchOffset, double yawOffset) {
      double x = vec.field_1352;
      double y = vec.field_1351;
      double z = vec.field_1350;
      double cosYaw = Math.cos(yawOffset);
      double sinYaw = Math.sin(yawOffset);
      double newX = x * cosYaw - z * sinYaw;
      double newZ = x * sinYaw + z * cosYaw;
      double cosPitch = Math.cos(pitchOffset);
      double sinPitch = Math.sin(pitchOffset);
      double newY = y * cosPitch - newZ * sinPitch;
      newZ = y * sinPitch + newZ * cosPitch;
      return (new class_243(newX, newY, newZ)).method_1029();
   }

   private int findItemSlot(class_1792 item) {
      for(int i = 0; i < 9; ++i) {
         if (this.mc.field_1724.method_31548().method_5438(i).method_7909() == item) {
            return i;
         }
      }

      return -1;
   }

   private boolean hasItem(class_1792 item) {
      return this.findItemSlot(item) != -1;
   }

   public void onWorldRender(class_4587 matrices, float tickDelta) {
      if (this.showTrajectory.get() && !this.predictedPearlPath.isEmpty() && this.mc.field_1724 != null) {
         class_4184 camera = this.mc.field_1773.method_19418();
         class_243 cameraPos = camera.method_19326();
         class_4597.class_4598 vertexConsumers = this.mc.method_22940().method_23000();
         matrices.method_22903();
         matrices.method_22904(-cameraPos.field_1352, -cameraPos.field_1351, -cameraPos.field_1350);

         for(int i = 0; i < this.predictedPearlPath.size() - 1; ++i) {
            class_243 pos = (class_243)this.predictedPearlPath.get(i);
            class_243 nextPos = (class_243)this.predictedPearlPath.get(i + 1);
            float progress = (float)i / (float)this.predictedPearlPath.size();
            int r = 0;
            int g = (int)(255.0F - progress * 100.0F);
            int b = 255;
            RenderUtils.drawLine(matrices, vertexConsumers, pos, nextPos, new Color(r, g, b), 0.78431374F);
         }

         if (this.renderIntercept != null) {
            double size = 0.3;
            class_238 interceptBox = new class_238(this.renderIntercept.field_1352 - size, this.renderIntercept.field_1351 - size, this.renderIntercept.field_1350 - size, this.renderIntercept.field_1352 + size, this.renderIntercept.field_1351 + size, this.renderIntercept.field_1350 + size);
            RenderUtils.drawBox(matrices, vertexConsumers, interceptBox, new Color(0, 255, 0), 0.7058824F, true);
            class_243 playerPos = this.mc.field_1724.method_33571();
            RenderUtils.drawLine(matrices, vertexConsumers, playerPos, this.renderIntercept, new Color(255, 255, 0), 0.5882353F);
         }

         if (this.renderAim != null) {
            class_243 playerPos = this.mc.field_1724.method_33571();
            class_243 aimDir = this.renderAim.method_1020(playerPos).method_1029().method_1021((double)50.0F);
            class_243 aimEnd = playerPos.method_1019(aimDir);
            RenderUtils.drawLine(matrices, vertexConsumers, playerPos, aimEnd, new Color(255, 0, 0), 0.78431374F);
         }

         matrices.method_22909();
         vertexConsumers.method_22993();
      }
   }

   @Environment(EnvType.CLIENT)
   private static enum State {
      IDLE,
      THROWING_PEARL,
      NORMAL_THROW,
      TRACKING,
      EXECUTING_CATCH,
      RESETTING;

      // $FF: synthetic method
      private static State[] $values() {
         return new State[]{IDLE, THROWING_PEARL, NORMAL_THROW, TRACKING, EXECUTING_CATCH, RESETTING};
      }
   }

   @Environment(EnvType.CLIENT)
   private static record SolverResult(class_243 interceptPos, class_243 aimDirection, int ticksFromNow) {
   }

   private void toggle() {
      this.setEnabled(!this.isEnabled());
   }
}
