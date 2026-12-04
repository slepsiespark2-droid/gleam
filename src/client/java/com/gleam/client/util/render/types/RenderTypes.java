package com.gleam.client.util.render.types;

import java.util.OptionalDouble;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1921;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_4668;
import net.minecraft.class_1921.class_4688;
import net.minecraft.class_293.class_5596;

@Environment(EnvType.CLIENT)
public class RenderTypes extends class_4668 {
   public static final class_1921 LINES;
   public static final class_1921 TRIANGLES;
   public static final class_1921 QUADS;
   public static final class_1921 ESP_FILL;
   public static final class_1921 LINES_NO_DEPTH;
   public static final class_1921 TRIANGLES_NO_DEPTH;
   public static final class_1921 DEPTH_MASK;
   public static final class_1921 TRIANGLES_ENTITY_DEPTH;

   private RenderTypes() {
      super("dummy", () -> {
      }, () -> {
      });
   }

   public static class_1921 getLinesWithWidth(double width) {
      return class_1921.method_24049("gleam_lines_" + width, class_290.field_1576, class_5596.field_27377, 256, false, true, class_4688.method_23598().method_34578(field_29442).method_23609(new class_4668.class_4677(OptionalDouble.of(width))).method_23607(field_22241).method_23615(field_21370).method_23604(field_21346).method_23603(field_21345).method_23616(field_21349).method_23617(false));
   }

   static {
      LINES = class_1921.method_24049("gleam_lines", class_290.field_1576, class_5596.field_27377, 256, false, true, class_4688.method_23598().method_34578(field_29442).method_23609(new class_4668.class_4677(OptionalDouble.of((double)2.0F))).method_23607(field_22241).method_23615(field_21370).method_23604(field_21346).method_23603(field_21345).method_23616(field_21349).method_23617(false));
      TRIANGLES = class_1921.method_24049("gleam_triangles", class_290.field_1576, class_5596.field_27379, 256, false, true, class_4688.method_23598().method_34578(field_29442).method_23615(field_21370).method_23604(field_21346).method_23603(field_21345).method_23616(new class_4668.class_4686(true, false)).method_23617(false));
      QUADS = class_1921.method_24049("gleam_quads", class_290.field_1576, class_5596.field_27382, 256, false, true, class_4688.method_23598().method_34578(field_29442).method_23615(field_21370).method_23604(field_21346).method_23603(field_21345).method_23616(new class_4668.class_4686(true, false)).method_23617(false));
      ESP_FILL = class_1921.method_24049("gleam_esp_fill", class_290.field_1580, class_5596.field_27382, 256, true, true, class_4688.method_23598().method_34578(field_29407).method_34577(new class_4668.class_4683(class_2960.method_60655("minecraft", "textures/misc/white.png"), false, false)).method_23615(field_21370).method_23604(field_21346).method_23603(field_21345).method_23608(field_21383).method_23611(field_21385).method_23616(new class_4668.class_4686(true, false)).method_23617(true));
      LINES_NO_DEPTH = class_1921.method_24049("gleam_lines_no_depth", class_290.field_1576, class_5596.field_27377, 256, false, true, class_4688.method_23598().method_34578(class_4668.field_29442).method_23609(new class_4668.class_4677(OptionalDouble.of((double)2.0F))).method_23607(field_22241).method_23615(field_21370).method_23604(field_21348).method_23603(field_21345).method_23616(field_21349).method_23617(false));
      TRIANGLES_NO_DEPTH = class_1921.method_24049("gleam_triangles_no_depth", class_290.field_1576, class_5596.field_27379, 256, false, true, class_4688.method_23598().method_34578(class_4668.field_29442).method_23615(field_21370).method_23604(field_21348).method_23603(field_21345).method_23616(field_21349).method_23617(false));
      DEPTH_MASK = class_1921.method_24049("gleam_depth_mask", class_290.field_1580, class_5596.field_27382, 256, true, false, class_4688.method_23598().method_34578(field_29407).method_34577(new class_4668.class_4683(class_2960.method_60655("minecraft", "textures/misc/white.png"), false, false)).method_23615(field_21370).method_23604(field_21346).method_23603(field_21345).method_23608(field_21383).method_23611(field_21385).method_23616(new class_4668.class_4686(false, true)).method_23617(true));
      TRIANGLES_ENTITY_DEPTH = class_1921.method_24049("gleam_triangles_entity_depth", class_290.field_1576, class_5596.field_27379, 256, false, true, class_4688.method_23598().method_34578(field_29442).method_23615(field_21370).method_23604(field_21348).method_23603(field_21345).method_23616(new class_4668.class_4686(true, false)).method_23617(false));
   }
}
