package dev.whiskers.bloodlinehotkeys.v26_2;

import dev.whiskers.bloodlinehotkeys.common.Gfx;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Drawing for Minecraft 26.2. */
final class McGfx implements Gfx {
   private static final Map<String, Identifier> ICONS = new HashMap<String, Identifier>();
   private final GuiGraphicsExtractor graphics;
   private final Font font;

   McGfx(GuiGraphicsExtractor graphics, Font font) {
      this.graphics = graphics;
      this.font = font;
   }

   /** Text with an alpha of 0 is drawn invisible, so plain RGB colours get full alpha. */
   static int opaque(int color) {
      return (color & -16777216) == 0 ? color | -16777216 : color;
   }

   public void fill(int x1, int y1, int x2, int y2, int color) {
      this.graphics.fill(x1, y1, x2, y2, color);
   }

   public void text(String value, int x, int y, int color) {
      this.graphics.text(this.font, value, x, y, opaque(color));
   }

   public int textWidth(String value) {
      return this.font.width(value);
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
         this.graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, size, size, size, size);
         return true;
      }
   }

   private static Identifier findTexture(String bloodline, String iconKey) {
      Minecraft client = Minecraft.getInstance();
      if (!bloodline.isBlank()) {
         // class-specific icon first (e.g. raiju_dash.png / hera_dash.png), since several bloodlines share ability names
         Identifier classTexture = Identifier.fromNamespaceAndPath("bloodline_hotkeys", "textures/abilities/" + bloodline + "_" + iconKey + ".png");
         if (client.getResourceManager().getResource(classTexture).isPresent()) {
            return classTexture;
         }
      }

      Identifier hotkeysTexture = Identifier.fromNamespaceAndPath("bloodline_hotkeys", "textures/abilities/" + iconKey + ".png");
      if (client.getResourceManager().getResource(hotkeysTexture).isPresent()) {
         return hotkeysTexture;
      } else {
         Identifier bloodlineTexture = Identifier.fromNamespaceAndPath("bloodline", "textures/abilities/" + iconKey + ".png");
         return client.getResourceManager().getResource(bloodlineTexture).isPresent() ? bloodlineTexture : null;
      }
   }
}
