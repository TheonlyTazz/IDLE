package dev.theonlytazz.idlecinematics.client.structure;

import dev.theonlytazz.idlecinematics.api.CinematicStructure;
import dev.theonlytazz.idlecinematics.core.NamespacedId;
import dev.theonlytazz.idlecinematics.network.StructureRequestPayload;
import dev.theonlytazz.idlecinematics.network.StructureSnapshotPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.List;

public final class StructureSyncClient {
    private static List<StructureSnapshotPayload.Entry> structures = List.of();
    private static String dimension = "";
    private static boolean serverSupported;
    private static int refreshTicks;

    private StructureSyncClient() {}

    public static void registerPayloadHandler(RegisterClientPayloadHandlersEvent event) {
        event.register(StructureSnapshotPayload.TYPE, StructureSyncClient::handleSnapshot);
    }

    private static void handleSnapshot(StructureSnapshotPayload payload, IPayloadContext context) {
        dimension = payload.dimension();
        structures = payload.structures();
        serverSupported = true;
    }

    public static void tick(Minecraft minecraft) {
        var connection = minecraft.getConnection();
        if (connection == null || minecraft.level == null || !connection.hasChannel(StructureRequestPayload.TYPE)) {
            clear();
            return;
        }
        serverSupported = true;
        if (refreshTicks-- <= 0) {
            refreshTicks = 100;
            int radius = Math.max(2, Math.min(12, minecraft.options.renderDistance().get()));
            connection.send(new StructureRequestPayload(radius));
        }
    }

    public static List<CinematicStructure> structures(Minecraft minecraft) {
        if (!serverSupported || minecraft.level == null
                || !dimension.equals(minecraft.level.dimension().identifier().toString())) return List.of();
        if (minecraft.player == null) return List.of();
        var playerFocus = minecraft.player.position().add(0.0, minecraft.player.getEyeHeight() * 0.62, 0.0);
        return structures.stream().flatMap(entry -> StructureRegistry.active().detect(
                NamespacedId.parse(entry.structureId()), entry.minX(), entry.minY(), entry.minZ(),
                entry.maxX(), entry.maxY(), entry.maxZ(), playerFocus).stream()).toList();
    }

    public static boolean serverSupported() { return serverSupported; }

    public static void clear() {
        structures = List.of(); dimension = ""; serverSupported = false; refreshTicks = 0;
    }
}
