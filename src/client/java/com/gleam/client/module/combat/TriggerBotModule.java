package com.gleam.client.module.combat;

import com.gleam.client.config.GleamConfig;
import com.google.gson.JsonObject;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public class TriggerBotModule implements GleamConfig.ConfigSerializable {
   private boolean enabled = false;
   private TargetType targetType;
   private AttackMode attackMode;
   private int cooldownTicks;
   private static final TriggerBotModule INSTANCE = new TriggerBotModule();

   public static TriggerBotModule getInstance() {
      return INSTANCE;
   }

   private TriggerBotModule() {
      this.targetType = TriggerBotModule.TargetType.ALL;
      this.attackMode = TriggerBotModule.AttackMode.NORMAL;
      this.cooldownTicks = 0;
      GleamConfig.register("triggerbot", this);
   }

   public void onTick() {
      if (this.enabled) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null) {
            if (mc.method_1569()) {
               class_1657 player = mc.field_1724;
               if (this.cooldownTicks > 0) {
                  --this.cooldownTicks;
               } else if (mc.field_1765 != null && mc.field_1765.method_17783() == class_240.field_1331) {
                  class_1297 target = ((class_3966)mc.field_1765).method_17782();
                  if (target instanceof class_1309) {
                     class_1309 living = (class_1309)target;
                     if (living.method_5805()) {
                        if (target == player) {
                           return;
                        }

                        if (!this.isValidTargetType(target)) {
                           return;
                        }

                        switch (this.attackMode.ordinal()) {
                           case 0:
                           default:
                              break;
                           case 1:
                              if (!this.canCrit(player)) {
                                 return;
                              }
                              break;
                           case 2:
                              if (!this.canSweep(player)) {
                                 return;
                              }
                        }

                        mc.field_1761.method_2918(player, target);
                        player.method_6104(class_1268.field_5808);
                        this.cooldownTicks = 5 + ThreadLocalRandom.current().nextInt(4);
                        return;
                     }
                  }

               }
            }
         }
      }
   }

   private boolean isValidTargetType(class_1297 e) {
      boolean var10000;
      switch (this.targetType.ordinal()) {
         case 0 -> var10000 = true;
         case 1 -> var10000 = e instanceof class_1657;
         case 2 -> var10000 = e instanceof class_1588;
         case 3 -> var10000 = e instanceof class_1429;
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private boolean canCrit(class_1657 player) {
      if (player.method_24828()) {
         return false;
      } else if (player.method_18798().field_1351 >= (double)0.0F) {
         return false;
      } else if (player.method_5624()) {
         return false;
      } else if (!player.method_5799() && !player.method_5771()) {
         return !player.method_6101();
      } else {
         return false;
      }
   }

   private boolean canSweep(class_1657 player) {
      if (!player.method_24828()) {
         return false;
      } else {
         return player.method_5624();
      }
   }

   public JsonObject toJson() {
      JsonObject o = new JsonObject();
      o.addProperty("enabled", this.enabled);
      o.addProperty("targetType", this.targetType.name());
      o.addProperty("attackMode", this.attackMode.name());
      return o;
   }

   public void fromJson(JsonObject o) {
      if (o.has("enabled")) {
         this.enabled = o.get("enabled").getAsBoolean();
      }

      if (o.has("targetType")) {
         this.targetType = parseTargetType(o.get("targetType").getAsString());
      }

      if (o.has("attackMode")) {
         this.attackMode = parseAttackMode(o.get("attackMode").getAsString());
      }

      if (o.has("critical") && o.get("critical").getAsBoolean()) {
         this.attackMode = TriggerBotModule.AttackMode.CRITICAL;
      }

      if (o.has("sweepAttack") && o.get("sweepAttack").getAsBoolean()) {
         this.attackMode = TriggerBotModule.AttackMode.SWEEP;
      }

   }

   private static TargetType parseTargetType(String s) {
      try {
         return TriggerBotModule.TargetType.valueOf(s.toUpperCase());
      } catch (IllegalArgumentException var2) {
         return TriggerBotModule.TargetType.ALL;
      }
   }

   private static AttackMode parseAttackMode(String s) {
      try {
         return TriggerBotModule.AttackMode.valueOf(s.toUpperCase());
      } catch (IllegalArgumentException var2) {
         return TriggerBotModule.AttackMode.NORMAL;
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean v) {
      this.enabled = v;
      if (!v) {
         this.cooldownTicks = 0;
      }

   }

   public TargetType getTargetType() {
      return this.targetType;
   }

   public void setTargetType(TargetType v) {
      this.targetType = v;
   }

   public AttackMode getAttackMode() {
      return this.attackMode;
   }

   public void setAttackMode(AttackMode v) {
      this.attackMode = v;
   }

   public String statusString() {
      return String.format("[TriggerBot] %s | Target:%s | Mode:%s", this.enabled ? "§aON§r" : "§cOFF§r", "§e" + this.targetType.name().toLowerCase() + "§r", "§e" + this.attackMode.name().toLowerCase() + "§r");
   }

   @Environment(EnvType.CLIENT)
   public static enum TargetType {
      ALL,
      PLAYER,
      MOB,
      ANIMAL;

      // $FF: synthetic method
      private static TargetType[] $values() {
         return new TargetType[]{ALL, PLAYER, MOB, ANIMAL};
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum AttackMode {
      NORMAL,
      CRITICAL,
      SWEEP;

      // $FF: synthetic method
      private static AttackMode[] $values() {
         return new AttackMode[]{NORMAL, CRITICAL, SWEEP};
      }
   }
}
