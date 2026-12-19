package dev.whiskers.bloodlinehotkeys.common;

import java.util.Random;

public final class Fx {
   public final double x;
   public final double y;
   public final double z;
   public final double dx;
   public final double dy;
   public final double dz;
   public final double scale;
   public final Random random;
   private final ParticleSink sink;
   private final float intensity;

   Fx(ParticleSink sink, float intensity, Random random, double x, double y, double z, double dx, double dy, double dz, double scale) {
      this.sink = sink;
      this.intensity = intensity;
      this.random = random;
      this.x = x;
      this.y = y;
      this.z = z;
      double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
      this.dx = length < 1.0E-6 ? 0.0 : dx / length;
      this.dy = length < 1.0E-6 ? 0.0 : dy / length;
      this.dz = length < 1.0E-6 ? 0.0 : dz / length;
      this.scale = Math.max(0.1, Math.min(8.0, scale));
   }

   public int count(int base) {
      return base <= 0 ? 0 : Math.max(1, Math.round((float)base * this.intensity));
   }

   public void spawn(String particle, double px, double py, double pz, double vx, double vy, double vz) {
      this.sink.spawn(particle, px, py, pz, vx, vy, vz);
   }

   public void ring(String particle, double cx, double cy, double cz, double radius, int count, double outward, double up) {
      int n = this.count(count);

      for (int i = 0; i < n; ++i) {
         double angle = Math.PI * 2.0 * (double)i / (double)n;
         double cos = Math.cos(angle);
         double sin = Math.sin(angle);
         this.spawn(particle, cx + cos * radius, cy, cz + sin * radius, cos * outward, up, sin * outward);
      }
   }

   public void burst(String particle, double cx, double cy, double cz, double speed, int count) {
      int n = this.count(count);

      for (int i = 0; i < n; ++i) {
         double vx = this.random.nextGaussian();
         double vy = this.random.nextGaussian();
         double vz = this.random.nextGaussian();
         double length = Math.sqrt(vx * vx + vy * vy + vz * vz);
         if (length < 1.0E-6) {
            length = 1.0;
         }

         this.spawn(particle, cx, cy, cz, vx / length * speed, vy / length * speed, vz / length * speed);
      }
   }

   public void line(String particle, double x1, double y1, double z1, double x2, double y2, double z2, int count, double jitter) {
      int n = this.count(count);

      for (int i = 0; i <= n; ++i) {
         double f = n == 0 ? 0.0 : (double)i / (double)n;
         this.spawn(particle, x1 + (x2 - x1) * f + (this.random.nextDouble() - 0.5) * jitter, y1 + (y2 - y1) * f + (this.random.nextDouble() - 0.5) * jitter, z1 + (z2 - z1) * f + (this.random.nextDouble() - 0.5) * jitter, 0.0, 0.0, 0.0);
      }
   }

   public void bolt(String particle, double x1, double y1, double z1, double x2, double y2, double z2, int segments, double jitter, int perSegment) {
      double px = x1;
      double py = y1;
      double pz = z1;

      for (int i = 1; i <= segments; ++i) {
         double f = (double)i / (double)segments;
         double nx = x1 + (x2 - x1) * f + (i == segments ? 0.0 : (this.random.nextDouble() - 0.5) * jitter);
         double ny = y1 + (y2 - y1) * f;
         double nz = z1 + (z2 - z1) * f + (i == segments ? 0.0 : (this.random.nextDouble() - 0.5) * jitter);
         this.line(particle, px, py, pz, nx, ny, nz, perSegment, 0.0);
         px = nx;
         py = ny;
         pz = nz;
      }
   }

   public void helix(String particle, double cx, double y0, double cz, double y1, double radius, double turns, int count, double phase) {
      int n = this.count(count);

      for (int i = 0; i < n; ++i) {
         double f = n <= 1 ? 0.0 : (double)i / (double)(n - 1);
         double angle = phase + Math.PI * 2.0 * turns * f;
         this.spawn(particle, cx + Math.cos(angle) * radius, y0 + (y1 - y0) * f, cz + Math.sin(angle) * radius, 0.0, 0.0, 0.0);
      }
   }

   public void column(String particle, double cx, double cz, double y0, double y1, double radius, int count, double up) {
      int n = this.count(count);

      for (int i = 0; i < n; ++i) {
         double angle = this.random.nextDouble() * Math.PI * 2.0;
         double r = Math.sqrt(this.random.nextDouble()) * radius;
         this.spawn(particle, cx + Math.cos(angle) * r, y0 + (y1 - y0) * this.random.nextDouble(), cz + Math.sin(angle) * r, 0.0, up, 0.0);
      }
   }

   public void disc(String particle, double cx, double cy, double cz, double radius, int count, double up) {
      this.column(particle, cx, cz, cy, cy, radius, count, up);
   }
}
