package dev.theonlytazz.idlecinematics.client.structure;

import dev.theonlytazz.idlecinematics.api.CinematicStructure;
import dev.theonlytazz.idlecinematics.api.CinematicStructurePiece;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Bounded piece-graph planner. It considers only server-supplied pieces and caller-validated camera volumes. */
public final class StructurePathPlanner {
    private static final int MAX_ROUTE_NODES = 64;
    private StructurePathPlanner() {}

    @FunctionalInterface public interface PointValidator { boolean clear(Vec3 point); }
    @FunctionalInterface public interface SegmentValidator { boolean clear(Vec3 start, Vec3 end); }

    public static List<Vec3> plan(CinematicStructure structure, PointValidator points, SegmentValidator segments) {
        return plan(structure, points, segments, Options.standard());
    }

    public static List<Vec3> plan(CinematicStructure structure, PointValidator points, SegmentValidator segments,
                                  Options options) {
        List<Node> nodes = new ArrayList<>();
        for (CinematicStructurePiece piece : structure.pieces()) {
            firstClearPoint(piece, points).ifPresent(point -> nodes.add(new Node(piece, point)));
            if (nodes.size() >= MAX_ROUTE_NODES) break;
        }
        if (nodes.size() < 2) return List.of();
        List<List<Integer>> edges = new ArrayList<>(nodes.size());
        for (int index = 0; index < nodes.size(); index++) edges.add(new ArrayList<>());
        for (int left = 0; left < nodes.size(); left++) {
            for (int right = left + 1; right < nodes.size(); right++) {
                if (adjacent(nodes.get(left).piece(), nodes.get(right).piece())
                        && segments.clear(nodes.get(left).point(), nodes.get(right).point())) {
                    edges.get(left).add(right);
                    edges.get(right).add(left);
                }
            }
        }
        List<Integer> best = List.of();
        double bestScore = 0.0;
        for (int start = 0; start < nodes.size(); start++) {
            Search search = search(start, edges);
            for (int end = 0; end < nodes.size(); end++) {
                if (search.distance()[end] < 1) continue;
                double score = search.distance()[end] * 8.0 + nodes.get(start).point().distanceTo(nodes.get(end).point());
                if (score > bestScore) {
                    bestScore = score;
                    best = reconstruct(start, end, search.previous());
                }
            }
        }
        if (best.size() < 2) return List.of();
        List<Vec3> route = best.stream().map(index -> nodes.get(index).point()).toList();
        route = simplify(route, segments, options.maximumShortcut());
        if (options.smoothCorners()) route = smooth(route, segments);
        route = trimAround(route, structure.focus(), options.maximumRouteLength());
        return routeLength(route) >= 4.0 ? List.copyOf(route) : List.of();
    }

    private static java.util.Optional<Vec3> firstClearPoint(CinematicStructurePiece piece, PointValidator validator) {
        double centerX = (piece.minX() + piece.maxX() + 1) * 0.5;
        double centerZ = (piece.minZ() + piece.maxZ() + 1) * 0.5;
        double insetX = Math.min(2.0, Math.max(0.0, (piece.maxX() - piece.minX()) * 0.25));
        double insetZ = Math.min(2.0, Math.max(0.0, (piece.maxZ() - piece.minZ()) * 0.25));
        double[] xs = {centerX, centerX - insetX, centerX + insetX};
        double[] zs = {centerZ, centerZ - insetZ, centerZ + insetZ};
        List<Double> ys = new ArrayList<>();
        double low = piece.minY() + 1.65;
        double high = piece.maxY() - 0.65;
        for (double y = low; y <= high && ys.size() < 16; y += 1.0) ys.add(y);
        double middle = (piece.minY() + piece.maxY() + 1) * 0.5;
        if (middle >= low && middle <= high && !ys.contains(middle)) ys.add(middle);
        for (double y : ys) for (double x : xs) for (double z : zs) {
            Vec3 candidate = new Vec3(x, y, z);
            if (validator.clear(candidate)) return java.util.Optional.of(candidate);
        }
        return java.util.Optional.empty();
    }

    private static boolean adjacent(CinematicStructurePiece left, CinematicStructurePiece right) {
        return gap(left.minX(), left.maxX(), right.minX(), right.maxX()) <= 3
                && gap(left.minY(), left.maxY(), right.minY(), right.maxY()) <= 3
                && gap(left.minZ(), left.maxZ(), right.minZ(), right.maxZ()) <= 3;
    }

    private static int gap(int firstMin, int firstMax, int secondMin, int secondMax) {
        if (firstMax >= secondMin && secondMax >= firstMin) return 0;
        return firstMax < secondMin ? secondMin - firstMax - 1 : firstMin - secondMax - 1;
    }

