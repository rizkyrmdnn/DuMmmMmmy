package net.mehvahdjukaar.dummmmmmy.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class ModMessages {

    public static void init() {
        PayloadTypeRegistry.clientboundPlay().register(ClientBoundDamageNumberMessage.TYPE, ClientBoundDamageNumberMessage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ClientBoundUpdateAnimationMessage.TYPE, ClientBoundUpdateAnimationMessage.STREAM_CODEC);
    }

    public static void initClient() {
        ClientPlayNetworking.registerGlobalReceiver(ClientBoundDamageNumberMessage.TYPE,
                (payload, context) -> payload.handle());
        ClientPlayNetworking.registerGlobalReceiver(ClientBoundUpdateAnimationMessage.TYPE,
                (payload, context) -> payload.handle());
    }

    public static void sendToTracking(Entity entity, CustomPacketPayload payload) {
        for (ServerPlayer player : PlayerLookup.tracking(entity)) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }
}
