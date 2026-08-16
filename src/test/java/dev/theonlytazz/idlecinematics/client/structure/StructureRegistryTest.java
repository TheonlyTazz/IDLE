package dev.theonlytazz.idlecinematics.client.structure;

import dev.theonlytazz.idlecinematics.api.CinematicStructureDefinition;
import dev.theonlytazz.idlecinematics.core.NamespacedId;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class StructureRegistryTest {
    @Test void rejectsDuplicateIdentifiersAndFreezes() {
        StructureRegistry registry = new StructureRegistry();
        registry.register(definition("test:village", "minecraft:village_plains"));
        assertThrows(IllegalArgumentException.class,
                () -> registry.register(definition("test:village", "minecraft:end_city")));
        registry.freeze();
        assertThrows(IllegalStateException.class,
                () -> registry.register(definition("test:end_city", "minecraft:end_city")));
    }

    @Test void matchesExactStructureIdBoundsAndRange() {
        StructureRegistry registry = new StructureRegistry();
        registry.register(CinematicStructureDefinition.builder("test:city").structure("minecraft:end_city")
                .score(2.0).searchRadius(100.0).focusHeight(0.75).tags("swirl").build());
        var found = registry.detect(new NamespacedId("minecraft", "end_city"), 10, 20, 30, 29, 59, 49,
                new Vec3(0, 30, 0), java.util.List.of());
        assertEquals(1, found.size());
        assertEquals(new Vec3(20.0, 50.0, 40.0), found.getFirst().focus());
        assertTrue(found.getFirst().tags().contains("swirl"));
        assertTrue(registry.detect(new NamespacedId("minecraft", "end_city"), 500, 20, 500, 529, 59, 529,
                Vec3.ZERO, java.util.List.of()).isEmpty());
    }

    @Test void rejectsInvalidDefinitions() {
        assertThrows(IllegalArgumentException.class, () -> CinematicStructureDefinition.builder("test:empty").build());
        assertThrows(IllegalArgumentException.class, () -> CinematicStructureDefinition.builder("test:bad")
                .structure("minecraft:end_city").focusHeight(1.1).build());
    }

    private static CinematicStructureDefinition definition(String id, String structure) {
        return CinematicStructureDefinition.builder(id).structure(structure).build();
    }
}
