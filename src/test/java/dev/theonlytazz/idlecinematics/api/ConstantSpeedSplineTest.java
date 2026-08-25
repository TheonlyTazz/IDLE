package dev.theonlytazz.idlecinematics.api;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.*;

final class ConstantSpeedSplineTest {
    @Test void preservesEndpointsAndClampsProgress() {
        ConstantSpeedSpline spline = new ConstantSpeedSpline(List.of(Vec3.ZERO, new Vec3(2, 1, 0), new Vec3(5, 0, 2)));
        assertEquals(Vec3.ZERO, spline.sample(0));
        assertEquals(Vec3.ZERO, spline.sample(-20));
        assertEquals(new Vec3(5, 0, 2), spline.sample(1));
        assertEquals(new Vec3(5, 0, 2), spline.sample(20));
        assertEquals(Vec3.ZERO, spline.sample(Double.NaN));
    }

    @Test void equalProgressProducesApproximatelyUniformTravel() {
        ConstantSpeedSpline spline = new ConstantSpeedSpline(List.of(new Vec3(-6, 1, -2), new Vec3(-2, 3, -5),
                new Vec3(3, 2, -4), new Vec3(7, 4, 1)));
        double minimum = Double.POSITIVE_INFINITY;
        double maximum = 0.0;
        Vec3 previous = spline.sample(0);
        for (int index = 1; index <= 20; index++) {
            Vec3 current = spline.sample(index / 20.0);
            double distance = previous.distanceTo(current);
            minimum = Math.min(minimum, distance);
            maximum = Math.max(maximum, distance);
            previous = current;
        }
        assertTrue(minimum > 0.0);
        assertTrue(maximum / minimum < 1.2, "arc-length lookup should keep step lengths visually uniform");
    }

    @Test void duplicatePointsStayFiniteAndInvalidInputsFailClearly() {
        ConstantSpeedSpline spline = new ConstantSpeedSpline(List.of(Vec3.ZERO, Vec3.ZERO, new Vec3(1, 0, 0)));
        Vec3 sample = spline.sample(0.25);
        assertTrue(Double.isFinite(sample.x) && Double.isFinite(sample.y) && Double.isFinite(sample.z));
        assertThrows(IllegalArgumentException.class, () -> new ConstantSpeedSpline(List.of(Vec3.ZERO)));
        assertThrows(IllegalArgumentException.class, () -> new ConstantSpeedSpline(List.of(Vec3.ZERO,
                new Vec3(Double.NaN, 0, 0))));
        NullPointerException nullPoint = assertThrows(NullPointerException.class,
                () -> new ConstantSpeedSpline(java.util.Arrays.asList(Vec3.ZERO, null)));
        assertEquals("control point must not be null", nullPoint.getMessage());
    }

    @Test void railMotionResolvesBackToTheSampledRelativePosition() {
        CinematicSubject subject = new CinematicSubject(CinematicSubject.Type.WORLD_POSITION, Optional.empty(),
                new Vec3(10, 20, 30), 1, 0);
        CameraMotion motion = CinematicMotions.splineRail(subject,
                List.of(new Vec3(-4, 1, 0), new Vec3(0, 2, -5), new Vec3(4, 1, 0)), OptionalDouble.of(52));
        CinematicRigState state = motion.sample(0.5, 1);
        assertEquals(subject.focus().add(new Vec3(0, 2, -5)).x, state.resolvePosition(1).x, 0.05);
        assertEquals(subject.focus().add(new Vec3(0, 2, -5)).y, state.resolvePosition(1).y, 0.05);
        assertEquals(subject.focus().add(new Vec3(0, 2, -5)).z, state.resolvePosition(1).z, 0.05);
        assertEquals(52, state.cinematicFov().orElseThrow(), 0.0);
    }
}
