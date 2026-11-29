package com.gleam.client.command;

import com.gleam.client.module.combat.BacktrackModule;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.class_2561;

@Environment(EnvType.CLIENT)
public class BacktrackCommand {
   public static void register() {
      ClientCommandRegistrationCallback.EVENT.register((ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> registerCommands(dispatcher));
   }

   private static void registerCommands(CommandDispatcher<FabricClientCommandSource> d) {
      BacktrackModule bt = BacktrackModule.getInstance();
      d.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("backtrack").then(ClientCommandManager.literal("on").executes((ctx) -> {
         bt.setEnabled(true);
         send((FabricClientCommandSource)ctx.getSource(), "§aEnabled.");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((ctx) -> {
         bt.setEnabled(false);
         send((FabricClientCommandSource)ctx.getSource(), "§cDisabled.");
         return 1;
      }))).then(ClientCommandManager.literal("toggle").executes((ctx) -> {
         bt.setEnabled(!bt.isEnabled());
         send((FabricClientCommandSource)ctx.getSource(), bt.isEnabled() ? "§aEnabled." : "§cDisabled.");
         return 1;
      }))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("mode").then(ClientCommandManager.literal("latency").executes((ctx) -> {
         bt.setMode(BacktrackModule.Mode.LATENCY);
         send((FabricClientCommandSource)ctx.getSource(), "Mode → §elatency§r.");
         return 1;
      }))).then(ClientCommandManager.literal("smart").executes((ctx) -> {
         bt.setMode(BacktrackModule.Mode.SMART);
         send((FabricClientCommandSource)ctx.getSource(), "Mode → §esmart§r.");
         return 1;
      })))).then(ClientCommandManager.literal("latency").then(ClientCommandManager.argument("ms", IntegerArgumentType.integer(0, 500)).executes((ctx) -> {
         bt.setLatencyMs(IntegerArgumentType.getInteger(ctx, "ms"));
         send((FabricClientCommandSource)ctx.getSource(), "Latency delay → §e" + bt.getLatencyMs() + "ms§r.");
         return 1;
      })))).then(ClientCommandManager.literal("smartmin").then(ClientCommandManager.argument("ms", IntegerArgumentType.integer(0, 500)).executes((ctx) -> {
         bt.setSmartMinMs(IntegerArgumentType.getInteger(ctx, "ms"));
         send((FabricClientCommandSource)ctx.getSource(), "Smart min delay → §e" + bt.getSmartMinMs() + "ms§r.");
         return 1;
      })))).then(ClientCommandManager.literal("smartmax").then(ClientCommandManager.argument("ms", IntegerArgumentType.integer(0, 500)).executes((ctx) -> {
         bt.setSmartMaxMs(IntegerArgumentType.getInteger(ctx, "ms"));
         send((FabricClientCommandSource)ctx.getSource(), "Smart max delay → §e" + bt.getSmartMaxMs() + "ms§r.");
         return 1;
      })))).then(ClientCommandManager.literal("range").then(ClientCommandManager.argument("blocks", FloatArgumentType.floatArg(1.0F, 12.0F)).executes((ctx) -> {
         bt.setRange(FloatArgumentType.getFloat(ctx, "blocks"));
         send((FabricClientCommandSource)ctx.getSource(), "Range → §e" + bt.getRange() + "§r.");
         return 1;
      })))).then(ClientCommandManager.literal("fov").then(ClientCommandManager.argument("degrees", FloatArgumentType.floatArg(1.0F, 120.0F)).executes((ctx) -> {
         bt.setSmartFov(FloatArgumentType.getFloat(ctx, "degrees"));
         send((FabricClientCommandSource)ctx.getSource(), "Smart FOV → §e" + bt.getSmartFov() + "§r.");
         return 1;
      })))).then(ClientCommandManager.literal("status").executes((ctx) -> {
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470(bt.statusString()));
         return 1;
      }))).executes((ctx) -> {
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470(bt.statusString()));
         return 1;
      }));
   }

   private static void send(FabricClientCommandSource src, String message) {
      src.sendFeedback(class_2561.method_43470("§6[Backtrack]§r " + message));
   }
}
