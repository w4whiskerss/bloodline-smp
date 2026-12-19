package dev.whiskers.bloodline.manager;

import dev.whiskers.bloodline.util.ServerCompat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class FxService {
   private static final double RANGE = 48.0;
   private final BloodlineManager manager;
   private final Set<UUID> fxPlayers = ConcurrentHashMap.newKeySet();

   FxService(BloodlineManager manager) {
      this.manager = manager;
   }

   public void setCapability(Player player, boolean enabled) {
      if (enabled) {
         this.fxPlayers.add(player.getUniqueId());
      } else {
         this.fxPlayers.remove(player.getUniqueId());
      }
   }

   public void forget(UUID uuid) {
      this.fxPlayers.remove(uuid);
   }

   public boolean hasFx(Player player) {
      return player != null && this.fxPlayers.contains(player.getUniqueId());
   }

   public void play(String id, Location at, Vector direction, double scale, Runnable vanilla) {
      World world = at == null ? null : at.getWorld();
      List<Player> modViewers = null;
      List<Player> otherViewers = new ArrayList<Player>();
      if (world != null && !this.fxPlayers.isEmpty() && this.manager.fxEnabled()) {
         for (Player viewer : world.getPlayers()) {
            if (viewer.getLocation().distanceSquared(at) <= 2304.0) {
               if (this.fxPlayers.contains(viewer.getUniqueId())) {
                  if (modViewers == null) {
                     modViewers = new ArrayList<Player>();
                  }

                  modViewers.add(viewer);
               } else {
                  otherViewers.add(viewer);
               }
            }
         }
      }

      if (modViewers == null) {
         if (vanilla != null) {
            vanilla.run();
         }
      } else {
         if (id != null) {
            Vector dir = direction == null ? new Vector(0, 0, 0) : direction;
            String payload = this.manager.buildPacket("FX", "id", id, "x", number(at.getX()), "y", number(at.getY()), "z", number(at.getZ()), "dx", number(dir.getX()), "dy", number(dir.getY()), "dz", number(dir.getZ()), "scale", number(scale));

            for (Player viewer : modViewers) {
               this.manager.sendPayload(viewer, payload);
            }
         }

         if (vanilla != null && !otherViewers.isEmpty()) {
            ServerCompat.withAudience(otherViewers, vanilla);
         }
      }
   }

   public void playVanillaOnly(Location at, Runnable vanilla) {
      this.play(null, at, null, 1.0, vanilla);
   }

   private static String number(double value) {
      return String.format(Locale.ROOT, "%.2f", value);
   }
}
