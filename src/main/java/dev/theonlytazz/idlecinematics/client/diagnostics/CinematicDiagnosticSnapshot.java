package dev.theonlytazz.idlecinematics.client.diagnostics;

import dev.theonlytazz.idlecinematics.api.CinematicContext;
import dev.theonlytazz.idlecinematics.config.ClientConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Immutable, local-only support snapshot assembled from state already computed by the director. */
public record CinematicDiagnosticSnapshot(
        String mode,
        String presetId,
        String pool,
        String transition,
        String subjectType,
        Optional<String> subjectId,
        CinematicContext.DimensionKind dimension,
        boolean enclosed,
        boolean openSky,
        CinematicContext.Weather weather,
        CinematicContext.FluidState fluid,
        int light,
        Optional<String> landmark,
        boolean collided,
        boolean fallbackUsed,
        int attemptedCandidates,
        Map<String, Integer> rejectionCounts,
        ClientConfig.AnalysisQuality quality,
        int entityCandidates,
        int landmarkCandidates,
        int landmarkResults,
        int pathSamples,
        boolean renderContinuity,
        int effectiveFpsLimit,
        boolean dynamicFpsPresent,
        boolean dynamicFpsBridgeActive) {

    public CinematicDiagnosticSnapshot {
        subjectId = subjectId == null ? Optional.empty() : subjectId;
        landmark = landmark == null ? Optional.empty() : landmark;
        rejectionCounts = Map.copyOf(rejectionCounts);
    }

    public List<String> lines() {
        List<String> lines = new ArrayList<>();
        lines.add("IDLE DIAGNOSTICS");
        lines.add("mode " + mode + " | " + presetId + " | " + pool);
        lines.add("shot " + transition + " | subject " + subjectType
                + subjectId.map(value -> " " + value.substring(0, Math.min(8, value.length()))).orElse(""));
        lines.add("scene " + dimension.name().toLowerCase(java.util.Locale.ROOT) + " | "
                + (enclosed ? "enclosed" : openSky ? "open sky" : "sheltered") + " | "
                + weather.name().toLowerCase(java.util.Locale.ROOT) + " | "
                + fluid.name().toLowerCase(java.util.Locale.ROOT) + " | light " + light);
        landmark.ifPresent(value -> lines.add("landmark " + value));
        lines.add("selection attempts " + attemptedCandidates + " | fallback " + (fallbackUsed ? "yes" : "no")
                + " | collision " + (collided ? "yes" : "no"));
        if (!rejectionCounts.isEmpty()) lines.add("rejected " + rejectionCounts);
        lines.add("quality " + quality.name().toLowerCase(java.util.Locale.ROOT) + " | entities " + entityCandidates
                + " | landmarks " + landmarkCandidates + "/" + landmarkResults + " | path samples " + pathSamples);
        String dynamicFps = dynamicFpsBridgeActive ? "bridged" : dynamicFpsPresent ? "present/unbridged" : "absent";
        lines.add("render " + (renderContinuity ? "continuous" : "normal") + " @ " + effectiveFpsLimit
                + " fps | Dynamic FPS " + dynamicFps);
        return List.copyOf(lines);
    }
}
