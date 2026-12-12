package dev.whiskers.bloodlinehotkeys.common;

/** Draws the ability HUD. All the drawing rules live here, so every Minecraft version looks the same. */
public final class HudPainter {
   private final ClientSession session;
   private final HudLayoutConfig layout;
   private final HudGeometry geometry;
   private final KeyLabels keys;

   public HudPainter(ClientSession session, HudLayoutConfig layout, HudGeometry geometry, KeyLabels keys) {
      this.session = session;
      this.layout = layout;
      this.geometry = geometry;
      this.keys = keys;
   }

   /** The text on the status bar, for example "Hera Lv.5". */
   public String title() {
      HudState hud = this.session.hud;
      return hud.omniHeld ? "OmniBlade Override" : hud.bloodlineName + " Lv." + hud.level;
   }

   /** Draws the whole HUD. Does nothing until the server has confirmed the handshake. */
   public void render(Gfx g, int width, int height) {
      if (this.session.hotkeyHandshakeActive) {
         HudState hud = this.session.hud;
         this.layout.migrateLegacy(width, height);
         SlotView[] slots = this.session.visibleSlots();
         int slotCount = slots.length;
         SlotBounds[] bounds = this.geometry.resolveSlotBounds(slotCount, width, height);
         HudBounds hudBounds = HudBounds.from(bounds);
         String title = this.title();
         BarBounds statusBar = this.geometry.resolveStatusBarBounds(hudBounds, width, height, g.textWidth(title) + 12);

         for (int index = 0; index < slotCount; ++index) {
            SlotBounds slotBounds = bounds[index];
            this.drawAbilityBox(g, slotBounds.x(), slotBounds.y(), this.keys.label(index), Integer.toString(index + 1), slots[index], slotBounds.size());
         }

         this.drawStatusBar(g, statusBar, title);
         if (hud.zeroCooldown) {
            g.text("DEBUG: ZERO CD", statusBar.x() + statusBar.width() - 88, statusBar.y() + 2, -2582785);
         }

         if (hud.omniHeld) {
            g.text("I  II  III  IV  V", hudBounds.left() + 8, hudBounds.bottom() + 4, -1914881);
         }

         if (hud.timerRemaining > 0L && hud.timerTotal > 0L) {
            int barX = statusBar.x();
            int barY;
            int labelY;
            if (statusBar.y() >= 22) {
               barY = statusBar.y() - 11;
               labelY = barY - 10;
            } else {
               // not enough room above the status bar (small window): put the timer under the ability row instead
               barY = Math.max(0, Math.min(hudBounds.bottom() + (hud.omniHeld ? 16 : 4), height - 20));
               labelY = barY + 10;
            }

            int barWidth = statusBar.width();
            float progress = Math.max(0.0F, Math.min(1.0F, (float)this.session.remainingNow(hud.timerRemaining) / (float)hud.timerTotal));
            g.fill(barX, barY, barX + barWidth, barY + 8, 1880100880);
            g.fill(barX, barY, barX + Math.max(1, (int)((float)barWidth * progress)), barY + 8, -12934145);
            String timerText = hud.timerLabel + " " + Util.formatMillis(this.session.remainingNow(hud.timerRemaining));
            int timerTextX = Util.clamp(barX + 4, 2, Math.max(2, width - g.textWidth(timerText) - 2));
            g.text(timerText, timerTextX, labelY, -1);
         }

         if (hud.popupUntil > System.currentTimeMillis() && !Util.blank(hud.popupMessage)) {
            int popupWidth = Math.min(Math.max(140, g.textWidth(hud.popupMessage) + 18), Math.max(40, width - 4));
            int popupX = Math.max(2, (width - popupWidth) / 2);
            int popupY = statusBar.y() - 36;
            if (popupY < 2) {
               popupY = Math.max(2, Math.min(hudBounds.bottom() + 24, height - 20));
            }

            g.fill(popupX, popupY, popupX + popupWidth, popupY + 18, -1072689136);
            g.text(hud.popupMessage, popupX + 9, popupY + 5, Util.popupColor(hud.popupColor));
         }
      }
   }

   public void drawAbilityBox(Gfx g, int x, int y, String keyLabel, String slot, SlotView slotView, int size) {
      long remaining = slotView.remaining();
      long total = slotView.total();
      boolean unlocked = slotView.unlocked();
      int color = unlocked ? -1072162792 : -1069543408;
      g.fill(x, y, x + size, y + size, color);
      int border = unlocked ? -9803158 : -5618620;
      g.fill(x, y, x + size, y + 1, border);
      g.fill(x, y + size - 1, x + size, y + size, border);
      g.fill(x, y, x + 1, y + size, border);
      g.fill(x + size - 1, y, x + size, y + size, border);
      g.text(Util.trim(keyLabel, 5), x + 4, y + 4, unlocked ? -1 : -26215);
      g.text(slot, x + size - 8, y + size - 10, unlocked ? -2697514 : -26215);
      int iconSize = Math.max(10, size - 14);
      int iconX = x + (size - iconSize) / 2;
      int iconY = y + (size - iconSize) / 2 + 3;
      this.drawAbilityIcon(g, iconX, iconY, iconSize, slotView.name(), slotView.iconKey(), unlocked);
      this.drawCooldownOverlay(g, x, y, size, remaining, total, unlocked);
   }

   public void drawStatusBar(Gfx g, BarBounds bar, String title) {
      g.fill(bar.x(), bar.y(), bar.x() + bar.width(), bar.y() + 14, -1609560048);
      g.fill(bar.x(), bar.y(), bar.x() + bar.width(), bar.y() + 1, -10855846);
      g.fill(bar.x(), bar.y() + 14 - 1, bar.x() + bar.width(), bar.y() + 14, -10855846);
      g.fill(bar.x(), bar.y(), bar.x() + 1, bar.y() + 14, -10855846);
      g.fill(bar.x() + bar.width() - 1, bar.y(), bar.x() + bar.width(), bar.y() + 14, -10855846);
      g.text(title, bar.x() + 5, bar.y() + 2, this.session.hud.worldDisabled ? 16737894 : 16777215);
   }

   private void drawAbilityIcon(Gfx g, int x, int y, int size, String name, String iconKey, boolean unlocked) {
      boolean drawn = iconKey != null && !Util.blank(iconKey) && g.icon(this.session.hud.bloodlineKey == null ? "" : this.session.hud.bloodlineKey, iconKey, x, y, size);
      if (!drawn) {
         g.fill(x, y, x + size, y + size, unlocked ? 1142956064 : 1715478560);
         String label = Util.trim(name, 2).toUpperCase();
         int labelX = x + Math.max(0, (size - g.textWidth(label)) / 2);
         int labelY = y + Math.max(0, (size - 8) / 2);
         g.text(label, labelX, labelY, unlocked ? -1 : -4473925);
      }
   }

   private void drawCooldownOverlay(Gfx g, int x, int y, int size, long remaining, long total, boolean unlocked) {
      if (!unlocked) {
         g.fill(x + 1, y + 1, x + size - 1, y + size - 1, -1436129690);
      } else if (remaining > 0L && total > 0L) {
         float fraction = Math.max(0.0F, Math.min(1.0F, (float)remaining / (float)total));
         int overlayHeight = Math.max(1, Math.round((float)(size - 2) * fraction));
         g.fill(x + 1, y + size - 1 - overlayHeight, x + size - 1, y + size - 1, -1996488705);
      }
   }
}
