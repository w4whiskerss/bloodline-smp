package dev.whiskers.bloodlinehotkeys.common;

public final class HudBounds {
   public final int left;
   public final int top;
   public final int right;
   public final int bottom;

   public HudBounds(int left, int top, int right, int bottom) {
      this.left = left;
      this.top = top;
      this.right = right;
      this.bottom = bottom;
   }

   public int left() {
      return this.left;
   }

   public int top() {
      return this.top;
   }

   public int right() {
      return this.right;
   }

   public int bottom() {
      return this.bottom;
   }

   public static HudBounds from(SlotBounds[] slots) {
      if (slots.length == 0) {
         return new HudBounds(0, 0, 0, 0);
      } else {
         int left = slots[0].x();
         int top = slots[0].y();
         int right = slots[0].x() + slots[0].size();
         int bottom = slots[0].y() + slots[0].size();

         for (SlotBounds slot : slots) {
            left = Math.min(left, slot.x());
            top = Math.min(top, slot.y());
            right = Math.max(right, slot.x() + slot.size());
            bottom = Math.max(bottom, slot.y() + slot.size());
         }

         return new HudBounds(left, top, right, bottom);
      }
   }

   public int width() {
      return Math.max(1, this.right - this.left);
   }
}
