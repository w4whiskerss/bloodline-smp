package dev.whiskers.bloodlinehotkeys.v26_3;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class VersionedBloodlineNetworkBridge implements BloodlineHotkeysClient.BloodlineNetworkBridge {
   private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("bloodline", "main");
   private final Consumer<String> receiver;

   public VersionedBloodlineNetworkBridge(Consumer<String> receiver) {
      this.receiver = receiver;
   }

   public void register() {
      PayloadTypeRegistry.serverboundPlay().register(BloodlinePayload.TYPE, BloodlinePayload.CODEC);
      PayloadTypeRegistry.clientboundPlay().register(BloodlinePayload.TYPE, BloodlinePayload.CODEC);
      ClientPlayNetworking.registerGlobalReceiver(BloodlinePayload.TYPE, (payload, context) -> this.receiver.accept(payload.payload()));
   }

   public boolean canSend() {
      return ClientPlayNetworking.canSend(BloodlinePayload.TYPE);
   }

   public void send(String payload) {
      ClientPlayNetworking.send(new BloodlinePayload(payload));
   }

   public static record BloodlinePayload(String payload) implements CustomPacketPayload {
      public static final CustomPacketPayload.Type<BloodlinePayload> TYPE = new CustomPacketPayload.Type<>(CHANNEL);
      public static final StreamCodec<RegistryFriendlyByteBuf, BloodlinePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, BloodlinePayload::payload, BloodlinePayload::new);

      @Override
      public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }
}
