package dev.theonlytazz.idlecinematics.client.structure;

import dev.theonlytazz.idlecinematics.api.CinematicStructure;
import dev.theonlytazz.idlecinematics.api.CinematicStructurePiece;
import dev.theonlytazz.idlecinematics.core.NamespacedId;
import dev.theonlytazz.idlecinematics.network.StructureRequestPayload;
import dev.theonlytazz.idlecinematics.network.StructureSnapshotPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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
                entry.maxX(), entry.maxY(), entry.maxZ(), playerFocus,
                entry.pieces().stream().map(piece -> new CinematicStructurePiece(piece.minX(), piece.minY(), piece.minZ(),
                        piece.maxX(), piece.maxY(), piece.maxZ(), piece.orientation())).toList()).stream()).toList();
    }

    public static CinematicStructure planRoute(Minecraft minecraft, CinematicStructure structure) {
        if (minecraft.level == null || !structure.tags().contains("flythrough")) return structure;
        boolean interiorRoute = structure.tags().contains("interior_route");
        List<Vec3> route = StructurePathPlanner.plan(structure,
                point -> clearPoint(minecraft, point) && (!interiorRoute || hasFloor(minecraft, point)),
                (start, end) -> clearSegment(minecraft, start, end),
                interiorRoute ? StructurePathPlanner.Options.interior() : StructurePathPlanner.Options.standard());
        return structure.withRoute(route);
    }

    public static boolean serverSupported() { return serverSupported; }

    public static void clear() {
        structures = List.of(); dimension = ""; serverSupported = false; refreshTicks = 0;
    }

    private static boolean clearPoint(Minecraft minecraft, Vec3 point) {
        if (minecraft.level == null || !minecraft.level.getChunkSource().hasChunk(
                net.minecraft.util.Mth.floor(point.x) >> 4, net.minecraft.util.Mth.floor(point.z) >> 4)) return false;
        AABB volume = new AABB(point.x - 0.34, point.y - 0.34, point.z - 0.34,
                point.x + 0.34, point.y + 0.34, point.z + 0.34);
        return minecraft.level.noCollision(volume)
                && minecraft.level.getFluidState(net.minecraft.core.BlockPos.containing(point)).isEmpty();
    }

    private static boolean clearSegment(Minecraft minecraft, Vec3 start, Vec3 end) {
        double distance = start.distanceTo(end);
        if (!Double.isFinite(distance) || distance > 64.0) return false;
        int samples = Math.max(1, (int) Math.ceil(distance / 0.4));
        for (int index = 0; index <= samples; index++) {
            if (!clearPoint(minecraft, start.lerp(end, index / (double) samples))) return false;
        }
        return true;
    }

    private static boolean hasFloor(Minecraft minecraft, Vec3 point) {
        if (minecraft.level == null) return false;
        net.minecraft.core.BlockPos floor = net.minecraft.core.BlockPos.containing(point.x, point.y - 1.65, point.z);
        return !minecraft.level.getBlockState(floor).getCollisionShape(minecraft.level, floor).isEmpty();
    }
}
