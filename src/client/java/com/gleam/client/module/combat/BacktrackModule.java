package com.gleam.client.module.combat;

import com.gleam.client.config.GleamConfig;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2684;
import net.minecraft.class_2743;
import net.minecraft.class_2777;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_634;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public class BacktrackModule implements GleamConfig.ConfigSerializable {
   private boolean enabled = false;
   private Mode mode;
   private int latencyMs;
   private int smartMinMs;
   private int smartMaxMs;
   private float range;
   private float smartFov;
   private final ConcurrentLinkedQueue<QueuedPacket> queue;
   private final Set<Integer> smartTargets;
   private volatile boolean releasing;
   private static final BacktrackModule INSTANCE = new BacktrackModule();

   public static BacktrackModule getInstance() {
      return INSTANCE;
   }

   private BacktrackModule() {
      this.mode = BacktrackModule.Mode.LATENCY;
      this.latencyMs = 120;
      this.smartMinMs = 45;
      this.smartMaxMs = 160;
      this.range = 6.0F;
      this.smartFov = 35.0F;
      this.queue = new ConcurrentLinkedQueue();
      this.smartTargets = ConcurrentHashMap.newKeySet();
      this.releasing = false;
      GleamConfig.register("backtrack", this);
   }

   public void onTick() {
      if (!this.enabled) {
         this.queue.clear();
         this.smartTargets.clear();
      } else {
         this.updateSmartTargets();
         this.flushReadyPackets();
      }
   }

   public boolean queueMoveEntity(class_2684 packet) {
      int id = this.getMoveEntityId(packet);
      return this.queuePacket(BacktrackModule.PacketType.MOVE, packet, id);
   }

   public boolean queueTeleportEntity(class_2777 packet) {
      return this.queuePacket(BacktrackModule.PacketType.TELEPORT, packet, packet.method_11916());
   }

   public boolean queueEntityMotion(class_2743 packet) {
      return this.queuePacket(BacktrackModule.PacketType.MOTION, packet, packet.method_11818());
   }

   private boolean queuePacket(PacketType type, Object packet, int entityId) {
      if (this.enabled && !this.releasing && entityId >= 0) {
         if (!RenderSystem.isOnRenderThread()) {
            return false;
         } else {
            class_310 mc = class_310.method_1551();
            if (mc.field_1687 != null && mc.field_1724 != null) {
               class_1297 entity = mc.field_1687.method_8469(entityId);
               if (entity instanceof class_1657 && entity != mc.field_1724) {
                  int delay = this.delayFor(entity);
                  if (delay <= 0) {
                     return false;
                  } else {
                     this.queue.offer(new QueuedPacket(type, packet, System.currentTimeMillis() + (long)delay));
                     return true;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private int delayFor(class_1297 entity) {
      if (this.mode == BacktrackModule.Mode.LATENCY) {
         return this.latencyMs;
      } else if (!this.smartTargets.contains(entity.method_5628())) {
         return 0;
      } else {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 == null) {
            return this.smartMinMs;
         } else {
            double dist = (double)mc.field_1724.method_5739(entity);
            double t = (double)1.0F - Math.min((double)1.0F, Math.max((double)0.0F, dist / (double)Math.max(1.0F, this.range)));
            return this.smartMinMs + (int)Math.round((double)(this.smartMaxMs - this.smartMinMs) * t);
         }
      }
   }

   private int getMoveEntityId(class_2684 packet) {
      if (!RenderSystem.isOnRenderThread()) {
         return -1;
      } else {
         class_310 mc = class_310.method_1551();
         if (mc.field_1687 == null) {
            return -1;
         } else {
            class_1297 entity = packet.method_11645(mc.field_1687);
            return entity == null ? -1 : entity.method_5628();
         }
      }
   }

   private void updateSmartTargets() {
      this.smartTargets.clear();
      if (this.mode == BacktrackModule.Mode.SMART) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null && mc.field_1687 != null) {
            if (mc.field_1765 != null && mc.field_1765.method_17783() == class_240.field_1331) {
               class_1297 e = ((class_3966)mc.field_1765).method_17782();
               if (e instanceof class_1657 && e != mc.field_1724 && mc.field_1724.method_5739(e) <= this.range) {
                  this.smartTargets.add(e.method_5628());
                  return;
               }
            }

            class_243 eye = mc.field_1724.method_5836(1.0F);
            class_243 look = mc.field_1724.method_5720().method_1029();

            for(class_1657 player : mc.field_1687.method_18456()) {
               if (player != mc.field_1724 && player.method_5805() && !(mc.field_1724.method_5739(player) > this.range)) {
                  class_243 toTarget = player.method_5836(1.0F).method_1020(eye).method_1029();
                  double dot = Math.max((double)-1.0F, Math.min((double)1.0F, look.method_1026(toTarget)));
                  double angle = Math.toDegrees(Math.acos(dot));
                  if (angle <= (double)this.smartFov) {
                     this.smartTargets.add(player.method_5628());
                  }
               }
            }

         }
      }
   }

   private void flushReadyPackets() {
      class_310 mc = class_310.method_1551();
      class_634 listener = mc.method_1562();
      if (listener != null) {
         long now = System.currentTimeMillis();
         int count = this.queue.size();

         for(int i = 0; i < count; ++i) {
            QueuedPacket queued = (QueuedPacket)this.queue.poll();
            if (queued == null) {
               return;
            }

            if (queued.releaseAtMillis > now) {
               this.queue.offer(queued);
            } else {
               this.releasing = true;

               try {
                  switch (queued.type.ordinal()) {
                     case 0:
                        listener.method_11155((class_2684)queued.packet);
                        break;
                     case 1:
                        listener.method_11086((class_2777)queued.packet);
                        break;
                     case 2:
                        listener.method_11132((class_2743)queued.packet);
                  }
               } finally {
                  this.releasing = false;
               }
            }
         }

      }
   }

   public JsonObject toJson() {
      JsonObject o = new JsonObject();
      o.addProperty("enabled", this.enabled);
      o.addProperty("mode", this.mode.name());
      o.addProperty("latencyMs", this.latencyMs);
      o.addProperty("smartMinMs", this.smartMinMs);
      o.addProperty("smartMaxMs", this.smartMaxMs);
      o.addProperty("range", this.range);
      o.addProperty("smartFov", this.smartFov);
      return o;
   }

   public void fromJson(JsonObject o) {
      if (o.has("enabled")) {
         this.enabled = o.get("enabled").getAsBoolean();
      }

      if (o.has("mode")) {
         this.mode = parseMode(o.get("mode").getAsString());
      }

      if (o.has("latencyMs")) {
         this.setLatencyMs(o.get("latencyMs").getAsInt());
      }

      if (o.has("smartMinMs")) {
         this.setSmartMinMs(o.get("smartMinMs").getAsInt());
      }

      if (o.has("smartMaxMs")) {
         this.setSmartMaxMs(o.get("smartMaxMs").getAsInt());
      }

      if (o.has("range")) {
         this.setRange(o.get("range").getAsFloat());
      }

      if (o.has("smartFov")) {
         this.setSmartFov(o.get("smartFov").getAsFloat());
      }

   }

   private static Mode parseMode(String value) {
      try {
         return BacktrackModule.Mode.valueOf(value.toUpperCase());
      } catch (IllegalArgumentException var2) {
         return BacktrackModule.Mode.LATENCY;
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
      if (!enabled) {
         this.queue.clear();
         this.smartTargets.clear();
      }

   }

   public Mode getMode() {
      return this.mode;
   }

   public void setMode(Mode mode) {
      this.mode = mode;
      this.queue.clear();
      this.smartTargets.clear();
   }

   public int getLatencyMs() {
      return this.latencyMs;
   }

   public void setLatencyMs(int latencyMs) {
      this.latencyMs = clamp(latencyMs, 0, 500);
   }

   public int getSmartMinMs() {
      return this.smartMinMs;
   }

   public void setSmartMinMs(int smartMinMs) {
      this.smartMinMs = clamp(smartMinMs, 0, 500);
      if (this.smartMinMs > this.smartMaxMs) {
         this.smartMaxMs = this.smartMinMs;
      }

   }

   public int getSmartMaxMs() {
      return this.smartMaxMs;
   }

   public void setSmartMaxMs(int smartMaxMs) {
      this.smartMaxMs = clamp(smartMaxMs, 0, 500);
      if (this.smartMaxMs < this.smartMinMs) {
         this.smartMinMs = this.smartMaxMs;
      }

   }

   public float getRange() {
      return this.range;
   }

   public void setRange(float range) {
      this.range = Math.max(1.0F, Math.min(12.0F, range));
   }

   public float getSmartFov() {
      return this.smartFov;
   }

   public void setSmartFov(float smartFov) {
      this.smartFov = Math.max(1.0F, Math.min(120.0F, smartFov));
   }

   public String statusString() {
      return String.format("[Backtrack] %s | Mode:%s | Latency:%dms | Smart:%d-%dms Range:%.1f FOV:%.0f | Queue:%d", this.enabled ? "§aON§r" : "§cOFF§r", "§e" + this.mode.name().toLowerCase() + "§r", this.latencyMs, this.smartMinMs, this.smartMaxMs, this.range, this.smartFov, this.queue.size());
   }

   private static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }

   @Environment(EnvType.CLIENT)
   public static enum Mode {
      LATENCY,
      SMART;

      // $FF: synthetic method
      private static Mode[] $values() {
         return new Mode[]{LATENCY, SMART};
      }
   }

   @Environment(EnvType.CLIENT)
   private static enum PacketType {
      MOVE,
      TELEPORT,
      MOTION;

      // $FF: synthetic method
      private static PacketType[] $values() {
         return new PacketType[]{MOVE, TELEPORT, MOTION};
      }
   }

   @Environment(EnvType.CLIENT)
   private static record QueuedPacket(PacketType type, Object packet, long releaseAtMillis) {
   }
}
