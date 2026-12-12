package dev.whiskers.bloodlinehotkeys.common;

public final class SlotView {
   public final String name;
   public final String iconKey;
   public final long remaining;
   public final long total;
   public final boolean unlocked;

   public SlotView(String name, String iconKey, long remaining, long total, boolean unlocked) {
      this.name = name;
      this.iconKey = iconKey;
      this.remaining = remaining;
      this.total = total;
      this.unlocked = unlocked;
   }

   public String name() {
      return this.name;
   }

   public String iconKey() {
      return this.iconKey;
   }

   public long remaining() {
      return this.remaining;
   }

   public long total() {
      return this.total;
   }

   public boolean unlocked() {
      return this.unlocked;
   }
}
