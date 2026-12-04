package com.gleam.client.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;

@Environment(EnvType.CLIENT)
public class RotationManager {
   private static final class_310 mc = class_310.method_1551();
   private static final SecureRandom random = new SecureRandom();
   private static Supplier<class_243> targetSupplier = null;
   private static boolean isActive = false;
   private static boolean isSilent = false;
   private static double baseStrength = (double)5.0F;
   private static double randomness = (double)0.0F;
   private static long reactionDelayMs = 0L;
   private static RotationMode mode;
   private static boolean isReleasing;
   private static boolean isYawOnly;
   private static Object currentOwner;
   private static Priority currentPriority;
   private static float visualYaw;
   private static float visualPitch;
   private static float finalYaw;
   private static float finalPitch;
   private static float lastSetYaw;
   private static float lastSetPitch;
   private static long lastTime;
   private static long lastInputTime;
   private static final List<MouseInput> inputBuffer;
   private static double accumulatedYaw;
   private static double accumulatedPitch;
   private static long nextReactionTime;
   private static boolean hasReacted;
   private static class_243 lastKnownTarget;
   private static long lastTargetUpdateTime;
   private static boolean lostTarget;
   private static long targetLossTime;
   private static final Object LEGACY_OWNER;

   public static void setRotationSupplier(Object owner, Priority priority, Supplier<class_243> supplier, double str, RotationMode rotMode, double rand, boolean silent, boolean yawOnly) {
      setRotationSupplier(owner, priority, supplier, str, rotMode, rand, 0L, silent, yawOnly);
   }

   public static void setRotationSupplier(Object owner, Priority priority, Supplier<class_243> supplier, double str, RotationMode rotMode, double rand, long reactionTime, boolean silent, boolean yawOnly) {
      if (mc.field_1724 != null) {
         if (!isActive || currentOwner == owner || priority.ordinal() >= currentPriority.ordinal()) {
            if (!isActive || isReleasing || currentOwner != owner) {
               isActive = true;
               isReleasing = false;
               currentOwner = owner;
               currentPriority = priority;
               float currentYaw = mc.field_1724.method_36454();
               float currentPitch = mc.field_1724.method_36455();
               visualYaw = currentYaw;
               visualPitch = currentPitch;
               finalYaw = currentYaw;
               finalPitch = currentPitch;
               lastSetYaw = currentYaw;
               lastSetPitch = currentPitch;
               inputBuffer.clear();
               accumulatedYaw = (double)0.0F;
               accumulatedPitch = (double)0.0F;
               hasReacted = reactionTime <= 0L;
               nextReactionTime = System.currentTimeMillis() + reactionTime;
            }

            targetSupplier = supplier;
            baseStrength = str;
            mode = rotMode;
            randomness = rand;
            reactionDelayMs = reactionTime;
            isSilent = silent;
            isYawOnly = yawOnly;
            lastTime = System.nanoTime();
         }
      }
   }

   public static void setRotationSupplier(Object owner, Priority priority, Supplier<class_243> supplier, double str, boolean silent) {
      setRotationSupplier(owner, priority, supplier, str, RotationManager.RotationMode.SMOOTH, (double)0.0F, 0L, silent, false);
   }

   public static void clearTarget() {
      clearTarget(LEGACY_OWNER);
   }

   public static void stop() {
      forceStop();
   }

   public static void clearTarget(Object owner) {
      if (isActive && !isReleasing) {
         if (currentOwner == owner || currentOwner == null) {
            targetSupplier = null;
            isReleasing = true;
         }

      }
   }

   public static void stop(Object owner) {
      if (isActive && (currentOwner == null || currentOwner == owner)) {
         forceStop();
      }
   }

   private static void forceStop() {
      if (isSilent && mc.field_1724 != null) {
         mc.field_1724.method_36456(visualYaw);
         mc.field_1724.field_5982 = visualYaw;
         if (!isYawOnly) {
            mc.field_1724.method_36457(visualPitch);
            mc.field_1724.field_6004 = visualPitch;
         }
      }

      isActive = false;
      targetSupplier = null;
      isReleasing = false;
      currentOwner = null;
      currentPriority = RotationManager.Priority.LOWEST;
      inputBuffer.clear();
      accumulatedYaw = (double)0.0F;
      accumulatedPitch = (double)0.0F;
      lastKnownTarget = null;
   }

