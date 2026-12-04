package com.gleam.client;

import com.gleam.client.config.GleamConfig;
import com.gleam.client.keybind.GleamKeybindManager;
import com.gleam.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import com.gleam.client.util.RotationManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class GleamClient implements ClientModInitializer {
   public void onInitializeClient() {
      ModuleManager.init();
      GleamConfig.loadDefault();
      GleamKeybindManager.initialize();
      ClientTickEvents.END_CLIENT_TICK.register(GleamClient::onEndTick);
      // Ported from CyemerClient: RotationManager is driven at the end of world rendering, modules get HUD/world render hooks.
      WorldRenderEvents.END.register((WorldRenderEvents.End)(context) -> RotationManager.update(context.tickCounter().method_60637(true)));
      WorldRenderEvents.AFTER_ENTITIES.register((WorldRenderEvents.AfterEntities)(context) -> ModuleManager.onWorldRender(context.matrixStack(), context.tickCounter().method_60637(true)));
      HudRenderCallback.EVENT.register((HudRenderCallback)(drawContext, tickCounter) -> ModuleManager.onRender(drawContext, tickCounter.method_60637(true)));
   }

   private static void onEndTick(class_310 mc) {
      GleamKeybindManager.onEndTick(mc);
      ModuleManager.tick(mc);
   }
}
