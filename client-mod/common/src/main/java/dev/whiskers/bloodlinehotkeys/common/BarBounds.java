package dev.whiskers.bloodlinehotkeys.common;

public final class BarBounds {
   public final int x;
   public final int y;
   public final int width;

   public BarBounds(int x, int y, int width) {
      this.x = x;
      this.y = y;
      this.width = width;
   }

   public int x() {
      return this.x;
   }

   public int y() {
      return this.y;
   }

   public int width() {
      return this.width;
   }

   public boolean contains(double mouseX, double mouseY) {
      return mouseX >= (double)this.x && mouseX <= (double)(this.x + this.width) && mouseY >= (double)this.y && mouseY <= (double)(this.y + 14);
   }

   public boolean containsResizeHandle(double mouseX, double mouseY) {
      int handleSize = 8;
      return mouseX >= (double)(this.x + this.width - handleSize) && mouseX <= (double)(this.x + this.width) && mouseY >= (double)(this.y + 14 - handleSize) && mouseY <= (double)(this.y + 14);
   }
}
