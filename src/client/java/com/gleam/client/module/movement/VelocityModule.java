package com.gleam.client.module.movement;

import com.gleam.client.config.GleamConfig;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class VelocityModule implements GleamConfig.ConfigSerializable {
   private boolean enabled = false;
   private Mode mode;
   private int jumpPendingTicks;
   private static final VelocityModule INSTANCE = new VelocityModule();

   public static VelocityModule getInstance() {
      return INSTANCE;
   }

   private VelocityModule() {
      this.mode = VelocityModule.Mode.JUMP_RESET;
      this.jumpPendingTicks = 0;
      GleamConfig.register("velocity", this);
   }

   public void onHurt() {
      if (this.enabled) {
         switch (this.mode.ordinal()) {
            case 0:
               this.jumpPendingTicks = 1;
            default:
         }
      }
   }

   public void onTick() {
      if (this.enabled) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null) {
            switch (this.mode.ordinal()) {
               case 0:
                  this.tickJumpReset(mc.field_1724);
               default:
            }
         }
      }
   }

   private void tickJumpReset(class_1657 player) {
      if (this.jumpPendingTicks > 0) {
         --this.jumpPendingTicks;
         if (player.method_24828()) {
            player.method_6043();
         } else {
            this.jumpPendingTicks = 0;
         }

      }
   }

   public JsonObject toJson() {
      JsonObject o = new JsonObject();
      o.addProperty("enabled", this.enabled);
      o.addProperty("mode", this.mode.name());
      return o;
   }

   public void fromJson(JsonObject o) {
      if (o.has("enabled")) {
         this.enabled = o.get("enabled").getAsBoolean();
      }

      if (o.has("mode")) {
         this.mode = parseMode(o.get("mode").getAsString());
      }

   }

   private static Mode parseMode(String s) {
      try {
         return VelocityModule.Mode.valueOf(s.toUpperCase());
      } catch (IllegalArgumentException var2) {
         return VelocityModule.Mode.JUMP_RESET;
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean v) {
      this.enabled = v;
      if (!v) {
         this.jumpPendingTicks = 0;
      }

   }

   public Mode getMode() {
      return this.mode;
   }

   public void setMode(Mode v) {
      this.mode = v;
      this.jumpPendingTicks = 0;
   }

   public String statusString() {
      Object[] var10001 = new Object[]{this.enabled ? "§aON§r" : "§cOFF§r", null};
      String var10004 = this.mode.name().toLowerCase();
      var10001[1] = "§e" + var10004.replace('_', ' ') + "§r";
      return String.format("[Velocity] %s | Mode:%s", var10001);
   }

   @Environment(EnvType.CLIENT)
   public static enum Mode {
      JUMP_RESET;

      // $FF: synthetic method
      private static Mode[] $values() {
         return new Mode[]{JUMP_RESET};
      }
   }
}
