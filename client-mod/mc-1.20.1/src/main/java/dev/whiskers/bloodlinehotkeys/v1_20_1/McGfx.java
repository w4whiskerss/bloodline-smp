package dev.whiskers.bloodlinehotkeys.v1_20_1;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.whiskers.bloodlinehotkeys.common.Gfx;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

final class McGfx implements Gfx {
   private static final Map<String, Identifier> ICONS = new HashMap<String, Identifier>();
   private final DrawContext context;
   private final TextRenderer font;

   McGfx(DrawContext context, TextRenderer font) {
      this.context = context;
      this.font = font;
   }

   public void fill(int x1, int y1, int x2, int y2, int color) {
      this.context.fill(x1, y1, x2, y2, color);
   }

   public void text(String value, int x, int y, int color) {
      this.context.drawTextWithShadow(this.font, value, x, y, color);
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
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         this.context.drawTexture(texture, x, y, 0.0F, 0.0F, size, size, size, size);
         return true;
      }
   }

   private static Identifier findTexture(String bloodline, String iconKey) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (!bloodline.trim().isEmpty()) {
         Identifier classTexture = new Identifier("bloodline_hotkeys", "textures/abilities/" + bloodline + "_" + iconKey + ".png");
         if (client.getResourceManager().getResource(classTexture).isPresent()) {
            return classTexture;
         }
      }

      Identifier hotkeysTexture = new Identifier("bloodline_hotkeys", "textures/abilities/" + iconKey + ".png");
      if (client.getResourceManager().getResource(hotkeysTexture).isPresent()) {
         return hotkeysTexture;
      } else {
         Identifier bloodlineTexture = new Identifier("bloodline", "textures/abilities/" + iconKey + ".png");
         return client.getResourceManager().getResource(bloodlineTexture).isPresent() ? bloodlineTexture : null;
      }
   }
}
