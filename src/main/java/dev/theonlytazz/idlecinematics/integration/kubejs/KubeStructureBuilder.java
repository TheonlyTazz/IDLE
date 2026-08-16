package dev.theonlytazz.idlecinematics.integration.kubejs;

import dev.theonlytazz.idlecinematics.api.CinematicStructureDefinition;

import java.util.ArrayList;
import java.util.List;

public final class KubeStructureBuilder {
    private final String id;
    private final List<String> structures = new ArrayList<>();
    private double score = 1.0;
    private double searchRadius = 192.0;
    private double focusHeight = 0.55;
    private final List<String> tags = new ArrayList<>();

    KubeStructureBuilder(String id, String structure) { this.id = id; structures.add(structure); }
    public KubeStructureBuilder structure(String value) { structures.add(value); return this; }
    public KubeStructureBuilder score(double value) { score = value; return this; }
    public KubeStructureBuilder searchRadius(double value) { searchRadius = value; return this; }
    public KubeStructureBuilder focusHeight(double value) { focusHeight = value; return this; }
    public KubeStructureBuilder tag(String value) { tags.add(value); return this; }
    CinematicStructureDefinition build() {
        CinematicStructureDefinition.Builder builder = CinematicStructureDefinition.builder(id)
                .score(score).searchRadius(searchRadius).focusHeight(focusHeight);
        for (String structure : structures) builder.structure(structure);
        for (String tag : tags) builder.tags(tag);
        return builder.build();
    }
}
