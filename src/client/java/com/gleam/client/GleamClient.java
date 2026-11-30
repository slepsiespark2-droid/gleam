package com.gleam.client;

import com.gleam.client.command.FriendCommand;
import com.gleam.client.config.GleamConfig;
import com.gleam.client.friend.FriendManager;
import com.gleam.client.keybind.GleamKeybindManager;
import com.gleam.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class GleamClient implements ClientModInitializer {
   public void onInitializeClient() {
      FriendManager.getInstance().load();
      FriendCommand.register();
      ModuleManager.init();
      GleamConfig.loadDefault();
      GleamKeybindManager.initialize();
      ClientTickEvents.END_CLIENT_TICK.register(GleamClient::onEndTick);
   }

   private static void onEndTick(class_310 mc) {
      GleamKeybindManager.onEndTick(mc);
      ModuleManager.tick(mc);
   }
}