   public static void update(float tickDelta) {
      if (isActive && mc.field_1724 != null) {
         long currentTime = System.currentTimeMillis();
         float mouseYawDelta = class_3532.method_15393(mc.field_1724.method_36454() - lastSetYaw);
         float mousePitchDelta = mc.field_1724.method_36455() - lastSetPitch;
         if (isSilent) {
            visualYaw += mouseYawDelta;
            visualPitch = class_3532.method_15363(visualPitch + mousePitchDelta, -90.0F, 90.0F);
         } else {
            visualYaw = mc.field_1724.method_36454();
            visualPitch = mc.field_1724.method_36455();
         }

         boolean isAiming = targetSupplier != null && !isReleasing;
         if (isAiming && !hasReacted) {
            if (currentTime < nextReactionTime) {
               return;
            }

            hasReacted = true;
         }

         float targetYaw;
         float targetPitch;
         if (isAiming) {
            class_243 targetPos = (class_243)targetSupplier.get();
            if (targetPos == null) {
               isReleasing = true;
               return;
            }

            float[] needed = calculateRotationsToPos(targetPos, finalYaw);
            targetYaw = needed[0];
            targetPitch = needed[1];
            if (randomness > (double)0.0F) {
               double jitter = randomness * 0.2;
               targetYaw += (float)(random.nextGaussian() * jitter);
               targetPitch += (float)(random.nextGaussian() * jitter);
            }
         } else {
            if (!isReleasing) {
               forceStop();
               return;
            }

            targetYaw = visualYaw;
            targetPitch = visualPitch;
            if (Math.abs(class_3532.method_15393(targetYaw - finalYaw)) < 1.0F && Math.abs(targetPitch - finalPitch) < 1.0F) {
               forceStop();
               return;
            }
         }

         applyRotationStep(targetYaw, targetPitch);
         mc.field_1724.method_36456(finalYaw);
         if (!isYawOnly) {
            mc.field_1724.method_36457(finalPitch);
         }

         lastSetYaw = finalYaw;
         lastSetPitch = finalPitch;
      } else {
         if (isActive) {
            forceStop();
         }

      }
   }

   private static void applyRotationStep(float targetYaw, float targetPitch) {
      float yawDiff = class_3532.method_15393(targetYaw - finalYaw);
      float pitchDiff = targetPitch - finalPitch;
      double turnSpeed = baseStrength * (0.85 + random.nextDouble() * 0.3);
      double absYaw = (double)Math.abs(yawDiff);
      double absPitch = (double)Math.abs(pitchDiff);
      double dist = Math.sqrt(absYaw * absYaw + absPitch * absPitch);
      if (!(dist < 0.1)) {
         double moveSpeed = turnSpeed;
         if (mode != RotationManager.RotationMode.SMOOTH && mode != RotationManager.RotationMode.SINE) {
            if (mode == RotationManager.RotationMode.LINEAR) {
               moveSpeed = Math.min(turnSpeed, dist);
            } else if (mode == RotationManager.RotationMode.INSTANT) {
               moveSpeed = dist;
            }
         } else {
            if (dist < (double)10.0F) {
               double slowdown = dist / (double)10.0F;
               moveSpeed = turnSpeed * Math.max(slowdown, 0.1);
            }

            moveSpeed = Math.min(moveSpeed, dist);
         }

         double yawMove = (double)yawDiff / dist * moveSpeed;
         double pitchMove = (double)pitchDiff / dist * moveSpeed;
         finalYaw += (float)applyGCD(yawMove);
         finalPitch += (float)applyGCD(pitchMove);
         finalPitch = class_3532.method_15363(finalPitch, -90.0F, 90.0F);
      }
   }

   private static double applyGCD(double deltaRotation) {
      float sensitivity = ((Double)mc.field_1690.method_42495().method_41753()).floatValue();
      float f = sensitivity * 0.6F + 0.2F;
      float gcd = f * f * f * 1.2F;
      long steps = Math.round(deltaRotation / (double)gcd);
      return (double)((float)steps * gcd);
   }

