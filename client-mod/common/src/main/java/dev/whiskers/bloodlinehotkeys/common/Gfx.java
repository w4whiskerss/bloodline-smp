package dev.whiskers.bloodlinehotkeys.common;

public interface Gfx {
   void fill(int x1, int y1, int x2, int y2, int color);

   void text(String value, int x, int y, int color);

   int textWidth(String value);

   boolean icon(String bloodlineKey, String iconKey, int x, int y, int size);
}
