package com.gleam.client.module.combat;

import com.gleam.client.config.GleamConfig;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public class AutoCrystalModule implements GleamConfig.ConfigSerializable {
   private boolean enabled = false;
   private int minCps = 10;
   private int maxCps = 16;
   private boolean autoObsidian = false;
   private boolean autoCrystal = false;
   private int delayTicks = 0;
   private static final AutoCrystalModule INSTANCE = new AutoCrystalModule();
   private boolean wasUseDown = false;

   public static AutoCrystalModule getInstance() {
      return INSTANCE;
   }

   private AutoCrystalModule() {
      GleamConfig.register("autocrystal", this);
   }

   public void onTick() {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null) {
         if (mc.method_1569()) {
            class_1657 player = mc.field_1724;
            if (this.autoObsidian) {
               this.tickAutoObsidian(mc, player);
            }

            if (this.autoCrystal) {
               this.tickAutoCrystalSwitch(mc, player);
            }

            if (this.enabled) {
               if (!mc.field_1690.field_1904.method_1434()) {
                  this.delayTicks = 0;
               } else if (this.isHoldingCrystal(player)) {
                  class_239 hr = mc.field_1765;
                  if (hr != null && hr.method_17783() == class_240.field_1332) {
                     class_3965 bhr = (class_3965)hr;
                     class_2338 face = bhr.method_17777();
                     class_2338 top = face.method_10093(class_2350.field_11036);
                     if (this.isValidBase(mc, face)) {
                        if (this.delayTicks > 0) {
                           --this.delayTicks;
                        } else {
                           if (mc.field_1687.method_22347(top)) {
                              class_243 hitVec = class_243.method_24955(top);
                              mc.field_1761.method_2896((class_746)player, class_1268.field_5808, new class_3965(hitVec, class_2350.field_11036, face, false));
                           }

                           class_238 searchBox = (new class_238(face)).method_1014((double)3.0F);
                           List<class_1297> crystals = mc.field_1687.method_8333((class_1297)null, searchBox, (e) -> e.method_5864() == class_1299.field_6110);
                           if (!crystals.isEmpty()) {
                              class_1297 nearest = (class_1297)crystals.get(0);
                              double bestDist = player.method_5858(nearest);

                              for(class_1297 c : crystals) {
                                 double d = player.method_5858(c);
                                 if (d < bestDist) {
                                    bestDist = d;
                                    nearest = c;
                                 }
                              }

                              mc.field_1761.method_2918(player, nearest);
                              player.method_6104(class_1268.field_5808);
                           }

                           this.delayTicks = this.nextDelay();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private int nextDelay() {
      int lo = Math.max(1, Math.min(this.minCps, 100));
      int hi = Math.max(lo, Math.min(this.maxCps, 100));
      int cps = lo == hi ? lo : lo + ThreadLocalRandom.current().nextInt(hi - lo + 1);
      return Math.max(1, 20 / cps);
   }

   private boolean isHoldingCrystal(class_1657 player) {
      return player.method_6047().method_7909() == class_1802.field_8301;
   }

   private boolean isValidBase(class_310 mc, class_2338 pos) {
      class_2248 block = mc.field_1687.method_8320(pos).method_26204();
      return block == class_2246.field_10540 || block == class_2246.field_9987;
   }

   private void tickAutoObsidian(class_310 mc, class_1657 player) {
      boolean useDown = mc.field_1690.field_1904.method_1434();
      boolean justPressed = useDown && !this.wasUseDown;
      this.wasUseDown = useDown;
      if (justPressed) {
         class_239 hr = mc.field_1765;
         if (hr != null && hr.method_17783() == class_240.field_1332) {
            class_1792 held = player.method_6047().method_7909();
            if (held != class_1802.field_8281 && held != class_1802.field_8301) {
               for(int slot = 0; slot < 9; ++slot) {
                  if (player.method_31548().method_5438(slot).method_7909() == class_1802.field_8281) {
                     player.method_31548().field_7545 = slot;
                     return;
                  }
               }

            }
         }
      }
   }

   private void tickAutoCrystalSwitch(class_310 mc, class_1657 player) {
      class_239 hr = mc.field_1765;
      if (hr != null && hr.method_17783() == class_240.field_1332) {
         if (this.isValidBase(mc, ((class_3965)hr).method_17777())) {
            if (player.method_6047().method_7909() != class_1802.field_8301) {
               for(int slot = 0; slot < 9; ++slot) {
                  if (player.method_31548().method_5438(slot).method_7909() == class_1802.field_8301) {
                     player.method_31548().field_7545 = slot;
                     return;
                  }
               }

            }
         }
      }
   }

   public JsonObject toJson() {
      JsonObject o = new JsonObject();
      o.addProperty("enabled", this.enabled);
      o.addProperty("minCps", this.minCps);
      o.addProperty("maxCps", this.maxCps);
      o.addProperty("autoObsidian", this.autoObsidian);
      o.addProperty("autoCrystal", this.autoCrystal);
      return o;
   }

   public void fromJson(JsonObject o) {
      if (o.has("enabled")) {
         this.enabled = o.get("enabled").getAsBoolean();
      }

      if (o.has("minCps")) {
         this.minCps = o.get("minCps").getAsInt();
      }

      if (o.has("maxCps")) {
         this.maxCps = o.get("maxCps").getAsInt();
      }

      if (o.has("autoObsidian")) {
         this.autoObsidian = o.get("autoObsidian").getAsBoolean();
      }

      if (o.has("autoCrystal")) {
         this.autoCrystal = o.get("autoCrystal").getAsBoolean();
      }

   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean v) {
      this.enabled = v;
      if (!v) {
         this.delayTicks = 0;
      }

   }

   public int getMinCps() {
      return this.minCps;
   }

   public void setMinCps(int v) {
      this.minCps = Math.max(1, Math.min(v, 100));
      if (this.minCps > this.maxCps) {
         this.maxCps = this.minCps;
      }

   }

   public int getMaxCps() {
      return this.maxCps;
   }

   public void setMaxCps(int v) {
      this.maxCps = Math.max(1, Math.min(v, 100));
      if (this.maxCps < this.minCps) {
         this.minCps = this.maxCps;
      }

   }

   public boolean isAutoObsidian() {
      return this.autoObsidian;
   }

   public void setAutoObsidian(boolean v) {
      this.autoObsidian = v;
   }

   public boolean isAutoCrystal() {
      return this.autoCrystal;
   }

   public void setAutoCrystal(boolean v) {
      this.autoCrystal = v;
   }

   public String statusString() {
      return String.format("[AutoCrystal] %s | CPS:%d-%d | AutoObs:%s | AutoCrys:%s", this.enabled ? "§aON§r" : "§cOFF§r", this.minCps, this.maxCps, this.autoObsidian ? "§aON§r" : "§cOFF§r", this.autoCrystal ? "§aON§r" : "§cOFF§r");
   }
}
