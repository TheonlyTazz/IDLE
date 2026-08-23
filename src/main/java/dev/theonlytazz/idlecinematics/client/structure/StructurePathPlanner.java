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
        route = simplify(route, segments);
        return routeLength(route) >= 4.0 ? List.copyOf(route) : List.of();
    }

    private static java.util.Optional<Vec3> firstClearPoint(CinematicStructurePiece piece, PointValidator validator) {
        double centerX = (piece.minX() + piece.maxX() + 1) * 0.5;
        double centerZ = (piece.minZ() + piece.maxZ() + 1) * 0.5;
        double insetX = Math.min(2.0, Math.max(0.0, (piece.maxX() - piece.minX()) * 0.25));
        double insetZ = Math.min(2.0, Math.max(0.0, (piece.maxZ() - piece.minZ()) * 0.25));
        double[] xs = {centerX, centerX - insetX, centerX + insetX};
        double[] zs = {centerZ, centerZ - insetZ, centerZ + insetZ};
        double low = piece.minY() + 1.65;
        double middle = (piece.minY() + piece.maxY() + 1) * 0.5;
        double high = piece.maxY() - 0.65;
        double[] ys = {low, middle, high};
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

    private static List<Vec3> simplify(List<Vec3> route, SegmentValidator segments) {
        List<Vec3> result = new ArrayList<>();
        int current = 0;
        result.add(route.getFirst());
        while (current < route.size() - 1) {
            int next = current + 1;
            for (int candidate = route.size() - 1; candidate > next; candidate--) {
                if (segments.clear(route.get(current), route.get(candidate))) { next = candidate; break; }
            }
            result.add(route.get(next));
            current = next;
        }
        return result;
    }

    private static double routeLength(List<Vec3> route) {
        double length = 0.0;
        for (int index = 1; index < route.size(); index++) length += route.get(index - 1).distanceTo(route.get(index));
        return length;
    }

    private record Node(CinematicStructurePiece piece, Vec3 point) {}
    private record Search(int[] distance, int[] previous) {}
}
