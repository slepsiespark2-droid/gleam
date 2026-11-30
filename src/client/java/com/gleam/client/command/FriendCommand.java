package com.gleam.client.command;

import com.gleam.client.friend.FriendManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.class_2561;
import net.minecraft.class_7157;

/** /friend add <name> | remove <name> | list */
@Environment(EnvType.CLIENT)
public class FriendCommand {
   public static void register() {
      ClientCommandRegistrationCallback.EVENT.register(FriendCommand::registerCommands);
   }

   private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, class_7157 ctx) {
      dispatcher.register(ClientCommandManager.literal("friend")
         .then(ClientCommandManager.literal("add").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes((c) -> {
            String name = StringArgumentType.getString(c, "name");
            boolean added = FriendManager.getInstance().add(name);
            send((FabricClientCommandSource)c.getSource(), added ? "§aAdded §e" + name + "§a." : "§e" + name + "§r is already a friend.");
            return 1;
         })))
         .then(ClientCommandManager.literal("remove").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes((c) -> {
            String name = StringArgumentType.getString(c, "name");
            boolean removed = FriendManager.getInstance().remove(name);
            send((FabricClientCommandSource)c.getSource(), removed ? "§cRemoved §e" + name + "§c." : "§e" + name + "§r is not a friend.");
            return 1;
         })))
         .then(ClientCommandManager.literal("list").executes((c) -> {
            List<String> names = FriendManager.getInstance().list();
            send((FabricClientCommandSource)c.getSource(), names.isEmpty() ? "No friends yet. Use §e/friend add <name>§r." : "Friends (" + names.size() + "): §e" + String.join("§r, §e", names) + "§r");
            return 1;
         })));
   }

   private static void send(FabricClientCommandSource src, String msg) {
      src.sendFeedback(class_2561.method_43470("§6[Gleam]§r " + msg));
   }
}
