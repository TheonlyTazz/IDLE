package dev.theonlytazz.idlecinematics.client.structure;

import dev.theonlytazz.idlecinematics.api.CinematicStructure;
import dev.theonlytazz.idlecinematics.api.CinematicStructurePiece;
import dev.theonlytazz.idlecinematics.core.NamespacedId;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class StructurePathPlannerTest {
    @Test void choosesConnectedPieceRouteAndRejectsBlockedEdges() {
        CinematicStructure structure = structure(List.of(
                new CinematicStructurePiece(0, 0, 0, 6, 4, 6, 0),
                new CinematicStructurePiece(7, 0, 0, 13, 4, 6, 0),
                new CinematicStructurePiece(14, 0, 0, 20, 4, 6, 0)));
        List<Vec3> route = StructurePathPlanner.plan(structure, point -> true, (start, end) -> true);
        assertTrue(route.size() >= 2);
        assertTrue(route.getFirst().distanceTo(route.getLast()) >= 14.0);
        assertEquals(List.of(), StructurePathPlanner.plan(structure, point -> true, (start, end) -> false));
    }

    @Test void requiresCameraSizedPointsInAtLeastTwoPieces() {
        CinematicStructure structure = structure(List.of(
                new CinematicStructurePiece(0, 0, 0, 6, 4, 6, 0),
                new CinematicStructurePiece(7, 0, 0, 13, 4, 6, 0)));
        assertTrue(StructurePathPlanner.plan(structure, point -> point.x < 7.0, (start, end) -> true).isEmpty());
    }

    private static CinematicStructure structure(List<CinematicStructurePiece> pieces) {
        return new CinematicStructure(new NamespacedId("test", "fortress"), new NamespacedId("minecraft", "fortress"),
                0, 0, 0, 20, 4, 6, new Vec3(10.5, 2.5, 3.5), 2.0,
                Set.of("flythrough"), pieces, List.of());
    }
}
