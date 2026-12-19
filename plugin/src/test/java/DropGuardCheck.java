import dev.whiskers.bloodline.manager.DropGuard;
import java.util.UUID;

public class DropGuardCheck {
   static int fails = 0;
   static final long SEC = 1000L, MIN = 60 * SEC, HOUR = 60 * MIN;
   static final DropGuard.Settings DEFAULTS = new DropGuard.Settings(true, true, 60 * MIN, 4, 15, 2, 30 * MIN, 120 * SEC);

   static void check(boolean ok, String what) { System.out.println((ok ? "PASS " : "FAIL ") + what); if (!ok) fails++; }
   static UUID id(int n) { return new UUID(0L, n); }
   static boolean allowed(String reason) { return reason == null; }

   public static void main(String[] args) {
      long t0 = 10 * HOUR;
      UUID a = id(1), b = id(2), c = id(3);

      DropGuard g = new DropGuard();
      check(allowed(g.check(b, a, "1.1.1.1", "2.2.2.2", t0, DEFAULTS)), "a normal kill drops");

      g = new DropGuard();
      g.dropped(b, a, t0);
      check(!allowed(g.check(b, a, "1.1.1.1", "2.2.2.2", t0 + 10 * MIN, DEFAULTS)), "same pair, same direction: blocked inside the cooldown");
      check(!allowed(g.check(a, b, "2.2.2.2", "1.1.1.1", t0 + 10 * MIN, DEFAULTS)), "same pair, other direction (kill trading): blocked inside the cooldown");
      check(allowed(g.check(c, a, "3.3.3.3", "2.2.2.2", t0 + 10 * MIN, DEFAULTS)), "the killer can still get a drop from someone else");
      check(allowed(g.check(b, a, "1.1.1.1", "2.2.2.2", t0 + 61 * MIN, DEFAULTS)), "same pair: allowed again after the cooldown");

      g = new DropGuard();
      for (int i = 0; i < 4; i++) {
         check(allowed(g.check(id(10 + i), a, "x" + i, "k", t0 + i * MIN, DEFAULTS)), "hourly cap: drop " + (i + 1) + " of 4 allowed");
         g.dropped(id(10 + i), a, t0 + i * MIN);
      }
      check(!allowed(g.check(id(20), a, "x20", "k", t0 + 5 * MIN, DEFAULTS)), "hourly cap: the 5th drop in an hour is blocked");
      check(allowed(g.check(id(20), a, "x20", "k", t0 + 65 * MIN, DEFAULTS)), "hourly cap: allowed again an hour later");

      g = new DropGuard();
      for (int i = 0; i < 15; i++) g.dropped(id(100 + i), a, t0 + i * 2 * HOUR / 3);
      check(!allowed(g.check(id(200), a, "x", "k", t0 + 11 * HOUR, DEFAULTS)), "daily cap: blocked after 15 drops in 24h");
      check(allowed(g.check(id(200), a, "x", "k", t0 + 26 * HOUR, DEFAULTS)), "daily cap: allowed once they are older than 24h");

      g = new DropGuard();
      check(allowed(g.check(b, a, "i1", "i2", t0, DEFAULTS)), "spawn trap: first death allowed");
      g.died(b, t0);
      check(allowed(g.check(b, c, "i1", "i3", t0 + 5 * MIN, DEFAULTS)), "spawn trap: second death in the window allowed");
      g.died(b, t0 + 5 * MIN);
      check(!allowed(g.check(b, a, "i1", "i2", t0 + 10 * MIN, DEFAULTS)), "spawn trap: third death inside the window drops nothing");
      check(allowed(g.check(b, a, "i1", "i2", t0 + 40 * MIN, DEFAULTS)), "spawn trap: drops again once the window has passed");

      g = new DropGuard();
      g.joined(b, t0);
      check(!allowed(g.check(b, a, "i1", "i2", t0 + 30 * SEC, DEFAULTS)), "just logged in: no drop");
      check(allowed(g.check(b, a, "i1", "i2", t0 + 3 * MIN, DEFAULTS)), "logged in 3 minutes ago: drop");
      g.died(b, t0 + 10 * MIN);
      check(!allowed(g.check(b, a, "i1", "i2", t0 + 10 * MIN + 20 * SEC, DEFAULTS)), "just respawned: no drop");
      g.left(b);
      check(allowed(new DropGuard().check(b, a, "i1", "i2", t0, DEFAULTS)), "a player the guard never saw join counts as long alive");

      g = new DropGuard();
      check(!allowed(g.check(b, a, "5.5.5.5", "5.5.5.5", t0, DEFAULTS)), "alts: same IP blocked");
      check(allowed(g.check(b, a, "127.0.0.1", "127.0.0.1", t0, DEFAULTS)), "proxy/loopback addresses are never treated as a shared IP");
      check(allowed(g.check(b, a, null, null, t0, DEFAULTS)), "unknown addresses are not blocked");
      check(allowed(g.check(b, a, "5.5.5.5", "6.6.6.6", t0, new DropGuard.Settings(true, false, 60 * MIN, 4, 15, 2, 30 * MIN, 120 * SEC)) ) , "same-IP rule can be switched off");

      g = new DropGuard();
      g.died(b, t0); g.died(b, t0 + MIN);
      check(!allowed(g.check(b, null, null, null, t0 + 2 * MIN, DEFAULTS)), "no killer: the victim rules still apply (suicide farms)");
      check(allowed(g.check(c, null, null, null, t0, DEFAULTS)), "no killer: a fresh victim is fine");

      DropGuard.Settings off = new DropGuard.Settings(false, true, 60 * MIN, 1, 1, 1, 30 * MIN, 120 * SEC);
      g = new DropGuard();
      g.dropped(b, a, t0); g.died(b, t0);
      check(allowed(g.check(b, a, "z", "z", t0 + SEC, off)), "master switch off: everything allowed");

      DropGuard.Settings zero = new DropGuard.Settings(true, false, 0, 0, 0, 0, 0, 0);
      g = new DropGuard();
      g.dropped(b, a, t0); g.died(b, t0); g.joined(b, t0);
      check(allowed(g.check(b, a, "z", "z", t0 + SEC, zero)), "every limit set to 0: nothing is limited");

      System.out.println(fails == 0 ? "ALL PASSED" : fails + " FAILED");
      if (fails > 0) System.exit(1);
   }
}
