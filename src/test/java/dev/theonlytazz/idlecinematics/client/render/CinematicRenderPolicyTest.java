package dev.theonlytazz.idlecinematics.client.render;

import dev.theonlytazz.idlecinematics.core.ActivityState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class CinematicRenderPolicyTest {
    @Test void continuityOnlyAppliesToActivelyRenderedCinematics() {
        for (ActivityState.Mode mode : ActivityState.Mode.values()) {
            var decision = CinematicRenderPolicy.evaluate(true, mode, false, 30, 144);
            assertEquals(mode == ActivityState.Mode.ACTIVE, decision.maintainEveryFrame());
        }
        assertFalse(CinematicRenderPolicy.evaluate(false, ActivityState.Mode.ACTIVE, false, 30, 144)
                .maintainEveryFrame());
    }

    @Test void cinematicCapIsAuthoritativeAndLimitsAreSanitized() {
        assertEquals(48, CinematicRenderPolicy.evaluate(true, ActivityState.Mode.ACTIVE, true, 48, 144)
                .effectiveFpsLimit());
        assertEquals(144, CinematicRenderPolicy.evaluate(true, ActivityState.Mode.ACTIVE, false, 48, 144)
                .effectiveFpsLimit());
        assertEquals(10, CinematicRenderPolicy.evaluate(true, ActivityState.Mode.ACTIVE, true, -1, 144)
                .effectiveFpsLimit());
        assertEquals(260, CinematicRenderPolicy.evaluate(true, ActivityState.Mode.ACTIVE, false, 30, 999)
                .effectiveFpsLimit());
    }
}
