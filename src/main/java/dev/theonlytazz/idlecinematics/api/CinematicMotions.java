package dev.theonlytazz.idlecinematics.api;

import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

/** Reusable motion factories for built-in and add-on cinematic presets. */
public final class CinematicMotions {
    private CinematicMotions() {}

    /** Creates a camera rail from positions relative to the subject's focus point. */
    public static CameraMotion splineRail(CinematicSubject subject, List<Vec3> relativeCameraPoints,
                                          OptionalDouble cinematicFov) {
        Objects.requireNonNull(subject, "subject");
        Objects.requireNonNull(cinematicFov, "cinematicFov");
        ConstantSpeedSpline spline = new ConstantSpeedSpline(relativeCameraPoints);
        return (progress, elapsedSeconds) -> {
            Vec3 offset = spline.sample(progress);
            double distance = Math.max(1.0e-6, offset.length());
            double azimuth = Math.toDegrees(Math.atan2(offset.z, offset.x));
            double elevation = Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, offset.y / distance))));
            return new CinematicRigState(subject.focus(), subject.focus(), distance, azimuth, elevation,
                    0.0, 0.0, 0.0, cinematicFov, subject, CinematicRigState.YawMode.SHORTEST_PATH);
        };
    }
}
