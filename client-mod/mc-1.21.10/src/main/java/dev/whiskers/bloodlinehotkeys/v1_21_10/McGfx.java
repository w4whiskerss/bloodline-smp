package dev.whiskers.bloodlinehotkeys.v1_21_10;

import dev.whiskers.bloodlinehotkeys.common.Gfx;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;

final class McGfx implements Gfx {
   private static final Map<String, Identifier> ICONS = new HashMap<String, Identifier>();
   private final DrawContext context;
   private final TextRenderer font;

   McGfx(DrawContext context, TextRenderer font) {
      this.context = context;
      this.font = font;
   }

   static int opaque(int color) {
      return (color & -16777216) == 0 ? color | -16777216 : color;
   }

   public void fill(int x1, int y1, int x2, int y2, int color) {
      this.context.fill(x1, y1, x2, y2, color);
   }

   public void text(String value, int x, int y, int color) {
      this.context.drawTextWithShadow(this.font, value, x, y, opaque(color));
   }

   public int textWidth(String value) {
      return this.font.getWidth(value);
   }

   public boolean icon(String bloodlineKey, String iconKey, int x, int y, int size) {
      String cacheKey = bloodlineKey + ":" + iconKey;
      if (!ICONS.containsKey(cacheKey)) {
         ICONS.put(cacheKey, findTexture(bloodlineKey, iconKey));
      }

      Identifier texture = ICONS.get(cacheKey);
      if (texture == null) {
         return false;
      } else {
         this.context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, size, size, size, size);
         return true;
      }
   }

   private static Identifier findTexture(String bloodline, String iconKey) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (!bloodline.trim().isEmpty()) {
         Identifier classTexture = Identifier.of("bloodline_hotkeys", "textures/abilities/" + bloodline + "_" + iconKey + ".png");
         if (client.getResourceManager().getResource(classTexture).isPresent()) {
            return classTexture;
         }
      }

      Identifier hotkeysTexture = Identifier.of("bloodline_hotkeys", "textures/abilities/" + iconKey + ".png");
      if (client.getResourceManager().getResource(hotkeysTexture).isPresent()) {
         return hotkeysTexture;
      } else {
         Identifier bloodlineTexture = Identifier.of("bloodline", "textures/abilities/" + iconKey + ".png");
         return client.getResourceManager().getResource(bloodlineTexture).isPresent() ? bloodlineTexture : null;
      }
   }
}
