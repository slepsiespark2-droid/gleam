package com.gleam.client;

import com.gleam.GleamMod;
import com.gleam.client.command.AimAssistCommand;
import com.gleam.client.command.AutoCrystalCommand;
import com.gleam.client.command.BacktrackCommand;
import com.gleam.client.command.ConfigCommand;
import com.gleam.client.command.TriggerBotCommand;
import com.gleam.client.command.VelocityCommand;
import com.gleam.client.config.GleamConfig;
import com.gleam.client.keybind.GleamKeybindManager;
import com.gleam.client.module.combat.AimAssistModule;
import com.gleam.client.module.combat.AutoCrystalModule;
import com.gleam.client.module.combat.BacktrackModule;
import com.gleam.client.module.combat.TriggerBotModule;
import com.gleam.client.module.movement.VelocityModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class GleamClient implements ClientModInitializer {
   public void onInitializeClient() {
      GleamMod.LOGGER.info("[Gleam] Client initializing...");
      AimAssistModule.getInstance();
      TriggerBotModule.getInstance();
      VelocityModule.getInstance();
      AutoCrystalModule.getInstance();
      BacktrackModule.getInstance();
      GleamConfig.loadDefault();
      AimAssistCommand.register();
      TriggerBotCommand.register();
      VelocityCommand.register();
      AutoCrystalCommand.register();
      BacktrackCommand.register();
      ConfigCommand.register();
      GleamKeybindManager.initialize();
      ClientTickEvents.END_CLIENT_TICK.register(GleamClient::onEndTick);
      GleamMod.LOGGER.info("[Gleam] Client ready. Press Right Shift for the ClickGUI.");
   }

   private static void onEndTick(class_310 mc) {
      GleamKeybindManager.onEndTick(mc);
      boolean isAttackHeld = mc.field_1690.field_1886.method_1434();
      AimAssistModule.getInstance().onTick(isAttackHeld);
      TriggerBotModule.getInstance().onTick();
      VelocityModule.getInstance().onTick();
      AutoCrystalModule.getInstance().onTick();
      BacktrackModule.getInstance().onTick();
   }
}
