package dev.theonlytazz.idlecinematics.client.scene;

import dev.theonlytazz.idlecinematics.config.ClientConfig;

/** Bounded work budgets for selection-time scene analysis. Safety categories are never disabled. */
public record SceneAnalysisPolicy(int entityCandidates, int landmarkCandidates, int landmarkResults,
                                  int shotAttempts, int pathSafetySamples) {
    public SceneAnalysisPolicy {
        if (entityCandidates < 1 || landmarkCandidates < 1 || landmarkResults < 1
                || shotAttempts < 1 || pathSafetySamples < 3) {
            throw new IllegalArgumentException("Analysis budgets must remain positive and safety needs at least three samples");
        }
    }

    public static SceneAnalysisPolicy forQuality(ClientConfig.AnalysisQuality quality) {
        return switch (quality) {
            case PERFORMANCE -> new SceneAnalysisPolicy(24, 96, 24, 2, 3);
            case BALANCED -> new SceneAnalysisPolicy(64, 256, 64, 3, 3);
            case QUALITY -> new SceneAnalysisPolicy(96, 384, 96, 5, 7);
        };
    }
}
