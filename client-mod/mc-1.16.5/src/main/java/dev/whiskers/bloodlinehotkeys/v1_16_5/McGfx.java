package dev.whiskers.bloodlinehotkeys.v1_16_5;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.whiskers.bloodlinehotkeys.common.Gfx;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Drawing for Minecraft 1.16.5. */
final class McGfx implements Gfx {
   private static final Map<String, Identifier> ICONS = new HashMap<String, Identifier>();
   private final MatrixStack matrices;
   private final TextRenderer font;

   McGfx(MatrixStack matrices, TextRenderer font) {
      this.matrices = matrices;
      this.font = font;
   }

   public void fill(int x1, int y1, int x2, int y2, int color) {
      DrawableHelper.fill(this.matrices, x1, y1, x2, y2, color);
   }

   public void text(String value, int x, int y, int color) {
      this.font.drawWithShadow(this.matrices, value, (float)x, (float)y, color);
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
         MinecraftClient.getInstance().getTextureManager().bindTexture(texture);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
         DrawableHelper.drawTexture(this.matrices, x, y, 0.0F, 0.0F, size, size, size, size);
         return true;
      }
   }

   private static Identifier findTexture(String bloodline, String iconKey) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (!bloodline.trim().isEmpty()) {
         // class-specific icon first (e.g. raiju_dash.png / hera_dash.png), since several bloodlines share ability names
         Identifier classTexture = new Identifier("bloodline_hotkeys", "textures/abilities/" + bloodline + "_" + iconKey + ".png");
         if (client.getResourceManager().containsResource(classTexture)) {
            return classTexture;
         }
      }

      Identifier hotkeysTexture = new Identifier("bloodline_hotkeys", "textures/abilities/" + iconKey + ".png");
      if (client.getResourceManager().containsResource(hotkeysTexture)) {
         return hotkeysTexture;
      } else {
         Identifier bloodlineTexture = new Identifier("bloodline", "textures/abilities/" + iconKey + ".png");
         return client.getResourceManager().containsResource(bloodlineTexture) ? bloodlineTexture : null;
      }
   }
}
