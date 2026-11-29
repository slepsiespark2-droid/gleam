package com.gleam.client.command;

import com.gleam.client.module.combat.TriggerBotModule;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.class_2561;
import net.minecraft.class_7157;

@Environment(EnvType.CLIENT)
public class TriggerBotCommand {
   public static void register() {
      ClientCommandRegistrationCallback.EVENT.register(TriggerBotCommand::build);
   }

   private static void build(CommandDispatcher<FabricClientCommandSource> dispatcher, class_7157 ctx) {
      TriggerBotModule tb = TriggerBotModule.getInstance();
      dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("triggerbot").then(ClientCommandManager.literal("on").executes((c) -> {
         tb.setEnabled(true);
         send((FabricClientCommandSource)c.getSource(), "§aTriggerBot enabled.");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         tb.setEnabled(false);
         send((FabricClientCommandSource)c.getSource(), "§cTriggerBot disabled.");
         return 1;
      }))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("target").then(ClientCommandManager.literal("all").executes((c) -> {
         tb.setTargetType(TriggerBotModule.TargetType.ALL);
         send((FabricClientCommandSource)c.getSource(), "§eTarget set to §fall§e entities.");
         return 1;
      }))).then(ClientCommandManager.literal("player").executes((c) -> {
         tb.setTargetType(TriggerBotModule.TargetType.PLAYER);
         send((FabricClientCommandSource)c.getSource(), "§eTarget set to §fplayers§e only.");
         return 1;
      }))).then(ClientCommandManager.literal("mob").executes((c) -> {
         tb.setTargetType(TriggerBotModule.TargetType.MOB);
         send((FabricClientCommandSource)c.getSource(), "§eTarget set to §fhostile mobs§e only.");
         return 1;
      }))).then(ClientCommandManager.literal("animal").executes((c) -> {
         tb.setTargetType(TriggerBotModule.TargetType.ANIMAL);
         send((FabricClientCommandSource)c.getSource(), "§eTarget set to §fpassive animals§e only.");
         return 1;
      })))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("mode").then(ClientCommandManager.literal("normal").executes((c) -> {
         tb.setAttackMode(TriggerBotModule.AttackMode.NORMAL);
         send((FabricClientCommandSource)c.getSource(), "§eAttack mode: §fNormal§e.");
         return 1;
      }))).then(ClientCommandManager.literal("critical").executes((c) -> {
         tb.setAttackMode(TriggerBotModule.AttackMode.CRITICAL);
         send((FabricClientCommandSource)c.getSource(), "§eAttack mode: §fCritical§e — fires only on falling crits.");
         return 1;
      }))).then(ClientCommandManager.literal("sweep").executes((c) -> {
         tb.setAttackMode(TriggerBotModule.AttackMode.SWEEP);
         send((FabricClientCommandSource)c.getSource(), "§eAttack mode: §fSweep§e — fires only while sprinting on ground.");
         return 1;
      })))).then(ClientCommandManager.literal("status").executes((c) -> {
         send((FabricClientCommandSource)c.getSource(), tb.statusString());
         return 1;
      })));
   }

   private static void send(FabricClientCommandSource src, String msg) {
      src.sendFeedback(class_2561.method_43470("§6[Gleam]§r " + msg));
   }
}
