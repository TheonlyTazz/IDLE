package dev.theonlytazz.idlecinematics.client.diagnostics;

import dev.theonlytazz.idlecinematics.api.CinematicContext;
import dev.theonlytazz.idlecinematics.config.ClientConfig;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

final class CinematicDiagnosticSnapshotTest {
    @Test void rendersLocalDecisionAndBudgetStateWithoutMutation() {
        CinematicDiagnosticSnapshot snapshot = new CinematicDiagnosticSnapshot("active", "idlecinematics:test", "cave",
                "damped", "player", Optional.of("12345678-0000-0000-0000-000000000000"),
                CinematicContext.DimensionKind.OVERWORLD, true, false, CinematicContext.Weather.RAIN,
                CinematicContext.FluidState.DRY, 7, Optional.of("minecraft:trial_spawner"), true, true, 3,
                Map.of("obstruction", 2), ClientConfig.AnalysisQuality.BALANCED, 12, 8, 2, 5,
                true, 60, true, true);
        var lines = snapshot.lines();
        assertTrue(lines.stream().anyMatch(line -> line.contains("fallback yes")));
        assertTrue(lines.stream().anyMatch(line -> line.contains("obstruction=2")));
        assertTrue(lines.stream().anyMatch(line -> line.contains("Dynamic FPS bridged")));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.rejectionCounts().put("collision", 1));
    }
}
