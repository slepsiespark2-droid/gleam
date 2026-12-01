package com.gleam.client.friend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(EnvType.CLIENT)
public class FriendManager {
   private static final FriendManager INSTANCE = new FriendManager();
   private final Map<UUID, Friend> friends = new ConcurrentHashMap();
   private final Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
   private final File friendsFile;

   private FriendManager() {
      File gleamDir = new File(FabricLoader.getInstance().getConfigDir().toFile(), "gleam");
      if (!gleamDir.exists()) {
         gleamDir.mkdirs();
      }

      this.friendsFile = new File(gleamDir, "friends.json");
      this.load();
   }

   public static FriendManager getInstance() {
      return INSTANCE;
   }

   public void addFriend(String name, UUID uuid) {
      if (uuid != null && name != null && !name.isEmpty()) {
         Friend friend = new Friend(name, uuid);
         this.friends.put(uuid, friend);
         this.save();
      }
   }

   public void removeFriend(UUID uuid) {
      if (this.friends.remove(uuid) != null) {
         this.save();
      }

   }

   public void removeFriend(String name) {
      Friend toRemove = (Friend)this.friends.values().stream().filter((f) -> f.getName().equalsIgnoreCase(name)).findFirst().orElse((Object)null);
      if (toRemove != null) {
         this.friends.remove(toRemove.getUuid());
         this.save();
      }

   }

   public boolean isFriend(UUID uuid) {
      return this.friends.containsKey(uuid);
   }

   public boolean isFriend(String name) {
      return this.friends.values().stream().anyMatch((f) -> f.getName().equalsIgnoreCase(name));
   }

   public Friend getFriend(UUID uuid) {
      return (Friend)this.friends.get(uuid);
   }

   public Friend getFriend(String name) {
      return (Friend)this.friends.values().stream().filter((f) -> f.getName().equalsIgnoreCase(name)).findFirst().orElse((Object)null);
   }

   public List<Friend> getFriends() {
      return new ArrayList(this.friends.values());
   }

   public void clearFriends() {
      this.friends.clear();
      this.save();
   }

   public void updateFriendNote(UUID uuid, String note) {
      Friend friend = (Friend)this.friends.get(uuid);
      if (friend != null) {
         friend.setNote(note);
         this.save();
      }

   }

   private void save() {
      try {
         FileWriter writer = new FileWriter(this.friendsFile);

         try {
            JsonObject root = new JsonObject();
            JsonArray friendsArray = new JsonArray();

            for(Friend friend : this.friends.values()) {
               JsonObject friendObj = new JsonObject();
               friendObj.addProperty("name", friend.getName());
               friendObj.addProperty("uuid", friend.getUuid().toString());
               friendObj.addProperty("addedTime", friend.getAddedTime());
               friendObj.addProperty("note", friend.getNote());
               friendsArray.add(friendObj);
            }

            root.add("friends", friendsArray);
            this.gson.toJson(root, writer);
         } catch (Throwable var8) {
            try {
               writer.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }

            throw var8;
         }

         writer.close();
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   private void load() {
      if (this.friendsFile.exists()) {
         try {
            FileReader reader = new FileReader(this.friendsFile);

            label53: {
               try {
                  JsonObject root = (JsonObject)this.gson.fromJson(reader, JsonObject.class);
                  if (root != null && root.has("friends")) {
                     JsonArray friendsArray = root.getAsJsonArray("friends");
                     Iterator var4 = friendsArray.iterator();

                     while(true) {
                        if (!var4.hasNext()) {
                           break label53;
                        }

                        JsonElement element = (JsonElement)var4.next();
                        JsonObject friendObj = element.getAsJsonObject();
                        String name = friendObj.get("name").getAsString();
                        UUID uuid = UUID.fromString(friendObj.get("uuid").getAsString());
                        long addedTime = friendObj.has("addedTime") ? friendObj.get("addedTime").getAsLong() : System.currentTimeMillis();
                        String note = friendObj.has("note") ? friendObj.get("note").getAsString() : "";
                        Friend friend = new Friend(name, uuid, addedTime, note);
                        this.friends.put(uuid, friend);
                     }
                  }
               } catch (Throwable var14) {
                  try {
                     reader.close();
                  } catch (Throwable var13) {
                     var14.addSuppressed(var13);
                  }

                  throw var14;
               }

               reader.close();
               return;
            }

            reader.close();
         } catch (Exception e) {
            e.printStackTrace();
         }

      }
   }
}
