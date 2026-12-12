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

/**
 * Ability effects for players who have the client mod. Players whose client says it draws its own effects (FX_CAPS)
 * get a small "play effect X here" message; everyone else keeps getting the normal vanilla particles.
 */
public final class FxService {
   /** Players within this many blocks of an effect receive it. */
   private static final double RANGE = 48.0;
   private final BloodlineManager manager;
   private final Set<UUID> fxPlayers = ConcurrentHashMap.newKeySet();

   FxService(BloodlineManager manager) {
      this.manager = manager;
   }

   /** Called when a client reports whether it draws its own effects. */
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

   /**
    * Plays an effect for everyone nearby.
    *
    * @param id        effect id, for example {@code raiju_dash} (must exist in the client mod)
    * @param at        where it plays
    * @param direction which way it points (dashes, beams); may be null
    * @param scale     size multiplier, 1 = normal
    * @param vanilla   spawns the vanilla particles for this effect. It only reaches players who can't draw the effect
    *                  themselves; it may be null if there is nothing to fall back to.
    */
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
         // nobody nearby has the mod: behave exactly like before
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

   /**
    * For particles that belong to an effect that is already played another way: shows them only to players who
    * can't draw effects themselves.
    */
   public void playVanillaOnly(Location at, Runnable vanilla) {
      this.play(null, at, null, 1.0, vanilla);
   }

   private static String number(double value) {
      return String.format(Locale.ROOT, "%.2f", value);
   }
}
