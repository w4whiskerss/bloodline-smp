package dev.whiskers.bloodlinehotkeys.common;

/** Works out where the ability boxes and the status bar are drawn for a given screen size. */
public final class HudGeometry {
   private final HudLayoutConfig layout;

   public HudGeometry(HudLayoutConfig layout) {
      this.layout = layout;
   }

   public BarBounds resolveStatusBarBounds(HudBounds hudBounds, int width, int height) {
      return this.resolveStatusBarBounds(hudBounds, width, height, 0);
   }

   public BarBounds resolveStatusBarBounds(HudBounds hudBounds, int width, int height, int minTextWidth) {
      StatusBarLayout layout = this.layout.statusBar();
      if (layout.customized) {
         int barWidth = Util.clamp(Math.max(layout.width, minTextWidth), 80, width);
         // positions are stored as a 0..1 fraction of the free space so they follow the window when it is resized
         return new BarBounds(Util.absolutePos(layout.nx, width, barWidth), Util.absolutePos(layout.ny, height, 14), barWidth);
      } else {
         return this.defaultStatusBarBounds(hudBounds, width, height, minTextWidth);
      }
   }

   public BarBounds defaultStatusBarBounds(HudBounds hudBounds, int width, int height, int minTextWidth) {
      int barWidth = Util.clamp(Math.max(hudBounds.width(), minTextWidth), 80, width);
      int barLeft = hudBounds.left() - (barWidth - hudBounds.width()) / 2;
      return new BarBounds(Util.clamp(barLeft, 0, Math.max(0, width - barWidth)), Util.clamp(hudBounds.top() - 14 - 2, 0, Math.max(0, height - 14)), barWidth);
   }

   public SlotBounds[] resolveSlotBounds(int slotCount, int width, int height) {
      SlotBounds[] defaults = this.defaultSlotBounds(slotCount, width, height);
      SlotBounds[] bounds = new SlotBounds[slotCount];

      for(int index = 0; index < slotCount; ++index) {
         SlotLayout layout = this.layout.slot(index);
         if (layout.customized) {
            int size = Math.max(18, Math.min(96, layout.size));
            bounds[index] = new SlotBounds(Util.absolutePos(layout.nx, width, size), Util.absolutePos(layout.ny, height, size), size);
         } else {
            bounds[index] = defaults[index];
         }
      }

      return bounds;
   }

   public SlotBounds[] defaultSlotBounds(int slotCount, int width, int height) {
      int boxSize = Math.max(24, Math.min(38, Math.min(width, height) / 12));
      int gap = Math.max(4, boxSize / 5);
      int totalWidth = boxSize * slotCount + gap * (slotCount - 1);
      int startX = (width - totalWidth) / 2;
      int y = height - Math.max(boxSize + 64, (int)((float)height * 0.22F));
      SlotBounds[] bounds = new SlotBounds[slotCount];

      for(int index = 0; index < slotCount; ++index) {
         bounds[index] = new SlotBounds(startX + index * (boxSize + gap), y, boxSize);
      }

      return bounds;
   }
}
