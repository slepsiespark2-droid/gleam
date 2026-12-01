package com.gleam.client.friend;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;

/**
 * Ported from Cyemer's FriendHelper: look at a player and press the Friend key to add/remove them.
 * Cyemer reported through its Notifications module; Gleam has none, so this shows an action-bar message instead
 * (PlayerEntity.method_7353 = sendMessage(Text, overlay), name from memory, unverified).
 */
@Environment(EnvType.CLIENT)
public class FriendHelper {
   private static final class_310 mc = class_310.method_1551();

   public static boolean toggleTargetedPlayer() {
      class_1657 targetedPlayer = getTargetedPlayer();
      if (targetedPlayer == null) {
         return false;
      } else {
         String playerName = targetedPlayer.method_7334().getName();
         if (FriendManager.getInstance().isFriend(targetedPlayer.method_5667())) {
            FriendManager.getInstance().removeFriend(targetedPlayer.method_5667());
            mc.field_1724.method_7353(class_2561.method_43470("Friends: removed " + playerName), true);
         } else {
            FriendManager.getInstance().addFriend(playerName, targetedPlayer.method_5667());
            mc.field_1724.method_7353(class_2561.method_43470("Friends: added " + playerName), true);
         }

         return true;
      }
   }

   public static class_1657 getTargetedPlayer() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_239 hitResult = mc.field_1765;
         if (hitResult != null && hitResult.method_17783() == class_240.field_1331) {
            class_3966 entityHit = (class_3966)hitResult;
            class_1297 entity = entityHit.method_17782();
            if (entity instanceof class_1657 && entity != mc.field_1724) {
               return (class_1657)entity;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static boolean isTargetingFriend() {
      class_1657 target = getTargetedPlayer();
      return target != null && FriendManager.getInstance().isFriend(target.method_5667());
   }
}
