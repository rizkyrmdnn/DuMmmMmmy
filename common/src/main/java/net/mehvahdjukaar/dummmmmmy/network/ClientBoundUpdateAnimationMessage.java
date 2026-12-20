package net.mehvahdjukaar.dummmmmmy.network;

import net.mehvahdjukaar.dummmmmmy.Dummmmmmy;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;

public record ClientBoundUpdateAnimationMessage(int entityID, float shake) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ClientBoundUpdateAnimationMessage> TYPE =
            new CustomPacketPayload.Type<>(Dummmmmmy.res("s2c_animation"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientBoundUpdateAnimationMessage> STREAM_CODEC =
            StreamCodec.ofMember(ClientBoundUpdateAnimationMessage::write, ClientBoundUpdateAnimationMessage::new);

    public ClientBoundUpdateAnimationMessage(RegistryFriendlyByteBuf buf) {
        this(buf.readInt(), buf.readFloat());
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeInt(this.entityID);
        buf.writeFloat(this.shake);
    }

    public void handle() {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        Entity entity = level.getEntity(this.entityID);
        if (entity instanceof TargetDummyEntity dummy) {
            dummy.updateAnimation(shake);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
