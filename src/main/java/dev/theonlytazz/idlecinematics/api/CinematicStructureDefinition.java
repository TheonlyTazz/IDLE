package dev.theonlytazz.idlecinematics.api;

import dev.theonlytazz.idlecinematics.core.NamespacedId;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Declarative mapping from server-authoritative structure IDs to cinematic subjects. */
public final class CinematicStructureDefinition {
    private final NamespacedId id;
    private final Set<NamespacedId> structures;
    private final double score;
    private final double searchRadius;
    private final double focusHeight;
    private final Set<String> tags;

    private CinematicStructureDefinition(Builder builder) {
        id = Objects.requireNonNull(builder.id, "id");
        structures = Set.copyOf(builder.structures);
        if (structures.isEmpty()) throw new IllegalArgumentException("Structure definitions require at least one structure identifier");
        score = positive(builder.score, "score");
        searchRadius = positive(builder.searchRadius, "searchRadius");
        if (!Double.isFinite(builder.focusHeight) || builder.focusHeight < 0.0 || builder.focusHeight > 1.0) {
            throw new IllegalArgumentException("focusHeight must be between zero and one");
        }
        focusHeight = builder.focusHeight;
        tags = Set.copyOf(builder.tags);
    }

    public NamespacedId id() { return id; }
    public Set<NamespacedId> structures() { return structures; }
    public double searchRadius() { return searchRadius; }

    public Optional<CinematicStructure> detect(NamespacedId structureId, int minX, int minY, int minZ,
                                                int maxX, int maxY, int maxZ, Vec3 playerFocus,
                                                java.util.List<CinematicStructurePiece> pieces) {
        if (!structures.contains(structureId) || minX > maxX || minY > maxY || minZ > maxZ) return Optional.empty();
        Vec3 focus = new Vec3((minX + maxX + 1) * 0.5,
                minY + (maxY - minY + 1.0) * focusHeight, (minZ + maxZ + 1) * 0.5);
        if (focus.distanceTo(playerFocus) > searchRadius) return Optional.empty();
        return Optional.of(new CinematicStructure(id, structureId, minX, minY, minZ, maxX, maxY, maxZ,
                focus, score, tags, pieces, java.util.List.of()));
    }

    public static Builder builder(String id) { return new Builder(NamespacedId.parse(id)); }
    public static Builder builder(NamespacedId id) { return new Builder(id); }

    private static double positive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0.0) throw new IllegalArgumentException(name + " must be finite and positive");
        return value;
    }

    public static final class Builder {
        private final NamespacedId id;
        private final Set<NamespacedId> structures = new LinkedHashSet<>();
        private double score = 1.0;
        private double searchRadius = 192.0;
        private double focusHeight = 0.55;
        private final Set<String> tags = new LinkedHashSet<>();

        private Builder(NamespacedId id) { this.id = Objects.requireNonNull(id, "id"); }
        public Builder structure(String value) { structures.add(NamespacedId.parse(value)); return this; }
        public Builder structures(String... values) { for (String value : values) structure(value); return this; }
        public Builder score(double value) { score = value; return this; }
        public Builder searchRadius(double value) { searchRadius = value; return this; }
        public Builder focusHeight(double value) { focusHeight = value; return this; }
        public Builder tags(String... values) { tags.addAll(Set.of(values)); return this; }
        public CinematicStructureDefinition build() { return new CinematicStructureDefinition(this); }
    }
}
