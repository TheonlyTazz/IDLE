package dev.theonlytazz.idlecinematics.network;

import dev.theonlytazz.idlecinematics.IdleCinematics;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record StructureRequestPayload(int chunkRadius) implements CustomPacketPayload {
    public static final Type<StructureRequestPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
            IdleCinematics.MOD_ID, "structure_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StructureRequestPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override public StructureRequestPayload decode(RegistryFriendlyByteBuf buffer) {
            return new StructureRequestPayload(buffer.readVarInt());
        }
        @Override public void encode(RegistryFriendlyByteBuf buffer, StructureRequestPayload value) {
            buffer.writeVarInt(value.chunkRadius());
        }
    };

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
