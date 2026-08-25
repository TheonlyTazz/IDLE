package dev.theonlytazz.idlecinematics.client.render;

import dev.theonlytazz.idlecinematics.core.ActivityState;

/** Pure policy for temporary render continuity; platform hooks only apply the returned decision. */
public final class CinematicRenderPolicy {
    private static final int MINIMUM_LIMIT = 10;
    private static final int MAXIMUM_LIMIT = 260;

    private CinematicRenderPolicy() {}

    public static Decision evaluate(boolean continuityEnabled, ActivityState.Mode mode, boolean cinematicCapEnabled,
                                    int cinematicCap, int configuredLimit) {
        boolean rendering = mode == ActivityState.Mode.ACTIVE;
        int normalLimit = clamp(configuredLimit);
        int effectiveLimit = cinematicCapEnabled ? clamp(cinematicCap) : normalLimit;
        return new Decision(continuityEnabled && rendering, effectiveLimit);
    }

    private static int clamp(int value) {
        return Math.max(MINIMUM_LIMIT, Math.min(MAXIMUM_LIMIT, value));
    }

    public record Decision(boolean maintainEveryFrame, int effectiveFpsLimit) {}
}
