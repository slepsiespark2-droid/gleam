package com.gleam.client.util.render;

import com.gleam.client.util.render.types.RenderTypes;
import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1921;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class RenderUtils {
   public static void drawBox(class_4587 matrices, class_4597 vertexConsumers, class_238 box, Color color, float alpha, boolean seeThrough) {
      class_4588 buffer = vertexConsumers.getBuffer(seeThrough ? RenderTypes.TRIANGLES : RenderTypes.TRIANGLES_NO_DEPTH);
      Matrix4f matrix = matrices.method_23760().method_23761();
      float r = (float)color.getRed() / 255.0F;
      float g = (float)color.getGreen() / 255.0F;
      float b = (float)color.getBlue() / 255.0F;
      float minX = (float)box.field_1323;
      float minY = (float)box.field_1322;
      float minZ = (float)box.field_1321;
      float maxX = (float)box.field_1320;
      float maxY = (float)box.field_1325;
      float maxZ = (float)box.field_1324;
      if (seeThrough) {
         drawQuad(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, minY, maxZ, maxX, minY, maxZ, maxX, minY, minZ, minX, minY, minZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, r, g, b, alpha);
         drawQuad(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, r, g, b, alpha);
         drawQuad(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, minX, maxY, minZ, minX, minY, minZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, maxY, minZ, minX, maxY, maxZ, minX, minY, maxZ, minX, minY, minZ, r, g, b, alpha);
         drawQuad(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, r, g, b, alpha);
         drawQuad(buffer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, maxX, minY, minZ, r, g, b, alpha);
      } else {
         drawQuad(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, alpha);
         drawQuad(buffer, matrix, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, alpha);
         drawQuad(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, r, g, b, alpha);
      }

   }

   public static void drawFilledBox(class_4587 matrices, class_4597 vertexConsumers, class_238 box, Color color, float alpha) {
      class_4588 buffer = vertexConsumers.getBuffer(RenderTypes.QUADS);
      Matrix4f matrix = matrices.method_23760().method_23761();
      float r = (float)color.getRed() / 255.0F;
      float g = (float)color.getGreen() / 255.0F;
      float b = (float)color.getBlue() / 255.0F;
      float minX = (float)box.field_1323;
      float minY = (float)box.field_1322;
      float minZ = (float)box.field_1321;
      float maxX = (float)box.field_1320;
      float maxY = (float)box.field_1325;
      float maxZ = (float)box.field_1324;
      drawQuad(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, alpha);
      drawQuad(buffer, matrix, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, r, g, b, alpha);
      drawQuad(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, r, g, b, alpha);
      drawQuad(buffer, matrix, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, alpha);
      drawQuad(buffer, matrix, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, alpha);
      drawQuad(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, r, g, b, alpha);
   }

   public static void drawSphere(class_4587 matrices, class_4597 vertexConsumers, class_243 center, double radius, Color color, float alpha, int segments, boolean useDepth) {
      class_4588 buffer = vertexConsumers.getBuffer(useDepth ? RenderTypes.TRIANGLES_NO_DEPTH : RenderTypes.TRIANGLES);
      matrices.method_22903();
      matrices.method_22904(center.field_1352, center.field_1351, center.field_1350);
      float r = (float)color.getRed() / 255.0F;
      float g = (float)color.getGreen() / 255.0F;
      float b = (float)color.getBlue() / 255.0F;
      Matrix4f matrix = matrices.method_23760().method_23761();

      for(int i = 0; i < segments; ++i) {
         double lat0 = Math.PI * ((double)-0.5F + (double)i / (double)segments);
         double lat1 = Math.PI * ((double)-0.5F + (double)(i + 1) / (double)segments);
         double y0 = Math.sin(lat0) * radius;
         double y1 = Math.sin(lat1) * radius;
         double r0 = Math.cos(lat0) * radius;
         double r1 = Math.cos(lat1) * radius;

         for(int j = 0; j < segments; ++j) {
            double lng0 = (Math.PI * 2D) * (double)j / (double)segments;
            double lng1 = (Math.PI * 2D) * (double)(j + 1) / (double)segments;
            float x0 = (float)Math.cos(lng0);
            float z0 = (float)Math.sin(lng0);
            float x1 = (float)Math.cos(lng1);
            float z1 = (float)Math.sin(lng1);
            buffer.method_22918(matrix, (float)((double)x0 * r0), (float)y0, (float)((double)z0 * r0)).method_22915(r, g, b, alpha);
            buffer.method_22918(matrix, (float)((double)x1 * r0), (float)y0, (float)((double)z1 * r0)).method_22915(r, g, b, alpha);
            buffer.method_22918(matrix, (float)((double)x0 * r1), (float)y1, (float)((double)z0 * r1)).method_22915(r, g, b, alpha);
            buffer.method_22918(matrix, (float)((double)x1 * r0), (float)y0, (float)((double)z1 * r0)).method_22915(r, g, b, alpha);
            buffer.method_22918(matrix, (float)((double)x1 * r1), (float)y1, (float)((double)z1 * r1)).method_22915(r, g, b, alpha);
            buffer.method_22918(matrix, (float)((double)x0 * r1), (float)y1, (float)((double)z0 * r1)).method_22915(r, g, b, alpha);
         }
      }

      matrices.method_22909();
   }

   public static void drawSphere(class_4587 matrices, class_4597 vertexConsumers, class_243 center, double radius, Color color, float alpha, int segments) {
      drawSphere(matrices, vertexConsumers, center, radius, color, alpha, segments, false);
   }

   public static void drawCylinder(class_4587 matrices, class_4597 vertexConsumers, class_243 base, double radius, double height, Color color, float alpha, int segments) {
      class_4588 buffer = vertexConsumers.getBuffer(RenderTypes.TRIANGLES);
      matrices.method_22903();
      matrices.method_22904(base.field_1352, base.field_1351, base.field_1350);
      float r = (float)color.getRed() / 255.0F;
      float g = (float)color.getGreen() / 255.0F;
      float b = (float)color.getBlue() / 255.0F;
      Matrix4f matrix = matrices.method_23760().method_23761();

      for(int i = 0; i < segments; ++i) {
         double angle0 = (Math.PI * 2D) * (double)i / (double)segments;
         double angle1 = (Math.PI * 2D) * (double)(i + 1) / (double)segments;
         float x0 = (float)(Math.cos(angle0) * radius);
         float z0 = (float)(Math.sin(angle0) * radius);
         float x1 = (float)(Math.cos(angle1) * radius);
         float z1 = (float)(Math.sin(angle1) * radius);
         drawQuad(buffer, matrix, x0, 0.0F, z0, x0, (float)height, z0, x1, (float)height, z1, x1, 0.0F, z1, r, g, b, alpha);
      }

      for(int i = 0; i < segments; ++i) {
         double angle0 = (Math.PI * 2D) * (double)i / (double)segments;
         double angle1 = (Math.PI * 2D) * (double)(i + 1) / (double)segments;
         float x0 = (float)(Math.cos(angle0) * radius);
         float z0 = (float)(Math.sin(angle0) * radius);
         float x1 = (float)(Math.cos(angle1) * radius);
         float z1 = (float)(Math.sin(angle1) * radius);
         buffer.method_22918(matrix, 0.0F, 0.0F, 0.0F).method_22915(r, g, b, alpha);
         buffer.method_22918(matrix, x0, 0.0F, z0).method_22915(r, g, b, alpha);
         buffer.method_22918(matrix, x1, 0.0F, z1).method_22915(r, g, b, alpha);
         buffer.method_22918(matrix, 0.0F, (float)height, 0.0F).method_22915(r, g, b, alpha);
         buffer.method_22918(matrix, x1, (float)height, z1).method_22915(r, g, b, alpha);
         buffer.method_22918(matrix, x0, (float)height, z0).method_22915(r, g, b, alpha);
      }

      matrices.method_22909();
   }

   public static void drawCone(class_4587 matrices, class_4597 vertexConsumers, class_243 base, double radius, double height, Color color, float alpha, int segments) {
      class_4588 buffer = vertexConsumers.getBuffer(RenderTypes.TRIANGLES);
      matrices.method_22903();
      matrices.method_22904(base.field_1352, base.field_1351, base.field_1350);
      float r = (float)color.getRed() / 255.0F;
      float g = (float)color.getGreen() / 255.0F;
      float b = (float)color.getBlue() / 255.0F;
      Matrix4f matrix = matrices.method_23760().method_23761();

      for(int i = 0; i < segments; ++i) {
         double angle0 = (Math.PI * 2D) * (double)i / (double)segments;
         double angle1 = (Math.PI * 2D) * (double)(i + 1) / (double)segments;
         float x0 = (float)(Math.cos(angle0) * radius);
         float z0 = (float)(Math.sin(angle0) * radius);
         float x1 = (float)(Math.cos(angle1) * radius);
         float z1 = (float)(Math.sin(angle1) * radius);
         buffer.method_22918(matrix, x0, 0.0F, z0).method_22915(r, g, b, alpha);
         buffer.method_22918(matrix, 0.0F, (float)height, 0.0F).method_22915(r, g, b, alpha);
         buffer.method_22918(matrix, x1, 0.0F, z1).method_22915(r, g, b, alpha);
      }

      for(int i = 0; i < segments; ++i) {
         double angle0 = (Math.PI * 2D) * (double)i / (double)segments;
         double angle1 = (Math.PI * 2D) * (double)(i + 1) / (double)segments;
         float x0 = (float)(Math.cos(angle0) * radius);
         float z0 = (float)(Math.sin(angle0) * radius);
         float x1 = (float)(Math.cos(angle1) * radius);
         float z1 = (float)(Math.sin(angle1) * radius);
         buffer.method_22918(matrix, 0.0F, 0.0F, 0.0F).method_22915(r, g, b, alpha);
         buffer.method_22918(matrix, x1, 0.0F, z1).method_22915(r, g, b, alpha);
         buffer.method_22918(matrix, x0, 0.0F, z0).method_22915(r, g, b, alpha);
      }

      matrices.method_22909();
   }

   public static void drawLine(class_4587 matrices, class_4597 vertexConsumers, class_243 start, class_243 end, Color color, float alpha) {
      class_4588 buffer = vertexConsumers.getBuffer(RenderTypes.LINES);
      Matrix4f matrix = matrices.method_23760().method_23761();
      float r = (float)color.getRed() / 255.0F;
      float g = (float)color.getGreen() / 255.0F;
      float b = (float)color.getBlue() / 255.0F;
      buffer.method_22918(matrix, (float)start.field_1352, (float)start.field_1351, (float)start.field_1350).method_22915(r, g, b, alpha);
      buffer.method_22918(matrix, (float)end.field_1352, (float)end.field_1351, (float)end.field_1350).method_22915(r, g, b, alpha);
   }

   public static void drawCircle(class_4587 matrices, class_4597 vertexConsumers, class_243 center, double radius, Color color, float alpha, int segments) {
      class_4588 buffer = vertexConsumers.getBuffer(RenderTypes.LINES);
      matrices.method_22903();
      matrices.method_22904(center.field_1352, center.field_1351, center.field_1350);
      float r = (float)color.getRed() / 255.0F;
      float g = (float)color.getGreen() / 255.0F;
      float b = (float)color.getBlue() / 255.0F;
      Matrix4f matrix = matrices.method_23760().method_23761();

      for(int i = 0; i < segments; ++i) {
         double angle0 = (Math.PI * 2D) * (double)i / (double)segments;
         double angle1 = (Math.PI * 2D) * (double)(i + 1) / (double)segments;
         float x0 = (float)(Math.cos(angle0) * radius);
         float z0 = (float)(Math.sin(angle0) * radius);
         float x1 = (float)(Math.cos(angle1) * radius);
         float z1 = (float)(Math.sin(angle1) * radius);
         buffer.method_22918(matrix, x0, 0.0F, z0).method_22915(r, g, b, alpha);
         buffer.method_22918(matrix, x1, 0.0F, z1).method_22915(r, g, b, alpha);
      }

      matrices.method_22909();
   }

   public static void drawSpinningSpheres(class_4587 matrices, class_4597 vertexConsumers, double torsoHeight, double entityWidth, Color color, float alpha, long time, double speed, int segments, boolean useDepth) {
      class_4588 buffer = vertexConsumers.getBuffer(useDepth ? RenderTypes.TRIANGLES_ENTITY_DEPTH : RenderTypes.TRIANGLES);
      matrices.method_22903();
      double torsoCenter = torsoHeight / (double)2.0F;
      double orbitRadius = entityWidth * 0.6;
      double sphereRadius = entityWidth * 0.15;
      double baseRotation = (double)time * speed / (double)1000.0F;

      for(int i = 0; i < 3; ++i) {
         matrices.method_22903();
         double angleOffset = (Math.PI * 2D) * (double)i / (double)3.0F;
         double angle = baseRotation + angleOffset;
         double x = Math.cos(angle) * orbitRadius;
         double z = Math.sin(angle) * orbitRadius;
         class_243 spherePos = new class_243(x, torsoCenter, z);
         matrices.method_22903();
         matrices.method_22904(spherePos.field_1352, spherePos.field_1351, spherePos.field_1350);
         float r = (float)color.getRed() / 255.0F;
         float g = (float)color.getGreen() / 255.0F;
         float b = (float)color.getBlue() / 255.0F;
         Matrix4f matrix = matrices.method_23760().method_23761();

         for(int j = 0; j < segments; ++j) {
            double lat0 = Math.PI * ((double)-0.5F + (double)j / (double)segments);
            double lat1 = Math.PI * ((double)-0.5F + (double)(j + 1) / (double)segments);
            double y0 = Math.sin(lat0) * sphereRadius;
            double y1 = Math.sin(lat1) * sphereRadius;
            double r0 = Math.cos(lat0) * sphereRadius;
            double r1 = Math.cos(lat1) * sphereRadius;

            for(int k = 0; k < segments; ++k) {
               double lng0 = (Math.PI * 2D) * (double)k / (double)segments;
               double lng1 = (Math.PI * 2D) * (double)(k + 1) / (double)segments;
               float x0 = (float)Math.cos(lng0);
               float z0 = (float)Math.sin(lng0);
               float x1 = (float)Math.cos(lng1);
               float z1 = (float)Math.sin(lng1);
               buffer.method_22918(matrix, (float)((double)x0 * r0), (float)y0, (float)((double)z0 * r0)).method_22915(r, g, b, alpha);
               buffer.method_22918(matrix, (float)((double)x1 * r0), (float)y0, (float)((double)z1 * r0)).method_22915(r, g, b, alpha);
               buffer.method_22918(matrix, (float)((double)x0 * r1), (float)y1, (float)((double)z0 * r1)).method_22915(r, g, b, alpha);
               buffer.method_22918(matrix, (float)((double)x1 * r0), (float)y0, (float)((double)z1 * r0)).method_22915(r, g, b, alpha);
               buffer.method_22918(matrix, (float)((double)x1 * r1), (float)y1, (float)((double)z1 * r1)).method_22915(r, g, b, alpha);
               buffer.method_22918(matrix, (float)((double)x0 * r1), (float)y1, (float)((double)z0 * r1)).method_22915(r, g, b, alpha);
            }
         }

         matrices.method_22909();
         matrices.method_22909();
      }

      matrices.method_22909();
   }

   public static class_1921 getEspBoxLines() {
      return RenderTypes.LINES;
   }

   public static class_1921 getEspFill() {
      return RenderTypes.ESP_FILL;
   }

   private static void drawQuad(class_4588 buffer, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, float r, float g, float b, float a) {
      buffer.method_22918(matrix, x1, y1, z1).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x2, y2, z2).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x3, y3, z3).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x1, y1, z1).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x3, y3, z3).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x4, y4, z4).method_22915(r, g, b, a);
   }
}
