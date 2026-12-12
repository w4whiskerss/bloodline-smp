package dev.whiskers.bloodlinehotkeys.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Runs the mod's own ability effects. Call {@link #tick()} once per client tick. */
public final class FxEngine implements FxListener {
   /** One effect. Called every tick with the number of ticks since it started; return false when it is finished. */
   public interface Effect {
      boolean tick(Fx fx, int ticks);
   }

   private static final int MAX_ACTIVE = 64;
   private final ParticleSink sink;
   private final ClientSettings settings;
   private final Map<String, Effect> effects = new LinkedHashMap<String, Effect>();
   private final List<Running> running = new ArrayList<Running>();
   private final Random random = new Random();

   private static final class Running {
      final Effect effect;
      final double x;
      final double y;
      final double z;
      final double dx;
      final double dy;
      final double dz;
      final double scale;
      int ticks;

      Running(Effect effect, double x, double y, double z, double dx, double dy, double dz, double scale) {
         this.effect = effect;
         this.x = x;
         this.y = y;
         this.z = z;
         this.dx = dx;
         this.dy = dy;
         this.dz = dz;
         this.scale = scale;
      }
   }

   public FxEngine(ParticleSink sink, ClientSettings settings) {
      this.sink = sink;
      this.settings = settings;
      Effects.registerAll(this);
   }

   public void register(String id, Effect effect) {
      this.effects.put(id, effect);
   }

   /** All effect ids, in a stable order. */
   public Set<String> ids() {
      return this.effects.keySet();
   }

   public boolean has(String id) {
      return this.effects.containsKey(id);
   }

   public int activeCount() {
      return this.running.size();
   }

   public void onFx(String id, double x, double y, double z, double dx, double dy, double dz, double scale) {
      this.play(id, x, y, z, dx, dy, dz, scale);
   }

   /** Starts an effect. @return false if effects are switched off, the id is unknown, or too many effects are running */
   public boolean play(String id, double x, double y, double z, double dx, double dy, double dz, double scale) {
      Effect effect = this.effects.get(id);
      if (this.settings.fxEnabled && effect != null && this.running.size() < MAX_ACTIVE) {
         Running started = new Running(effect, x, y, z, dx, dy, dz, scale);
         this.running.add(started);
         this.step(started);
         return true;
      } else {
         return false;
      }
   }

   /** Advances every running effect by one tick. */
   public void tick() {
      for (int i = this.running.size() - 1; i >= 0; --i) {
         Running current = this.running.get(i);
         ++current.ticks;
         if (!this.settings.fxEnabled || !this.step(current)) {
            this.running.remove(i);
         }
      }
   }

   public void clear() {
      this.running.clear();
   }

   private boolean step(Running current) {
      Fx fx = new Fx(this.sink, this.settings.fxIntensity, this.random, current.x, current.y, current.z, current.dx, current.dy, current.dz, current.scale);
      try {
         return current.effect.tick(fx, current.ticks);
      } catch (RuntimeException exception) {
         return false;
      }
   }
}
