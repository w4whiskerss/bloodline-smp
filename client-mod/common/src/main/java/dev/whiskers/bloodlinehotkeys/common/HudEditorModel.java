package dev.whiskers.bloodlinehotkeys.common;

/**
 * Everything the HUD editor does that doesn't depend on the Minecraft version: which box is selected,
 * dragging and resizing, the X/Y/size fields, and drawing the preview. The screen classes only forward
 * mouse and keyboard events here and place the text fields and buttons.
 */
public final class HudEditorModel {
   /** Where the three text fields and the buttons go (shared so every version lines up the same). */
   public static final int WIDGET_PANEL_X = 16;
   public static final int WIDGET_PANEL_Y = 34;
   private final ClientSession session;
   private final HudLayoutConfig layout;
   private final HudGeometry geometry;
   private final HudPainter painter;
   private final KeyLabels keys;
   private int width;
   private int height;
   private int selectedSlot = -1;
   private boolean dragging;
   private boolean resizing;
   private int dragOffsetX;
   private int dragOffsetY;

   public HudEditorModel(ClientSession session, HudLayoutConfig layout, HudGeometry geometry, HudPainter painter, KeyLabels keys) {
      this.session = session;
      this.layout = layout;
      this.geometry = geometry;
      this.painter = painter;
      this.keys = keys;
   }

   public void setScreenSize(int width, int height) {
      this.width = width;
      this.height = height;
      this.layout.migrateLegacy(width, height);
   }

   public int selectedSlot() {
      return this.selectedSlot;
   }

   public boolean barSelected() {
      return this.selectedSlot < 0;
   }

   public String selectedLabel() {
      return this.selectedSlot < 0 ? "Status Bar" : "Slot " + (this.selectedSlot + 1) + " (" + this.keys.label(this.selectedSlot) + ")";
   }

   public String sizeLabel() {
      return this.selectedSlot < 0 ? "Width" : "Size";
   }

   /** The text for the X, Y and size/width fields for the selected element. */
   public String[] fieldValues() {
      if (this.selectedSlot < 0) {
         BarBounds bounds = this.currentBar();
         return new String[]{Integer.toString(bounds.x()), Integer.toString(bounds.y()), Integer.toString(bounds.width())};
      } else {
         SlotBounds bounds = this.currentSlot(this.selectedSlot);
         return new String[]{Integer.toString(bounds.x()), Integer.toString(bounds.y()), Integer.toString(bounds.size())};
      }
   }

   /** Applies what was typed in the X, Y and size/width fields to the selected element. */
   public void applyFields(String xText, String yText, String sizeText) {
      if (this.selectedSlot < 0) {
         BarBounds current = this.currentBar();
         int barWidth = Util.clamp(Util.parseInt(sizeText, current.width()), 80, this.width);
         int newX = Util.clamp(Util.parseInt(xText, current.x()), 0, Math.max(0, this.width - barWidth));
         int newY = Util.clamp(Util.parseInt(yText, current.y()), 0, Math.max(0, this.height - 14));
         if (newX != current.x() || newY != current.y() || barWidth != current.width()) {
            this.storeBar(newX, newY, barWidth);
         }
      } else {
         SlotBounds current = this.currentSlot(this.selectedSlot);
         int size = Util.clamp(Util.parseInt(sizeText, current.size()), 18, 96);
         int newX = Util.clamp(Util.parseInt(xText, current.x()), 0, Math.max(0, this.width - size));
         int newY = Util.clamp(Util.parseInt(yText, current.y()), 0, Math.max(0, this.height - size));
         if (newX != current.x() || newY != current.y() || size != current.size()) {
            this.storeSlot(this.selectedSlot, newX, newY, size);
         }
      }
   }

   public void resetPick() {
      if (this.selectedSlot < 0) {
         this.layout.resetStatusBar();
      } else {
         this.layout.resetSlot(this.selectedSlot);
      }

      this.layout.save();
   }

   public void resetAll() {
      this.layout.resetAll();
      this.layout.save();
   }

   public void save() {
      this.layout.save();
   }

