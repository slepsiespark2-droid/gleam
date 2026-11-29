package com.gleam.client.command;

import com.gleam.client.module.combat.AimAssistModule;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.class_2561;
import net.minecraft.class_7157;

@Environment(EnvType.CLIENT)
public class AimAssistCommand {
   public static void register() {
      ClientCommandRegistrationCallback.EVENT.register(AimAssistCommand::registerCommands);
   }

   private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, class_7157 ctx) {
      AimAssistModule aa = AimAssistModule.getInstance();
      dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("aimassist").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setEnabled(true);
         send((FabricClientCommandSource)c.getSource(), "§aAimAssist enabled.");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setEnabled(false);
         send((FabricClientCommandSource)c.getSource(), "§cAimAssist disabled.");
         return 1;
      }))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("smoothaim").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setSmoothAim(true);
         send((FabricClientCommandSource)c.getSource(), "§aSmoothAim enabled.");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setSmoothAim(false);
         send((FabricClientCommandSource)c.getSource(), "§cSmoothAim disabled.");
         return 1;
      })))).then(ClientCommandManager.literal("speedyaw").then(ClientCommandManager.argument("value", FloatArgumentType.floatArg(5.0F, 100.0F)).executes((c) -> {
         float v = FloatArgumentType.getFloat(c, "value");
         aa.setSpeedYaw(v);
         send((FabricClientCommandSource)c.getSource(), "Yaw speed set to §e" + v + "§r.");
         return 1;
      })))).then(ClientCommandManager.literal("complimentyaw").then(ClientCommandManager.argument("value", FloatArgumentType.floatArg(2.0F, 97.0F)).executes((c) -> {
         float v = FloatArgumentType.getFloat(c, "value");
         aa.setComplimentYaw(v);
         send((FabricClientCommandSource)c.getSource(), "Yaw compliment set to §e" + v + "§r.");
         return 1;
      })))).then(ClientCommandManager.literal("speedpitch").then(ClientCommandManager.argument("value", FloatArgumentType.floatArg(5.0F, 100.0F)).executes((c) -> {
         float v = FloatArgumentType.getFloat(c, "value");
         aa.setSpeedPitch(v);
         send((FabricClientCommandSource)c.getSource(), "Pitch speed set to §e" + v + "§r.");
         return 1;
      })))).then(ClientCommandManager.literal("complimentpitch").then(ClientCommandManager.argument("value", FloatArgumentType.floatArg(2.0F, 97.0F)).executes((c) -> {
         float v = FloatArgumentType.getFloat(c, "value");
         aa.setComplimentPitch(v);
         send((FabricClientCommandSource)c.getSource(), "Pitch compliment set to §e" + v + "§r.");
         return 1;
      })))).then(ClientCommandManager.literal("fov").then(ClientCommandManager.argument("degrees", FloatArgumentType.floatArg(1.0F, 360.0F)).executes((c) -> {
         float v = FloatArgumentType.getFloat(c, "degrees");
         aa.setFov(v);
         send((FabricClientCommandSource)c.getSource(), "FOV set to §e" + v + "§r degrees.");
         return 1;
      })))).then(ClientCommandManager.literal("reach").then(ClientCommandManager.argument("blocks", FloatArgumentType.floatArg(1.0F, 100.0F)).executes((c) -> {
         float v = FloatArgumentType.getFloat(c, "blocks");
         aa.setAimReach(v);
         send((FabricClientCommandSource)c.getSource(), "AimReach set to §e" + v + "§r blocks.");
         return 1;
      })))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("vertical").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setAimVertical(true);
         send((FabricClientCommandSource)c.getSource(), "§aVertical aim enabled.");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setAimVertical(false);
         send((FabricClientCommandSource)c.getSource(), "§cVertical aim disabled.");
         return 1;
      })))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("horizontal").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setAimHorizontal(true);
         send((FabricClientCommandSource)c.getSource(), "§aHorizontal aim enabled.");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setAimHorizontal(false);
         send((FabricClientCommandSource)c.getSource(), "§cHorizontal aim disabled.");
         return 1;
      })))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("target").then(((LiteralArgumentBuilder)ClientCommandManager.literal("players").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setTargetPlayers(true);
         send((FabricClientCommandSource)c.getSource(), "§aTarget Players ON.");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setTargetPlayers(false);
         send((FabricClientCommandSource)c.getSource(), "§cTarget Players OFF.");
         return 1;
      })))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("mobs").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setTargetMobs(true);
         send((FabricClientCommandSource)c.getSource(), "§aTarget Mobs ON.");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setTargetMobs(false);
         send((FabricClientCommandSource)c.getSource(), "§cTarget Mobs OFF.");
         return 1;
      })))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("animals").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setTargetAnimals(true);
         send((FabricClientCommandSource)c.getSource(), "§aTarget Animals ON.");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setTargetAnimals(false);
         send((FabricClientCommandSource)c.getSource(), "§cTarget Animals OFF.");
         return 1;
      }))))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("pbot").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setPBot(true);
         send((FabricClientCommandSource)c.getSource(), "§aPBot filter enabled (ignoring bot players).");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setPBot(false);
         send((FabricClientCommandSource)c.getSource(), "§cPBot filter disabled.");
         return 1;
      })))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("onclick").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setOnlyOnClick(true);
         send((FabricClientCommandSource)c.getSource(), "§aOnClick mode enabled (aim only while attacking).");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setOnlyOnClick(false);
         send((FabricClientCommandSource)c.getSource(), "§cOnClick mode disabled (always aiming).");
         return 1;
      })))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("onsword").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setOnlyOnSword(true);
         send((FabricClientCommandSource)c.getSource(), "§aOnSword mode enabled (aim only while holding a sword).");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setOnlyOnSword(false);
         send((FabricClientCommandSource)c.getSource(), "§cOnSword mode disabled (aim regardless of held item).");
         return 1;
      })))).then(((LiteralArgumentBuilder)ClientCommandManager.literal("team").then(ClientCommandManager.literal("on").executes((c) -> {
         aa.setIgnoreTeam(true);
         send((FabricClientCommandSource)c.getSource(), "§aTeam filter enabled (ignoring teammates).");
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((c) -> {
         aa.setIgnoreTeam(false);
         send((FabricClientCommandSource)c.getSource(), "§cTeam filter disabled (teammates are valid targets).");
         return 1;
      })))).then(ClientCommandManager.literal("status").executes((c) -> {
         send((FabricClientCommandSource)c.getSource(), aa.statusString());
         return 1;
      })));
   }

   private static void send(FabricClientCommandSource src, String msg) {
      src.sendFeedback(class_2561.method_43470("§6[Gleam]§r " + msg));
   }
}