    private static Search search(int start, List<List<Integer>> edges) {
        int[] distance = new int[edges.size()];
        int[] previous = new int[edges.size()];
        Arrays.fill(distance, -1); Arrays.fill(previous, -1);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        distance[start] = 0; queue.add(start);
        while (!queue.isEmpty()) {
            int current = queue.removeFirst();
            for (int next : edges.get(current)) if (distance[next] < 0) {
                distance[next] = distance[current] + 1;
                previous[next] = current;
                queue.addLast(next);
            }
        }
        return new Search(distance, previous);
    }

    private static List<Integer> reconstruct(int start, int end, int[] previous) {
        List<Integer> result = new ArrayList<>();
        for (int current = end; current >= 0; current = previous[current]) {
            result.add(current);
            if (current == start) break;
        }
        Collections.reverse(result);
        return result.isEmpty() || result.getFirst() != start ? List.of() : result;
    }

    private static List<Vec3> simplify(List<Vec3> route, SegmentValidator segments, double maximumShortcut) {
        List<Vec3> result = new ArrayList<>();
        int current = 0;
        result.add(route.getFirst());
        while (current < route.size() - 1) {
            int next = current + 1;
            for (int candidate = route.size() - 1; candidate > next; candidate--) {
                if (route.get(current).distanceTo(route.get(candidate)) <= maximumShortcut
                        && segments.clear(route.get(current), route.get(candidate))) { next = candidate; break; }
            }
            result.add(route.get(next));
            current = next;
        }
        return result;
    }

    private static List<Vec3> smooth(List<Vec3> route, SegmentValidator segments) {
        if (route.size() < 3) return route;
        List<Vec3> result = new ArrayList<>();
        result.add(route.getFirst());
        for (int index = 1; index < route.size() - 1; index++) {
            Vec3 previous = route.get(index - 1);
            Vec3 corner = route.get(index);
            Vec3 next = route.get(index + 1);
            Vec3 incoming = previous.lerp(corner, 0.78);
            Vec3 outgoing = corner.lerp(next, 0.22);
            if (segments.clear(incoming, outgoing)) {
                result.add(incoming);
                result.add(outgoing);
            } else {
                result.add(corner);
            }
        }
        result.add(route.getLast());
        return result;
    }

    private static List<Vec3> trimAround(List<Vec3> route, Vec3 focus, double maximumLength) {
        double total = routeLength(route);
        if (total <= maximumLength || route.size() < 2) return route;
        int nearest = 0;
        for (int index = 1; index < route.size(); index++) {
            if (route.get(index).distanceToSqr(focus) < route.get(nearest).distanceToSqr(focus)) nearest = index;
        }
        double center = 0.0;
        for (int index = 1; index <= nearest; index++) center += route.get(index - 1).distanceTo(route.get(index));
        double start = Math.max(0.0, Math.min(total - maximumLength, center - maximumLength * 0.5));
        double end = start + maximumLength;
        List<Vec3> result = new ArrayList<>();
        result.add(pointAt(route, start));
        double cursor = 0.0;
        for (int index = 1; index < route.size(); index++) {
            cursor += route.get(index - 1).distanceTo(route.get(index));
            if (cursor > start && cursor < end) result.add(route.get(index));
        }
        result.add(pointAt(route, end));
        return result;
    }

    private static Vec3 pointAt(List<Vec3> route, double target) {
        double cursor = Math.max(0.0, target);
        for (int index = 1; index < route.size(); index++) {
            Vec3 start = route.get(index - 1);
            Vec3 end = route.get(index);
            double length = start.distanceTo(end);
            if (cursor <= length || index == route.size() - 1) {
                return start.lerp(end, length < 1.0e-8 ? 0.0 : Math.min(1.0, cursor / length));
            }
            cursor -= length;
        }
        return route.getLast();
    }

    private static double routeLength(List<Vec3> route) {
        double length = 0.0;
        for (int index = 1; index < route.size(); index++) length += route.get(index - 1).distanceTo(route.get(index));
        return length;
    }

    private record Node(CinematicStructurePiece piece, Vec3 point) {}
    private record Search(int[] distance, int[] previous) {}

    public record Options(double maximumRouteLength, double maximumShortcut, boolean smoothCorners) {
        public Options {
            if (!Double.isFinite(maximumRouteLength) || maximumRouteLength < 4.0) {
                throw new IllegalArgumentException("maximumRouteLength must be finite and at least four blocks");
            }
            if (!Double.isFinite(maximumShortcut) || maximumShortcut < 1.0) {
                throw new IllegalArgumentException("maximumShortcut must be finite and positive");
            }
        }
        public static Options standard() { return new Options(64.0, 32.0, true); }
        public static Options interior() { return new Options(40.0, 14.0, true); }
    }
}
