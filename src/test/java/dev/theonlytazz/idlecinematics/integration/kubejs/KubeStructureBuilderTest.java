package dev.theonlytazz.idlecinematics.integration.kubejs;

import dev.theonlytazz.idlecinematics.api.CinematicPreset;
import dev.theonlytazz.idlecinematics.core.NamespacedId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class KubeStructureBuilderTest {
    @Test void buildsStructureAliasesAndScene() {
        var definition = new KubeStructureBuilder("pack:tower", "example:tower")
                .structure("example:ruined_tower").score(2.5).searchRadius(128).focusHeight(0.7).tag("swirl").build();
        CinematicPreset scene = new KubeStructureSceneBuilder("pack:tower_swirl", "pack:tower", "swirl")
                .weight(1.4).distance(1.2).speed(9.0).elevation(12).duration(9, 14)
                .transition("continue_orbit").fov(60).build();
        assertEquals(new NamespacedId("pack", "tower"), definition.id());
        assertEquals(2, definition.structures().size());
        assertEquals("structure", scene.pool());
        assertEquals(60.0, ((dev.theonlytazz.idlecinematics.client.structure.StructureScenePreset) scene)
                .cinematicFov().orElseThrow());
    }

    @Test void rejectsUnknownStyleAndTransition() {
        assertThrows(IllegalArgumentException.class,
                () -> new KubeStructureSceneBuilder("pack:scene", "pack:tower", "zoom"));
        assertThrows(IllegalArgumentException.class,
                () -> new KubeStructureSceneBuilder("pack:scene", "pack:tower", "orbit").transition("fade"));
    }
}
