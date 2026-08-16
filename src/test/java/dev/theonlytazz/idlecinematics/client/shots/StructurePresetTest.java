package dev.theonlytazz.idlecinematics.client.shots;

import dev.theonlytazz.idlecinematics.TestContexts;
import dev.theonlytazz.idlecinematics.api.CinematicContext;
import dev.theonlytazz.idlecinematics.api.CinematicStructure;
import dev.theonlytazz.idlecinematics.core.NamespacedId;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class StructurePresetTest {
    @Test void structurePresetFramesServerSuppliedSubject() {
        CinematicContext base = TestContexts.context(false, CinematicContext.DimensionKind.END,
                CinematicContext.DayPhase.DAY, CinematicContext.Weather.CLEAR, true, 16, Optional.empty());
        CinematicStructure structure = new CinematicStructure(new NamespacedId("idlecinematics", "end_city"),
                new NamespacedId("minecraft", "end_city"), 20, 40, 20, 59, 99, 59,
                new Vec3(40, 76, 40), 2.2, Set.of("end", "swirl"), List.of(), List.of());
        CinematicContext context = new CinematicContext(base.player(), base.dimension(), base.dayPhase(), base.enclosed(),
                base.openSky(), base.weather(), base.fluidState(), base.lightLevel(), base.effectiveRenderDistance(),
                base.ceilingClearance(), base.floorDrop(), base.directions(), base.nearbySubjects(), base.selectedSubject(),
                base.terrainTarget(), base.celestialTarget(), List.of(), Optional.empty(), List.of(structure), Optional.of(structure));
        var preset = BuiltInPresets.create().stream().filter(value -> value.id().path().equals("structure_swirl"))
                .findFirst().orElseThrow();
        assertTrue(preset.contextScore(context) > structure.score());
        assertEquals(structure.focus(), preset.selectSubject(context, new java.util.Random(2)).focus());
        var state = preset.createMotion(context, structure.subject(), new java.util.Random(2)).sample(0.5, 3.0);
        assertEquals(structure.focus(), state.focus());
        assertTrue(Double.isFinite(state.resolvePosition(1.0).length()));
    }
}
