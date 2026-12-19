package dev.whiskers.bloodline.manager;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class DropGuard {
   private static final long DAY_MS = 86_400_000L;
   private static final long HOUR_MS = 3_600_000L;

   public static final class Settings {
      public final boolean enabled;
      public final boolean blockSameIp;
      public final long pairCooldownMs;
      public final int maxPerHour;
      public final int maxPerDay;
      public final int victimMaxDeaths;
      public final long victimWindowMs;
      public final long victimMinAliveMs;

      public Settings(boolean enabled, boolean blockSameIp, long pairCooldownMs, int maxPerHour, int maxPerDay, int victimMaxDeaths, long victimWindowMs, long victimMinAliveMs) {
         this.enabled = enabled;
         this.blockSameIp = blockSameIp;
         this.pairCooldownMs = pairCooldownMs;
         this.maxPerHour = maxPerHour;
         this.maxPerDay = maxPerDay;
         this.victimMaxDeaths = victimMaxDeaths;
         this.victimWindowMs = victimWindowMs;
         this.victimMinAliveMs = victimMinAliveMs;
      }
   }

   private final Map<UUID, Long> joinedAt = new HashMap<UUID, Long>();
   private final Map<UUID, Long> lastDeath = new HashMap<UUID, Long>();
   private final Map<UUID, Deque<Long>> deaths = new HashMap<UUID, Deque<Long>>();
   private final Map<String, Long> pairDrops = new HashMap<String, Long>();
   private final Map<UUID, Deque<Long>> killerDrops = new HashMap<UUID, Deque<Long>>();

   public void joined(UUID player, long now) {
      this.joinedAt.put(player, now);
   }

   public void left(UUID player) {
      this.joinedAt.remove(player);
   }

   public void died(UUID victim, long now) {
      this.lastDeath.put(victim, now);
      Deque<Long> list = this.deaths.get(victim);
      if (list == null) {
         list = new ArrayDeque<Long>();
         this.deaths.put(victim, list);
      }

      list.addLast(now);
      prune(list, now - DAY_MS);
   }

   public void dropped(UUID victim, UUID killer, long now) {
      if (killer != null) {
         this.pairDrops.put(pairKey(victim, killer), now);
         Deque<Long> list = this.killerDrops.get(killer);
         if (list == null) {
            list = new ArrayDeque<Long>();
            this.killerDrops.put(killer, list);
         }

         list.addLast(now);
         prune(list, now - DAY_MS);
         if (this.pairDrops.size() > 256) {
            Iterator<Long> it = this.pairDrops.values().iterator();
            while(it.hasNext()) {
               if (now - it.next() > DAY_MS) {
                  it.remove();
               }
            }
         }
      }
   }

   public String check(UUID victim, UUID killer, String victimIp, String killerIp, long now, Settings s) {
      if (!s.enabled) {
         return null;
      }

      Long joined = this.joinedAt.get(victim);
      Long died = this.lastDeath.get(victim);
      long aliveSince = Math.max(joined == null ? 0L : joined, died == null ? 0L : died);
      if (s.victimMinAliveMs > 0L && aliveSince > 0L && now - aliveSince < s.victimMinAliveMs) {
         return "that player had only just respawned or logged in";
      }

      if (s.victimMaxDeaths > 0 && countSince(this.deaths.get(victim), now - s.victimWindowMs) + 1 > s.victimMaxDeaths) {
         return "that player has died too often recently";
      }

      if (killer == null) {
         return null;
      }

      if (s.blockSameIp && victimIp != null && victimIp.equals(killerIp) && !isLocal(victimIp)) {
         return "you share an IP address with that player";
      }

      if (s.pairCooldownMs > 0L) {
         Long last = this.pairDrops.get(pairKey(victim, killer));
         if (last != null && now - last < s.pairCooldownMs) {
            return "you and that player already got a drop from each other recently";
         }
      }

      Deque<Long> mine = this.killerDrops.get(killer);
      if (mine != null) {
         prune(mine, now - DAY_MS);
         if (s.maxPerDay > 0 && mine.size() >= s.maxPerDay) {
            return "you reached the daily limit of kill drops";
         }

         if (s.maxPerHour > 0 && countSince(mine, now - HOUR_MS) >= s.maxPerHour) {
            return "you reached the hourly limit of kill drops";
         }
      }

      return null;
   }

   private static String pairKey(UUID a, UUID b) {
      String x = a.toString();
      String y = b.toString();
      return x.compareTo(y) <= 0 ? x + ":" + y : y + ":" + x;
   }

   private static boolean isLocal(String ip) {
      return ip.startsWith("127.") || ip.equals("::1") || ip.equals("0:0:0:0:0:0:0:1");
   }

   private static int countSince(Deque<Long> times, long cutoff) {
      int count = 0;
      if (times != null) {
         for(Long time : times) {
            if (time > cutoff) {
               ++count;
            }
         }
      }

      return count;
   }

   private static void prune(Deque<Long> times, long cutoff) {
      while(!times.isEmpty() && times.peekFirst() <= cutoff) {
         times.pollFirst();
      }
   }
}