   private static void generateNaturalInputs(float currentYaw, float currentPitch, double targetYawDelta, double targetPitchDelta, double speedMultiplier) {
   }

   private static void processInputBuffer() {
      inputBuffer.clear();
   }

   private static double calculateHumanSpeed(double distance) {
      return (double)1.0F;
   }

   public static float[] calculateRotationsToPos(class_243 targetPos, float currentYaw) {
      if (mc.field_1724 == null) {
         return new float[]{0.0F, 0.0F};
      } else {
         class_243 playerPos = mc.field_1724.method_33571();
         double deltaX = targetPos.field_1352 - playerPos.field_1352;
         double deltaY = targetPos.field_1351 - playerPos.field_1351;
         double deltaZ = targetPos.field_1350 - playerPos.field_1350;
         double dist = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
         float baseYaw = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
         float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, dist)));
         float yawDiff = baseYaw - currentYaw;
         float unwrappedYaw = currentYaw + class_3532.method_15393(yawDiff);
         return new float[]{unwrappedYaw, class_3532.method_15363(pitch, -90.0F, 90.0F)};
      }
   }

   public static boolean isActive() {
      return isActive;
   }

   public static boolean isSilentRotationActive() {
      return isActive && isSilent;
   }

   public static float getVisualYaw() {
      return isActive ? visualYaw : (mc.field_1724 != null ? mc.field_1724.method_36454() : 0.0F);
   }

   public static float getVisualPitch() {
      return isActive ? visualPitch : (mc.field_1724 != null ? mc.field_1724.method_36455() : 0.0F);
   }

   public static float getFinalYaw() {
      return isActive ? finalYaw : (mc.field_1724 != null ? mc.field_1724.method_36454() : 0.0F);
   }

   public static float getFinalPitch() {
      return isActive ? finalPitch : (mc.field_1724 != null ? mc.field_1724.method_36455() : 0.0F);
   }

   public static boolean isRotationComplete(float threshold) {
      if (isActive && targetSupplier != null && !isReleasing) {
         class_243 targetPos = (class_243)targetSupplier.get();
         if (targetPos == null) {
            return false;
         } else {
            float[] targetRots = calculateRotationsToPos(targetPos, finalYaw);
            float yawDiff = Math.abs(class_3532.method_15393(finalYaw - targetRots[0]));
            float pitchDiff = Math.abs(class_3532.method_15393(finalPitch - targetRots[1]));
            return yawDiff < threshold && (isYawOnly || pitchDiff < threshold);
         }
      } else {
         return false;
      }
   }

   static {
      mode = RotationManager.RotationMode.SMOOTH;
      isReleasing = false;
      isYawOnly = false;
      currentOwner = null;
      currentPriority = RotationManager.Priority.LOWEST;
      lastTime = -1L;
      lastInputTime = 0L;
      inputBuffer = new ArrayList();
      accumulatedYaw = (double)0.0F;
      accumulatedPitch = (double)0.0F;
      nextReactionTime = 0L;
      hasReacted = false;
      lastKnownTarget = null;
      lastTargetUpdateTime = 0L;
      lostTarget = false;
      targetLossTime = 0L;
      LEGACY_OWNER = new Object();
   }

   @Environment(EnvType.CLIENT)
   public static enum Priority {
      LOWEST,
      LOW,
      NORMAL,
      HIGH,
      HIGHEST;

      // $FF: synthetic method
      private static Priority[] $values() {
         return new Priority[]{LOWEST, LOW, NORMAL, HIGH, HIGHEST};
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum RotationMode {
      INSTANT,
      SMOOTH,
      SINE,
      LINEAR;

      // $FF: synthetic method
      private static RotationMode[] $values() {
         return new RotationMode[]{INSTANT, SMOOTH, SINE, LINEAR};
      }
   }

   @Environment(EnvType.CLIENT)
   private static class MouseInput {
      double yaw;
      double pitch;
      long timestamp;

      MouseInput(double y, double p, long t) {
         this.yaw = y;
         this.pitch = p;
         this.timestamp = t;
      }
   }
}
