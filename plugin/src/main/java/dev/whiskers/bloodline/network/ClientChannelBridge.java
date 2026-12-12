package dev.whiskers.bloodline.network;

import dev.whiskers.bloodline.BloodlinePlugin;
import java.nio.charset.StandardCharsets;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;

public final class ClientChannelBridge implements PluginMessageListener {
   public static final String CHANNEL = "bloodline:main";
   private final BloodlinePlugin plugin;

   public ClientChannelBridge(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public void register() {
      this.plugin.getServer().getMessenger().registerIncomingPluginChannel(this.plugin, "bloodline:main", this);
      this.plugin.getServer().getMessenger().registerOutgoingPluginChannel(this.plugin, "bloodline:main");
   }

   public void unregister() {
      this.plugin.getServer().getMessenger().unregisterIncomingPluginChannel(this.plugin, "bloodline:main", this);
      this.plugin.getServer().getMessenger().unregisterOutgoingPluginChannel(this.plugin, "bloodline:main");
   }

   public void onPluginMessageReceived(String channel, Player player, byte[] message) {
      if ("bloodline:main".equals(channel) && player != null) {
         String payload = this.decodeString(message);
         if (payload != null) {
            this.plugin.getBloodlineManager().handleClientPayload(player, payload);
         }

      }
   }

   private String decodeString(byte[] message) {
      if (message != null && message.length != 0) {
         int length = 0;
         int shift = 0;
         int index = 0;

         while(index < message.length) {
            int current = message[index++] & 255;
            length |= (current & 127) << shift;
            if ((current & 128) == 0) {
               break;
            }

            shift += 7;
            if (shift > 28) {
               return null;
            }
         }

         return index + length > message.length ? null : new String(message, index, length, StandardCharsets.UTF_8);
      } else {
         return null;
      }
   }
}
