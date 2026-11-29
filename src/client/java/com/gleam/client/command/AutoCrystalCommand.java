package com.gleam.client.command;

import com.gleam.client.module.combat.AutoCrystalModule;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.class_2561;

@Environment(EnvType.CLIENT)
public class AutoCrystalCommand {
   public static void register() {
      ClientCommandRegistrationCallback.EVENT.register((ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> registerCommands(dispatcher));
   }

   private static void registerCommands(CommandDispatcher<FabricClientCommandSource> d) {
      AutoCrystalModule ac = AutoCrystalModule.getInstance();
      d.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("autocrystal").then(ClientCommandManager.literal("on").executes((ctx) -> {
         ac.setEnabled(true);
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[AutoCrystal] §aEnabled."));
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((ctx) -> {
         ac.setEnabled(false);
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[AutoCrystal] §cDisabled."));
         return 1;
      }))).then(ClientCommandManager.literal("toggle").executes((ctx) -> {
         ac.setEnabled(!ac.isEnabled());
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[AutoCrystal] " + (ac.isEnabled() ? "§aEnabled." : "§cDisabled.")));
         return 1;
      }))).then(ClientCommandManager.literal("mincps").then(ClientCommandManager.argument("value", IntegerArgumentType.integer(1, 100)).executes((ctx) -> {
         int v = IntegerArgumentType.getInteger(ctx, "value");
         ac.setMinCps(v);
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[AutoCrystal] §eMinCPS §r→ §e" + ac.getMinCps()));
         return 1;
      })))).then(ClientCommandManager.literal("maxcps").then(ClientCommandManager.argument("value", IntegerArgumentType.integer(1, 100)).executes((ctx) -> {
         int v = IntegerArgumentType.getInteger(ctx, "value");
         ac.setMaxCps(v);
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[AutoCrystal] §eMaxCPS §r→ §e" + ac.getMaxCps()));
         return 1;
      })))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("autoobs").then(ClientCommandManager.literal("on").executes((ctx) -> {
         ac.setAutoObsidian(true);
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[AutoCrystal] §eAutoObsidian §a→ ON"));
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((ctx) -> {
         ac.setAutoObsidian(false);
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[AutoCrystal] §eAutoObsidian §c→ OFF"));
         return 1;
      })))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("autocrystal").then(ClientCommandManager.literal("on").executes((ctx) -> {
         ac.setAutoCrystal(true);
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[AutoCrystal] §eAutoCrystal §a→ ON"));
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((ctx) -> {
         ac.setAutoCrystal(false);
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[AutoCrystal] §eAutoCrystal §c→ OFF"));
         return 1;
      })))).then(ClientCommandManager.literal("status").executes((ctx) -> {
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470(ac.statusString()));
         return 1;
      }))).executes((ctx) -> {
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470(ac.statusString()));
         return 1;
      }));
   }
}
