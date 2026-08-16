package dev.theonlytazz.idlecinematics.api;

import dev.theonlytazz.idlecinematics.core.NamespacedId;
import net.minecraft.world.phys.Vec3;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Immutable server-authoritative structure instance visible to the cinematic director. */
public record CinematicStructure(NamespacedId typeId, NamespacedId structureId, int minX, int minY, int minZ,
                                 int maxX, int maxY, int maxZ, Vec3 focus, double score, Set<String> tags) {
    public CinematicStructure {
        Objects.requireNonNull(typeId, "typeId");
        Objects.requireNonNull(structureId, "structureId");
        Objects.requireNonNull(focus, "focus");
        Objects.requireNonNull(tags, "tags");
        if (minX > maxX || minY > maxY || minZ > maxZ) throw new IllegalArgumentException("Invalid structure bounds");
        if (!Double.isFinite(score) || score <= 0.0) throw new IllegalArgumentException("score must be finite and positive");
        tags = Set.copyOf(tags);
    }

    public double horizontalSpan() { return Math.max(maxX - minX + 1.0, maxZ - minZ + 1.0); }
    public double height() { return maxY - minY + 1.0; }
    public CinematicSubject subject() {
        return new CinematicSubject(CinematicSubject.Type.WORLD_POSITION, Optional.empty(), focus(),
                Math.max(horizontalSpan(), height()), 0.0);
    }
}
