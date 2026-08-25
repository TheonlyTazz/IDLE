package dev.theonlytazz.idlecinematics.client.scene;

import dev.theonlytazz.idlecinematics.config.ClientConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class SceneAnalysisPolicyTest {
    @Test void profilesIncreaseBoundedWorkWithoutDisablingSafety() {
        SceneAnalysisPolicy performance = SceneAnalysisPolicy.forQuality(ClientConfig.AnalysisQuality.PERFORMANCE);
        SceneAnalysisPolicy balanced = SceneAnalysisPolicy.forQuality(ClientConfig.AnalysisQuality.BALANCED);
        SceneAnalysisPolicy quality = SceneAnalysisPolicy.forQuality(ClientConfig.AnalysisQuality.QUALITY);
        assertTrue(performance.entityCandidates() < balanced.entityCandidates());
        assertTrue(balanced.entityCandidates() < quality.entityCandidates());
        assertTrue(performance.landmarkCandidates() < balanced.landmarkCandidates());
        assertTrue(balanced.landmarkCandidates() < quality.landmarkCandidates());
        assertTrue(performance.shotAttempts() < quality.shotAttempts());
        assertTrue(performance.pathSafetySamples() >= 3);
        assertTrue(quality.pathSafetySamples() < 20);
    }

    @Test void invalidBudgetsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new SceneAnalysisPolicy(0, 1, 1, 1, 3));
        assertThrows(IllegalArgumentException.class, () -> new SceneAnalysisPolicy(1, 1, 1, 1, 2));
    }
}
