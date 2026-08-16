package dev.theonlytazz.idlecinematics.network;

import dev.theonlytazz.idlecinematics.IdleCinematics;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.List;

public record StructureSnapshotPayload(String dimension, List<Entry> structures) implements CustomPacketPayload {
    private static final int MAX_STRUCTURES = 64;
    public static final Type<StructureSnapshotPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
            IdleCinematics.MOD_ID, "structure_snapshot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StructureSnapshotPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override public StructureSnapshotPayload decode(RegistryFriendlyByteBuf buffer) {
            String dimension = buffer.readUtf(256);
            int count = buffer.readVarInt();
            if (count < 0 || count > MAX_STRUCTURES) throw new IllegalArgumentException("Invalid structure snapshot size: " + count);
            List<Entry> entries = new ArrayList<>(count);
            for (int index = 0; index < count; index++) entries.add(Entry.decode(buffer));
            return new StructureSnapshotPayload(dimension, entries);
        }
        @Override public void encode(RegistryFriendlyByteBuf buffer, StructureSnapshotPayload value) {
            buffer.writeUtf(value.dimension(), 256);
            int count = Math.min(value.structures().size(), MAX_STRUCTURES);
            buffer.writeVarInt(count);
            for (int index = 0; index < count; index++) value.structures().get(index).encode(buffer);
        }
    };

    public StructureSnapshotPayload { structures = List.copyOf(structures); }
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public record Entry(String structureId, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        private static Entry decode(RegistryFriendlyByteBuf buffer) {
            return new Entry(buffer.readUtf(256), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt());
        }
        private void encode(RegistryFriendlyByteBuf buffer) {
            buffer.writeUtf(structureId, 256);
            buffer.writeVarInt(minX); buffer.writeVarInt(minY); buffer.writeVarInt(minZ);
            buffer.writeVarInt(maxX); buffer.writeVarInt(maxY); buffer.writeVarInt(maxZ);
        }
    }
}
