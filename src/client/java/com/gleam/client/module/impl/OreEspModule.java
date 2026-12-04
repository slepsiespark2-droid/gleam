package com.gleam.client.module.impl;

import com.gleam.client.module.Module;
import com.gleam.client.module.ModuleCategory;
import com.gleam.client.module.setting.BoolSetting;
import com.gleam.client.module.setting.NumberSetting;
import com.gleam.client.util.render.RenderUtils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2338;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_9799;

/**
 * Ore ESP: draws translucent boxes on ores through blocks. Written for Gleam (Cyemer has no ore ESP).
 * Box drawing, camera offset and the immediate/allocator pattern are copied from Cyemer's ESP "Utility Blocks".
 * Ores are found by block id text (Block.toString() contains the registry id), cached per block, so no block
 * constants need to be looked up. The world is scanned a couple of layers per tick, so the cost stays small.
 */
@Environment(EnvType.CLIENT)
public class OreEspModule extends Module {
   private static final String[] NAMES = {"Coal", "Iron", "Copper", "Gold", "Redstone", "Lapis", "Diamond", "Emerald", "Ancient Debris", "Nether Quartz"};
   private static final String[] KEYS = {"coal_ore", "iron_ore", "copper_ore", "gold_ore", "redstone_ore", "lapis_ore", "diamond_ore", "emerald_ore", "ancient_debris", "nether_quartz_ore"};
   private static final boolean[] DEFAULTS = {false, true, false, true, true, true, true, true, true, false};
   private static final Color[] COLORS = {
      new Color(60, 60, 60), new Color(216, 175, 147), new Color(224, 123, 83), new Color(255, 215, 0), new Color(255, 30, 30),
      new Color(40, 80, 255), new Color(60, 230, 255), new Color(30, 230, 90), new Color(140, 80, 50), new Color(240, 240, 240)
   };
   private static final int LAYERS_PER_TICK = 2;
   private static final int MAX_ORES = 3000;

   private final class_310 mc = class_310.method_1551();
   private final NumberSetting range = add(new NumberSetting("Range", 24.0F, 8.0F, 48.0F));
   private final NumberSetting alpha = add(new NumberSetting("Alpha %", 45.0F, 10.0F, 100.0F));
   // If boxes disappear behind blocks, switch this off (it picks which of Cyemer's two depth modes is used).
   private final BoolSetting throughBlocks = add(new BoolSetting("Through Blocks", true));
   private final BoolSetting[] ores = new BoolSetting[KEYS.length];
   private final Map<Object, Integer> typeCache = new IdentityHashMap<>();
   private final List<Ore> building = new ArrayList<>();
   private List<Ore> found = new ArrayList<>();
   private int scanRadius = -1;
   private int scanLayer = 0;
   private int originX;
   private int originY;
   private int originZ;

   public OreEspModule() {
      super("oreesp", "Ore ESP", "Shows ores through blocks", ModuleCategory.PLAYER);
      for(int i = 0; i < KEYS.length; ++i) {
         this.ores[i] = add(new BoolSetting(NAMES[i], DEFAULTS[i]));
      }
   }

   protected void onEnable(class_310 client) {
      this.scanRadius = -1;
      this.found = new ArrayList<>();
   }

   protected void onDisable(class_310 client) {
      this.building.clear();
      this.found = new ArrayList<>();
      this.scanRadius = -1;
   }

   public void onTick(class_310 client) {
      if (this.mc.field_1687 == null || this.mc.field_1724 == null) {
         return;
      }

      int r = (int)this.range.get();
      if (this.scanRadius != r) {
         this.scanRadius = r;
         this.startCycle();
      }

      // Drop ores that were mined or replaced since the last scan.
      this.found.removeIf((o) -> this.typeOf(this.mc.field_1687.method_8320(o.pos()).method_26204()) != o.type());

      for(int i = 0; i < LAYERS_PER_TICK; ++i) {
         if (this.scanLayer > this.scanRadius) {
            this.found = new ArrayList<>(this.building);
            this.startCycle();
            break;
         }

         this.scanLayerX(this.scanLayer);
         ++this.scanLayer;
      }
   }

   private void startCycle() {
      this.building.clear();
      this.scanLayer = -this.scanRadius;
      class_2338 p = this.mc.field_1724.method_24515();
      this.originX = p.method_10263();
      this.originY = p.method_10264();
      this.originZ = p.method_10260();
   }

   private void scanLayerX(int layer) {
      int r = this.scanRadius;
      int x = this.originX + layer;
      int minY = Math.max(this.mc.field_1687.method_31607(), this.originY - r);
      int maxY = Math.min(320, this.originY + r);
      class_2338.class_2339 mutable = new class_2338.class_2339();

      for(int z = this.originZ - r; z <= this.originZ + r; ++z) {
         for(int y = minY; y <= maxY; ++y) {
            mutable.method_10103(x, y, z);
            int type = this.typeOf(this.mc.field_1687.method_8320(mutable).method_26204());
            if (type >= 0 && this.building.size() < MAX_ORES) {
               this.building.add(new Ore(new class_2338(x, y, z), type));
            }
         }
      }
   }

   /** Ore index for a block (cached by block identity), or -1 when it is not an ore. */
   private int typeOf(Object block) {
      Integer cached = this.typeCache.get(block);
      if (cached != null) {
         return cached;
      }

      String id = String.valueOf(block).toLowerCase(Locale.ROOT);
      int type = -1;
      for(int i = 0; i < KEYS.length; ++i) {
         if (id.contains(KEYS[i])) {
            type = i;
            break;
         }
      }

      this.typeCache.put(block, type);
      return type;
   }

   public void onWorldRender(class_4587 matrices, float tickDelta) {
      if (this.mc.field_1687 == null || this.mc.field_1724 == null || this.found.isEmpty()) {
         return;
      }

      class_243 cameraPos = this.mc.field_1773.method_19418().method_19326();
      class_2338 playerPos = this.mc.field_1724.method_24515();
      double r = (double)this.range.get();
      double rSq = r * r;
      float a = this.alpha.get() / 100.0F;
      boolean seeThrough = !this.throughBlocks.get();
      class_238 box = new class_238((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F);

      try (class_9799 allocator = new class_9799(65536)) {
         class_4597.class_4598 immediate = class_4597.method_22991(allocator);

         for(Ore ore : this.found) {
            if (!this.ores[ore.type()].get() || ore.pos().method_10262(playerPos) > rSq) {
               continue;
            }

            double bx = (double)ore.pos().method_10263() - cameraPos.field_1352;
            double by = (double)ore.pos().method_10264() - cameraPos.field_1351;
            double bz = (double)ore.pos().method_10260() - cameraPos.field_1350;
            matrices.method_22903();
            matrices.method_22904(bx, by, bz);
            RenderUtils.drawBox(matrices, immediate, box, COLORS[ore.type()], a, seeThrough);
            matrices.method_22909();
         }

         immediate.method_22993();
      }
   }

   private record Ore(class_2338 pos, int type) {
   }
}
