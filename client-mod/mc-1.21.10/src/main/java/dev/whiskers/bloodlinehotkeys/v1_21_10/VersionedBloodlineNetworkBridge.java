package dev.whiskers.bloodlinehotkeys.v1_21_10;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class VersionedBloodlineNetworkBridge implements BloodlineHotkeysClient.BloodlineNetworkBridge {
   private static final Identifier CHANNEL = Identifier.of("bloodline", "main");
   private final Consumer<String> receiver;

   public VersionedBloodlineNetworkBridge(Consumer<String> receiver) {
      this.receiver = receiver;
   }

   public void register() {
      PayloadTypeRegistry.playC2S().register(BloodlinePayload.ID, BloodlinePayload.CODEC);
      PayloadTypeRegistry.playS2C().register(BloodlinePayload.ID, BloodlinePayload.CODEC);
      ClientPlayNetworking.registerGlobalReceiver(BloodlinePayload.ID, (payload, context) -> this.receiver.accept(payload.payload()));
   }

   public boolean canSend() {
      return ClientPlayNetworking.canSend(BloodlinePayload.ID);
   }

   public void send(String payload) {
      ClientPlayNetworking.send(new BloodlinePayload(payload));
   }

   public record BloodlinePayload(String payload) implements CustomPayload {
      public static final CustomPayload.Id<BloodlinePayload> ID = new CustomPayload.Id<>(CHANNEL);
      public static final PacketCodec<RegistryByteBuf, BloodlinePayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, BloodlinePayload::payload, BloodlinePayload::new);

      @Override
      public CustomPayload.Id<? extends CustomPayload> getId() {
         return ID;
      }
   }
}
