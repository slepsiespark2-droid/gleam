package com.gleam.client.module.impl;

import com.gleam.client.friend.FriendManager;
import com.gleam.client.mixin.KeyBindingAccessor;
import com.gleam.client.module.Module;
import com.gleam.client.module.ModuleCategory;
import com.gleam.client.module.setting.BoolSetting;
import com.gleam.client.module.setting.NumberSetting;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1829;
import net.minecraft.class_1835;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_9362;

/**
 * Attacks automatically when your crosshair is on a living entity. Runs every rendered frame.
 * Written for Gleam against the same game calls the cyemer module uses; the crit wait is simplified.
 */
@Environment(EnvType.CLIENT)
public class TriggerBotModule extends Module {
   private final BoolSetting critPrio = add(new BoolSetting("Crit Prio", true));
   private final BoolSetting onlyOnLmb = add(new BoolSetting("Only On LMB", false));
   private final BoolSetting ignoreShields = add(new BoolSetting("Ignore Shields", false));
   private final BoolSetting onlyWeapons = add(new BoolSetting("Only Weapons", false));
   private final BoolSetting slotRestriction = add(new BoolSetting("Slot Restriction", false));
   private final NumberSetting attackSlot = add(new NumberSetting("Attack Slot", 1.0F, 1.0F, 9.0F));
   private final NumberSetting cooldownPercent = add(new NumberSetting("Cooldown %", 100.0F, 0.0F, 100.0F));
   private final BoolSetting randomization = add(new BoolSetting("Randomization", false));
   private final NumberSetting randomDelayMs = add(new NumberSetting("Random Delay (ms)", 4.0F, 0.0F, 100.0F));
   private final BoolSetting ignoreFriends = add(new BoolSetting("Ignore Friends", true));
   private int lastAttackTick = -1;
   private long nextAttackTime = 0L;

   public TriggerBotModule() {
      super("triggerbot", "TriggerBot", "Automatically attacks when looking at an entity", ModuleCategory.COMBAT);
   }

   public void onFrame(class_310 mc) {
      if (mc.field_1755 != null) {
         return;
      }
      class_239 hit = mc.field_1765;
      if (!(hit instanceof class_3966 entityHit)) {
         return;
      }
      class_1297 e = entityHit.method_17782();
      if (!(e instanceof class_1309 target) || !target.method_5805() || target.method_6032() <= 0.0F) {
         return;
      }
      if (this.ignoreFriends.get() && target instanceof class_1657 player && FriendManager.getInstance().isFriend(player.method_7334().getName())) {
         return;
      }
      if (this.ignoreShields.get() && target.method_6039()) {
         return;
      }
      if (this.onlyWeapons.get() && !this.isHoldingWeapon(mc)) {
         return;
      }
      if (this.slotRestriction.get() && (float)(mc.field_1724.method_31548().field_7545 + 1) != this.attackSlot.get()) {
         return;
      }
      if (this.onlyOnLmb.get() && !mc.field_1690.field_1886.method_1434()) {
         return;
      }
      if (mc.field_1724.method_7261(0.5F) < this.cooldownPercent.get() / 100.0F) {
         return;
      }
      if (this.randomization.get() && System.currentTimeMillis() < this.nextAttackTime) {
         return;
      }
      if (this.critPrio.get() && this.shouldWaitForCrit(mc)) {
         return;
      }
      this.attack(mc);
   }

   protected void onDisable(class_310 mc) {
      if (mc.field_1690.field_1886.method_1434()) {
         mc.field_1690.field_1886.method_23481(false);
      }
   }

   private boolean isHoldingWeapon(class_310 mc) {
      class_1799 stack = mc.field_1724.method_6047();
      if (stack.method_7960()) {
         return false;
      }
      class_1792 item = stack.method_7909();
      return item instanceof class_1829 || item instanceof class_1743 || item instanceof class_1835 || item instanceof class_9362;
   }

   /** Airborne: wait until you are falling (a critical hit). Grounded, climbing, swimming or flying: attack right away. */
   private boolean shouldWaitForCrit(class_310 mc) {
      class_1657 p = mc.field_1724;
      if (p.method_24828() || p.method_6101() || p.method_5799() || p.method_31549().field_7479) {
         return false;
      }
      return !(p.method_18798().field_1351 < -0.1);
   }

   private void attack(class_310 mc) {
      int tick = mc.field_1724.field_6012;
      if (tick == this.lastAttackTick) {
         return; // at most one attack per game tick
      }
      this.lastAttackTick = tick;
      KeyBindingAccessor attackKey = (KeyBindingAccessor)mc.field_1690.field_1886;
      attackKey.setTimesPressed(attackKey.getTimesPressed() + 1);
      if (!this.onlyOnLmb.get()) {
         mc.field_1690.field_1886.method_23481(true);
         mc.field_1690.field_1886.method_23481(false);
      }
      if (this.randomization.get()) {
         int max = Math.round(this.randomDelayMs.get());
         this.nextAttackTime = System.currentTimeMillis() + (long)ThreadLocalRandom.current().nextInt(max + 1);
      }
   }
}
