package dev.theonlytazz.idlecinematics.network;

import dev.theonlytazz.idlecinematics.IdleCinematics;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Optional server endpoint. It only inspects already-loaded chunks and never locates or generates structures. */
public final class StructureNetwork {
    private static final int MAX_RADIUS = 12;
    private StructureNetwork() {}

    public static void register(IEventBus modBus) { modBus.addListener(StructureNetwork::registerPayloads); }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("structure-v1").optional();
        registrar.playToServer(StructureRequestPayload.TYPE, StructureRequestPayload.STREAM_CODEC,
                StructureNetwork::handleRequest);
        registrar.playToClient(StructureSnapshotPayload.TYPE, StructureSnapshotPayload.STREAM_CODEC,
                StructureSnapshotInbox::accept);
    }

    private static void handleRequest(StructureRequestPayload payload,
                                      net.neoforged.neoforge.network.handling.IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        int radius = Math.max(2, Math.min(MAX_RADIUS, payload.chunkRadius()));
        context.reply(snapshot(player, radius));
    }

    private static StructureSnapshotPayload snapshot(ServerPlayer player, int radius) {
        ServerLevel level = player.serverLevel();
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        List<StructureSnapshotPayload.Entry> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int centerX = player.chunkPosition().x;
        int centerZ = player.chunkPosition().z;
        for (int x = centerX - radius; x <= centerX + radius && result.size() < 64; x++) {
            for (int z = centerZ - radius; z <= centerZ + radius && result.size() < 64; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (var entry : chunk.getAllStarts().entrySet()) {
                    StructureStart start = entry.getValue();
                    if (start == null || !start.isValid()) continue;
                    var id = registry.getKey(entry.getKey());
                    if (id == null) continue;
                    BoundingBox box = start.getBoundingBox();
                    String key = id + ":" + box.minX() + ":" + box.minY() + ":" + box.minZ();
                    if (!seen.add(key)) continue;
                    List<StructureSnapshotPayload.Piece> pieces = start.getPieces().stream()
                            .limit(StructureSnapshotPayload.MAX_PIECES_PER_STRUCTURE).map(piece -> {
                                BoundingBox pieceBox = piece.getBoundingBox();
                                var orientation = piece.getOrientation();
                                return new StructureSnapshotPayload.Piece(pieceBox.minX(), pieceBox.minY(), pieceBox.minZ(),
                                        pieceBox.maxX(), pieceBox.maxY(), pieceBox.maxZ(),
                                        orientation == null ? -1 : orientation.get2DDataValue());
                            }).toList();
                    result.add(new StructureSnapshotPayload.Entry(id.toString(), box.minX(), box.minY(), box.minZ(),
                            box.maxX(), box.maxY(), box.maxZ(), pieces));
                    if (result.size() >= 64) break;
                }
            }
        }
        return new StructureSnapshotPayload(level.dimension().location().toString(), result);
    }
}
