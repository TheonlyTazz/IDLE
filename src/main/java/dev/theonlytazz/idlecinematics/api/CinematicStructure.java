package dev.theonlytazz.idlecinematics.api;

import dev.theonlytazz.idlecinematics.core.NamespacedId;
import net.minecraft.world.phys.Vec3;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Immutable server-authoritative structure instance visible to the cinematic director. */
public record CinematicStructure(NamespacedId typeId, NamespacedId structureId, int minX, int minY, int minZ,
                                 int maxX, int maxY, int maxZ, Vec3 focus, double score, Set<String> tags,
                                 java.util.List<CinematicStructurePiece> pieces, java.util.List<Vec3> route) {
    public CinematicStructure {
        Objects.requireNonNull(typeId, "typeId");
        Objects.requireNonNull(structureId, "structureId");
        Objects.requireNonNull(focus, "focus");
        Objects.requireNonNull(tags, "tags");
        Objects.requireNonNull(pieces, "pieces");
        Objects.requireNonNull(route, "route");
        if (minX > maxX || minY > maxY || minZ > maxZ) throw new IllegalArgumentException("Invalid structure bounds");
        if (!Double.isFinite(score) || score <= 0.0) throw new IllegalArgumentException("score must be finite and positive");
        tags = Set.copyOf(tags);
        pieces = java.util.List.copyOf(pieces);
        route = java.util.List.copyOf(route);
    }

    public double horizontalSpan() { return Math.max(maxX - minX + 1.0, maxZ - minZ + 1.0); }
    public double height() { return maxY - minY + 1.0; }
    public CinematicSubject subject() {
        return new CinematicSubject(CinematicSubject.Type.WORLD_POSITION, Optional.empty(), focus(),
                Math.max(horizontalSpan(), height()), 0.0);
    }
    public CinematicStructure withRoute(java.util.List<Vec3> value) {
        return new CinematicStructure(typeId, structureId, minX, minY, minZ, maxX, maxY, maxZ,
                focus, score, tags, pieces, value);
    }
}
