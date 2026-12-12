package dev.whiskers.bloodlinehotkeys.common;

public final class SlotBounds {
   public final int x;
   public final int y;
   public final int size;

   public SlotBounds(int x, int y, int size) {
      this.x = x;
      this.y = y;
      this.size = size;
   }

   public int x() {
      return this.x;
   }

   public int y() {
      return this.y;
   }

   public int size() {
      return this.size;
   }

   public boolean contains(double mouseX, double mouseY) {
      return mouseX >= (double)this.x && mouseX <= (double)(this.x + this.size) && mouseY >= (double)this.y && mouseY <= (double)(this.y + this.size);
   }

   public boolean containsResizeHandle(double mouseX, double mouseY) {
      int handleSize = Math.max(8, this.size / 4);
      return mouseX >= (double)(this.x + this.size - handleSize) && mouseX <= (double)(this.x + this.size) && mouseY >= (double)(this.y + this.size - handleSize) && mouseY <= (double)(this.y + this.size);
   }
}
