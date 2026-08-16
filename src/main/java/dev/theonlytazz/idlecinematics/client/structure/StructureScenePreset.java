package dev.theonlytazz.idlecinematics.client.structure;

import dev.theonlytazz.idlecinematics.api.CameraMotion;
import dev.theonlytazz.idlecinematics.api.CinematicContext;
import dev.theonlytazz.idlecinematics.api.CinematicPreset;
import dev.theonlytazz.idlecinematics.api.CinematicRigState;
import dev.theonlytazz.idlecinematics.api.CinematicSubject;
import dev.theonlytazz.idlecinematics.api.SafetyPolicy;
import dev.theonlytazz.idlecinematics.api.TransitionSpec;
import dev.theonlytazz.idlecinematics.core.NamespacedId;

import java.util.OptionalDouble;
import java.util.Set;
import java.util.random.RandomGenerator;

/** Immutable parameterized structure scene used by scripting integrations. */
public record StructureScenePreset(NamespacedId id, NamespacedId structureTypeId, Style style, double weight,
                                   double distanceScale, double angularSpeed, double elevation,
                                   DurationRange duration, TransitionSpec transition,
                                   OptionalDouble cinematicFov) implements CinematicPreset {
    public StructureScenePreset {
        if (!Double.isFinite(weight) || weight <= 0.0) throw new IllegalArgumentException("weight must be finite and positive");
        if (!Double.isFinite(distanceScale) || distanceScale <= 0.0) throw new IllegalArgumentException("distanceScale must be finite and positive");
        if (!Double.isFinite(angularSpeed)) throw new IllegalArgumentException("angularSpeed must be finite");
        if (!Double.isFinite(elevation)) throw new IllegalArgumentException("elevation must be finite");
        if (cinematicFov.isPresent() && (!Double.isFinite(cinematicFov.getAsDouble())
                || cinematicFov.getAsDouble() < 1.0 || cinematicFov.getAsDouble() > 179.0)) {
            throw new IllegalArgumentException("cinematicFov must be between 1 and 179 degrees");
        }
    }

    @Override public String pool() { return "structure"; }
    @Override public Set<String> tags() {
        return style == Style.FLYTHROUGH ? Set.of("environment", "structure", "structure_flythrough", "scripted")
                : Set.of("environment", "structure", "scripted");
    }
    @Override public double contextScore(CinematicContext context) {
        return context.selectedStructure().filter(value -> value.typeId().equals(structureTypeId)
                        && (style != Style.FLYTHROUGH || value.route().size() >= 2))
                .map(value -> value.score() * weight).orElse(0.0);
    }
    @Override public CinematicSubject selectSubject(CinematicContext context, RandomGenerator random) {
        return context.selectedStructure().filter(value -> value.typeId().equals(structureTypeId))
                .map(dev.theonlytazz.idlecinematics.api.CinematicStructure::subject).orElse(context.player());
    }
    @Override public CameraMotion createMotion(CinematicContext context, CinematicSubject subject, RandomGenerator random) {
        double initialAngle = random.nextDouble(360.0);
        double framingDistance = Math.max(8.0, Math.min(90.0, subject.size() * 0.62 * distanceScale + 6.0));
        double approach = Math.toDegrees(Math.atan2(context.player().focus().z - subject.focus().z,
                context.player().focus().x - subject.focus().x));
        return (progress, elapsedSeconds) -> {
            double p = Math.max(0.0, Math.min(1.0, Double.isFinite(progress) ? progress : 0.0));
            double angle;
            double distance = framingDistance;
            double pitch = elevation;
            double lateral = 0.0;
            double vertical = 0.0;
            net.minecraft.world.phys.Vec3 anchor = subject.focus();
            net.minecraft.world.phys.Vec3 focus = subject.focus();
            CinematicRigState.YawMode yawMode = CinematicRigState.YawMode.SHORTEST_PATH;
            switch (style) {
                case ORBIT -> {
                    angle = initialAngle + elapsedSeconds * angularSpeed;
                    yawMode = angularSpeed >= 0.0 ? CinematicRigState.YawMode.FORWARD_ONLY
                            : CinematicRigState.YawMode.SHORTEST_PATH;
                }
                case FLYBY -> {
                    angle = approach + 180.0 + (p - 0.5) * 18.0;
                    lateral = (p - 0.5) * Math.min(30.0, subject.size() * 0.65);
                }
                case SWIRL -> {
                    angle = initialAngle + p * 240.0 + elapsedSeconds * angularSpeed;
                    pitch = elevation + p * 42.0;
                    vertical = Math.sin(p * Math.PI) * Math.min(8.0, subject.size() * 0.15);
                    yawMode = CinematicRigState.YawMode.FORWARD_ONLY;
                }
                case FLYTHROUGH -> {
                    var route = context.selectedStructure().orElseThrow().route();
                    double total = routeLength(route);
                    anchor = pointAt(route, total * p);
                    focus = pointAt(route, Math.min(total, total * p + 1.5));
                    if (focus.distanceToSqr(anchor) < 1.0e-6) {
                        focus = anchor.add(route.getLast().subtract(route.get(route.size() - 2)).normalize().scale(1.5));
                    }
                    var backward = anchor.subtract(focus).normalize();
                    angle = Math.toDegrees(Math.atan2(backward.z, backward.x));
                    distance = 0.25;
                    pitch = Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, backward.y))));
                }
                case HOLD -> {
                    angle = initialAngle + Math.sin(p * Math.PI * 2.0) * angularSpeed;
                    lateral = Math.sin(p * Math.PI * 2.0) * 0.5;
                }
                default -> throw new IllegalStateException("Unknown structure scene style " + style);
            }
            return new CinematicRigState(anchor, focus, distance, angle, pitch, lateral,
                    vertical, 0.0, cinematicFov, subject, yawMode);
        };
    }
    @Override public SafetyPolicy safety() {
        if (style == Style.FLYTHROUGH) {
            return new SafetyPolicy(0.25, 1.0, -82.0, 82.0, 0.34, SafetyPolicy.FluidPolicy.REJECT, 0.25);
        }
        return new SafetyPolicy(2.0, 96.0, -76.0, 78.0, 0.32, SafetyPolicy.FluidPolicy.ALLOW_ALL, 0.5);
    }
    private static double routeLength(java.util.List<net.minecraft.world.phys.Vec3> route) {
        double length = 0.0;
        for (int index = 1; index < route.size(); index++) length += route.get(index - 1).distanceTo(route.get(index));
        return length;
    }
    private static net.minecraft.world.phys.Vec3 pointAt(java.util.List<net.minecraft.world.phys.Vec3> route, double target) {
        double cursor = Math.max(0.0, target);
        for (int index = 1; index < route.size(); index++) {
            var start = route.get(index - 1); var end = route.get(index); double length = start.distanceTo(end);
            if (cursor <= length || index == route.size() - 1) {
                return start.lerp(end, length < 1.0e-8 ? 0.0 : Math.min(1.0, cursor / length));
            }
            cursor -= length;
        }
        return route.getLast();
    }
    public enum Style { ORBIT, FLYBY, SWIRL, FLYTHROUGH, HOLD }
}
