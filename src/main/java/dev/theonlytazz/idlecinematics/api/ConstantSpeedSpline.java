package dev.theonlytazz.idlecinematics.api;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Cardinal cubic spline sampled through a precomputed arc-length table.
 * Equal progress intervals therefore approximate equal world-space travel distances.
 */
public final class ConstantSpeedSpline {
    private static final int SUBDIVISIONS_PER_SEGMENT = 32;
    private static final double DEGENERATE_LENGTH = 1.0e-9;
    private final List<Vec3> samples;
    private final double[] distances;
    private final double length;

    public ConstantSpeedSpline(List<Vec3> controlPoints) {
        Objects.requireNonNull(controlPoints, "controlPoints");
        if (controlPoints.size() < 2) throw new IllegalArgumentException("A spline requires at least two control points");
        for (Vec3 point : controlPoints) {
            Objects.requireNonNull(point, "control point must not be null");
            if (!finite(point)) throw new IllegalArgumentException("Spline control points must be finite");
        }
        List<Vec3> points = List.copyOf(controlPoints);
        samples = buildSamples(points);
        distances = new double[samples.size()];
        double total = 0.0;
        for (int index = 1; index < samples.size(); index++) {
            total += samples.get(index - 1).distanceTo(samples.get(index));
            distances[index] = total;
        }
        length = total;
    }

    public Vec3 sample(double progress) {
        double bounded = clamp(progress);
        if (bounded == 0.0 || length <= DEGENERATE_LENGTH) return samples.getFirst();
        if (bounded == 1.0) return samples.getLast();
        double target = bounded * length;
        int low = 1;
        int high = distances.length - 1;
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (distances[middle] < target) low = middle + 1;
            else high = middle;
        }
        int upper = low;
        int lower = upper - 1;
        double section = distances[upper] - distances[lower];
        double local = section <= DEGENERATE_LENGTH ? 0.0 : (target - distances[lower]) / section;
        return samples.get(lower).lerp(samples.get(upper), clamp(local));
    }

    public double length() { return length; }

    private static List<Vec3> buildSamples(List<Vec3> points) {
        List<Vec3> result = new ArrayList<>((points.size() - 1) * SUBDIVISIONS_PER_SEGMENT + 1);
        result.add(points.getFirst());
        for (int segment = 0; segment < points.size() - 1; segment++) {
            Vec3 before = points.get(Math.max(0, segment - 1));
            Vec3 start = points.get(segment);
            Vec3 end = points.get(segment + 1);
            Vec3 after = points.get(Math.min(points.size() - 1, segment + 2));
            Vec3 startTangent = end.subtract(before).scale(0.5);
            Vec3 endTangent = after.subtract(start).scale(0.5);
            for (int sample = 1; sample <= SUBDIVISIONS_PER_SEGMENT; sample++) {
                double t = sample / (double) SUBDIVISIONS_PER_SEGMENT;
                result.add(hermite(start, end, startTangent, endTangent, t));
            }
        }
        result.set(result.size() - 1, points.getLast());
        return List.copyOf(result);
    }

    private static Vec3 hermite(Vec3 start, Vec3 end, Vec3 startTangent, Vec3 endTangent, double t) {
        double squared = t * t;
        double cubed = squared * t;
        double startWeight = 2.0 * cubed - 3.0 * squared + 1.0;
        double startTangentWeight = cubed - 2.0 * squared + t;
        double endWeight = -2.0 * cubed + 3.0 * squared;
        double endTangentWeight = cubed - squared;
        return start.scale(startWeight).add(startTangent.scale(startTangentWeight))
                .add(end.scale(endWeight)).add(endTangent.scale(endTangentWeight));
    }

    private static boolean finite(Vec3 value) {
        return Double.isFinite(value.x) && Double.isFinite(value.y) && Double.isFinite(value.z);
    }

    private static double clamp(double value) {
        if (!Double.isFinite(value)) return 0.0;
        return Math.max(0.0, Math.min(1.0, value));
    }
}
