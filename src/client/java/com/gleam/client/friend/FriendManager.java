package com.gleam.client.friend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

/** Tiny name-based friend list saved to config/gleam/friends.json. Modules can skip friends with isFriend(name). */
@Environment(EnvType.CLIENT)
public class FriendManager {
   private static final FriendManager INSTANCE = new FriendManager();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final Set<String> friends = ConcurrentHashMap.newKeySet();

   public static FriendManager getInstance() {
      return INSTANCE;
   }

   private Path file() {
      return FabricLoader.getInstance().getConfigDir().resolve("gleam").resolve("friends.json");
   }

   public boolean isFriend(String name) {
      return name != null && this.friends.contains(name.toLowerCase(Locale.ROOT));
   }

   public boolean add(String name) {
      boolean added = this.friends.add(name.toLowerCase(Locale.ROOT));
      if (added) {
         this.save();
      }
      return added;
   }

   public boolean remove(String name) {
      boolean removed = this.friends.remove(name.toLowerCase(Locale.ROOT));
      if (removed) {
         this.save();
      }
      return removed;
   }

   public List<String> list() {
      List<String> names = new ArrayList(this.friends);
      names.sort(String::compareTo);
      return names;
   }

   public void load() {
      Path f = this.file();
      if (!Files.exists(f)) {
         return;
      }
      try {
         JsonArray arr = (JsonArray)GSON.fromJson(Files.readString(f), JsonArray.class);
         this.friends.clear();
         if (arr != null) {
            for(JsonElement e : arr) {
               this.friends.add(e.getAsString().toLowerCase(Locale.ROOT));
            }
         }
      } catch (IOException | RuntimeException ex) {
         // Unreadable friends file: start with an empty list.
      }
   }

   private void save() {
      try {
         Path f = this.file();
         Files.createDirectories(f.getParent());
         JsonArray arr = new JsonArray();
         for(String n : this.list()) {
            arr.add(n);
         }
         Files.writeString(f, GSON.toJson(arr));
      } catch (IOException ex) {
         // Best effort.
      }
   }
}
