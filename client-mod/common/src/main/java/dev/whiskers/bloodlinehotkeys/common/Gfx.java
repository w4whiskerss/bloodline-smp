package dev.whiskers.bloodlinehotkeys.common;

/** The few drawing operations the HUD needs. Each Minecraft version provides its own implementation. */
public interface Gfx {
   void fill(int x1, int y1, int x2, int y2, int color);

   /** Draws text with a shadow at the given position. Colours may be plain RGB or ARGB. */
   void text(String value, int x, int y, int color);

   int textWidth(String value);

   /**
    * Draws the ability icon if a texture exists for it.
    *
    * @return false if there is no texture for this icon (the caller then draws a text fallback)
    */
   boolean icon(String bloodlineKey, String iconKey, int x, int y, int size);
}