   /** @return true if the click hit the status bar or an ability box (the fields then need refreshing) */
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button != 0) {
         return false;
      }

      SlotView[] slots = this.session.visibleSlots();
      SlotBounds[] bounds = this.geometry.resolveSlotBounds(slots.length, this.width, this.height);
      BarBounds bar = this.geometry.resolveStatusBarBounds(HudBounds.from(bounds), this.width, this.height);
      if (bar.contains(mouseX, mouseY)) {
         this.selectedSlot = -1;
         this.storeBar(bar.x(), bar.y(), bar.width());
         if (bar.containsResizeHandle(mouseX, mouseY)) {
            this.resizing = true;
         } else {
            this.dragging = true;
            this.dragOffsetX = (int)mouseX - bar.x();
            this.dragOffsetY = (int)mouseY - bar.y();
         }

         return true;
      }

      for (int index = bounds.length - 1; index >= 0; --index) {
         SlotBounds slot = bounds[index];
         if (slot.contains(mouseX, mouseY)) {
            this.selectedSlot = index;
            this.storeSlot(index, slot.x(), slot.y(), slot.size());
            if (slot.containsResizeHandle(mouseX, mouseY)) {
               this.resizing = true;
            } else {
               this.dragging = true;
               this.dragOffsetX = (int)mouseX - slot.x();
               this.dragOffsetY = (int)mouseY - slot.y();
            }

            return true;
         }
      }

      return false;
   }

   /** @return true if an element was being moved or resized (the fields then need refreshing) */
   public boolean mouseDragged(double mouseX, double mouseY, int button) {
      if (button != 0 || !this.dragging && !this.resizing) {
         return false;
      }

      if (this.selectedSlot < 0) {
         BarBounds current = this.currentBar();
         if (this.resizing) {
            int newWidth = Util.clamp((int)mouseX - current.x(), 80, this.width);
            this.storeBar(current.x(), current.y(), newWidth);
         } else {
            int newX = Util.clamp((int)mouseX - this.dragOffsetX, 0, Math.max(0, this.width - current.width()));
            int newY = Util.clamp((int)mouseY - this.dragOffsetY, 0, Math.max(0, this.height - 14));
            this.storeBar(newX, newY, current.width());
         }
      } else {
         SlotBounds current = this.currentSlot(this.selectedSlot);
         if (this.resizing) {
            int newSize = Util.clamp((int)Math.max(mouseX - (double)current.x(), mouseY - (double)current.y()), 18, 96);
            this.storeSlot(this.selectedSlot, current.x(), current.y(), newSize);
         } else {
            int newX = Util.clamp((int)mouseX - this.dragOffsetX, 0, Math.max(0, this.width - current.size()));
            int newY = Util.clamp((int)mouseY - this.dragOffsetY, 0, Math.max(0, this.height - current.size()));
            this.storeSlot(this.selectedSlot, newX, newY, current.size());
         }
      }

      return true;
   }

   /** @return true if a drag or resize just ended (the layout is saved) */
   public boolean mouseReleased(int button) {
      if (button == 0 && (this.dragging || this.resizing)) {
         this.dragging = false;
         this.resizing = false;
         this.layout.save();
         return true;
      } else {
         return false;
      }
   }

   private BarBounds currentBar() {
      SlotBounds[] bounds = this.geometry.resolveSlotBounds(this.session.visibleSlots().length, this.width, this.height);
      return this.geometry.resolveStatusBarBounds(HudBounds.from(bounds), this.width, this.height);
   }

   private SlotBounds currentSlot(int index) {
      int count = Math.max(index + 1, this.session.visibleSlots().length);
      return this.geometry.resolveSlotBounds(count, this.width, this.height)[index];
   }

   /** Saves a pixel position for the current window as a window-size independent fraction. */
   private void storeBar(int x, int y, int barWidth) {
      StatusBarLayout bar = this.layout.statusBar();
      bar.customized = true;
      bar.legacy = false;
      bar.width = barWidth;
      bar.nx = Util.normalizedPos(x, this.width, barWidth);
      bar.ny = Util.normalizedPos(y, this.height, 14);
   }

   private void storeSlot(int index, int x, int y, int size) {
      SlotLayout slot = this.layout.slot(index);
      slot.customized = true;
      slot.legacy = false;
      slot.size = size;
      slot.nx = Util.normalizedPos(x, this.width, size);
      slot.ny = Util.normalizedPos(y, this.height, size);
   }

   /** Draws the preview (status bar and ability boxes with outlines) and the side panel's text. */
   public void render(Gfx g, String title) {
      SlotView[] slots = this.session.visibleSlots();
      SlotBounds[] bounds = this.geometry.resolveSlotBounds(slots.length, this.width, this.height);
      HudBounds hudBounds = HudBounds.from(bounds);
      BarBounds bar = this.geometry.resolveStatusBarBounds(hudBounds, this.width, this.height);
      this.painter.drawStatusBar(g, bar, this.painter.title());
      int barOutline = this.selectedSlot < 0 ? -11930 : -1426063361;
      g.fill(bar.x() - 1, bar.y() - 1, bar.x() + bar.width() + 1, bar.y(), barOutline);
      g.fill(bar.x() - 1, bar.y() + 14, bar.x() + bar.width() + 1, bar.y() + 14 + 1, barOutline);
      g.fill(bar.x() - 1, bar.y() - 1, bar.x(), bar.y() + 14 + 1, barOutline);
      g.fill(bar.x() + bar.width(), bar.y() - 1, bar.x() + bar.width() + 1, bar.y() + 14 + 1, barOutline);
      g.fill(bar.x() + bar.width() - 6, bar.y() + 14 - 6, bar.x() + bar.width(), bar.y() + 14, -11930);

      for (int index = 0; index < slots.length; ++index) {
         SlotBounds slot = bounds[index];
         this.painter.drawAbilityBox(g, slot.x(), slot.y(), this.keys.label(index), Integer.toString(index + 1), slots[index], slot.size());
         int outline = index == this.selectedSlot ? -11930 : -1426063361;
         g.fill(slot.x() - 1, slot.y() - 1, slot.x() + slot.size() + 1, slot.y(), outline);
         g.fill(slot.x() - 1, slot.y() + slot.size(), slot.x() + slot.size() + 1, slot.y() + slot.size() + 1, outline);
         g.fill(slot.x() - 1, slot.y() - 1, slot.x(), slot.y() + slot.size() + 1, outline);
         g.fill(slot.x() + slot.size(), slot.y() - 1, slot.x() + slot.size() + 1, slot.y() + slot.size() + 1, outline);
         g.fill(slot.x() + slot.size() - 6, slot.y() + slot.size() - 6, slot.x() + slot.size(), slot.y() + slot.size(), -11930);
      }

      int panelX = 10;
      int panelY = 12;
      g.fill(panelX, panelY, panelX + 116, panelY + 210, -1072689136);
      g.text(title, panelX + 8, panelY + 8, -1);
      g.text(this.selectedLabel(), panelX + 8, panelY + 24, -11930);
      g.text("X", panelX + 16, panelY + 48, -1);
      g.text("Y", panelX + 16, panelY + 74, -1);
      g.text(this.sizeLabel(), panelX + 10, panelY + 100, -1);
      g.text("Drag boxes/bar.", panelX + 8, panelY + 188, -4342339);
      g.text("Corner resizes.", panelX + 8, panelY + 198, -4342339);
   }
}
