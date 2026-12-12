package dev.whiskers.bloodlinehotkeys.v1_16_5;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

/** "bloodline:main" channel; payload is a single VarInt-prefixed UTF-8 string (same wire format as newer versions). */
public final class VersionedBloodlineNetworkBridge implements BloodlineHotkeysClient.BloodlineNetworkBridge {
   private static final Identifier CHANNEL = new Identifier("bloodline", "main");
   private final Consumer<String> receiver;

   public VersionedBloodlineNetworkBridge(Consumer<String> receiver) {
      this.receiver = receiver;
   }

   public void register() {
      ClientPlayNetworking.registerGlobalReceiver(CHANNEL, (client, handler, buf, responseSender) -> {
         // read on the network thread, handle on the client thread
         final String payload = buf.readString(32767);
         client.execute(() -> this.receiver.accept(payload));
      });
   }

   public boolean canSend() {
      return ClientPlayNetworking.canSend(CHANNEL);
   }

   public void send(String payload) {
      PacketByteBuf buf = PacketByteBufs.create();
      buf.writeString(payload);
      ClientPlayNetworking.send(CHANNEL, buf);
   }
}
