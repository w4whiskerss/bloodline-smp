package dev.whiskers.bloodlinehotkeys.common;

import java.util.ArrayList;
import java.util.List;

/** The effect options shown in the Mod Menu screen: on/off, intensity and a preview button. */
public final class FxControls {
   public static final float[] INTENSITIES = new float[]{0.5F, 0.75F, 1.0F, 1.5F, 2.0F};
   private final ClientSettings settings;
   private final FxEngine engine;
   private int previewIndex = -1;

   public FxControls(ClientSettings settings, FxEngine engine) {
      this.settings = settings;
      this.engine = engine;
   }

   public String enabledLabel() {
      return "Custom effects: " + (this.settings.fxEnabled ? "ON" : "OFF (vanilla particles)");
   }

   public void toggle() {
      this.settings.fxEnabled = !this.settings.fxEnabled;
      this.settings.save();
   }

   public String intensityLabel() {
      return "Effect intensity: " + Math.round(this.settings.fxIntensity * 100.0F) + "%";
   }

   /** Moves to the next intensity step (50%, 75%, 100%, 150%, 200%, then back to 50%). */
   public void cycleIntensity() {
      int next = 0;

      for (int i = 0; i < INTENSITIES.length; ++i) {
         if (this.settings.fxIntensity >= INTENSITIES[i] - 0.01F) {
            next = (i + 1) % INTENSITIES.length;
         }
      }

      this.settings.fxIntensity = INTENSITIES[next];
      this.settings.save();
   }

   /** The effect that was played by the last press of the preview button, or an empty string before the first press. */
   public String previewId() {
      List<String> ids = new ArrayList<String>(this.engine.ids());
      return ids.isEmpty() || this.previewIndex < 0 ? "" : ids.get(this.previewIndex % ids.size());
   }

   /** The button text: names the effect that just played, so what you see always matches the label. */
   public String previewLabel() {
      String id = this.previewId();
      return id.isEmpty() ? "Preview effects (click to play)" : "Preview: " + id;
   }

   /** Moves to the next effect and plays it at the given place. Plays even if effects are switched off. */
   public boolean preview(double x, double y, double z, double dx, double dy, double dz) {
      List<String> ids = new ArrayList<String>(this.engine.ids());
      if (ids.isEmpty()) {
         return false;
      } else {
         this.previewIndex = (this.previewIndex + 1) % ids.size();
         boolean wasEnabled = this.settings.fxEnabled;
         this.settings.fxEnabled = true;
         boolean played = this.engine.play(ids.get(this.previewIndex), x, y, z, dx, dy, dz, 1.0);
         this.settings.fxEnabled = wasEnabled;
         return played;
      }
   }
}
