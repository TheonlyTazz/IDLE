package dev.theonlytazz.idlecinematics.integration.kubejs;

import dev.theonlytazz.idlecinematics.api.CinematicPreset;
import dev.theonlytazz.idlecinematics.api.TransitionSpec;
import dev.theonlytazz.idlecinematics.client.structure.StructureScenePreset;
import dev.theonlytazz.idlecinematics.core.NamespacedId;

import java.util.Locale;
import java.util.OptionalDouble;

public final class KubeStructureSceneBuilder {
    private final String id;
    private final String structureTypeId;
    private final StructureScenePreset.Style style;
    private double weight = 1.0;
    private double distanceScale = 1.0;
    private double speed = 8.0;
    private double elevation = 18.0;
    private double minimumDuration = 10.0;
    private double maximumDuration = 16.0;
    private TransitionSpec transition = TransitionSpec.matchMove();
    private OptionalDouble fov = OptionalDouble.empty();

    KubeStructureSceneBuilder(String id, String structureTypeId, String style) {
        this.id = id;
        this.structureTypeId = structureTypeId;
        try { this.style = StructureScenePreset.Style.valueOf(style.toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown structure scene style '" + style
                    + "'; expected orbit, flyby, swirl, flythrough, or hold", exception);
        }
    }
    public KubeStructureSceneBuilder weight(double value) { weight = value; return this; }
    public KubeStructureSceneBuilder distance(double value) { distanceScale = value; return this; }
    public KubeStructureSceneBuilder speed(double value) { speed = value; return this; }
    public KubeStructureSceneBuilder elevation(double value) { elevation = value; return this; }
    public KubeStructureSceneBuilder duration(double minimum, double maximum) { minimumDuration = minimum; maximumDuration = maximum; return this; }
    public KubeStructureSceneBuilder fov(double value) { fov = OptionalDouble.of(value); return this; }
    public KubeStructureSceneBuilder transition(String value) {
        transition = switch (value.toLowerCase(Locale.ROOT)) {
            case "cut" -> TransitionSpec.cut();
            case "damped" -> TransitionSpec.damped(0.7);
            case "match_move", "matchmove" -> TransitionSpec.matchMove();
            case "continue_orbit", "continueorbit" -> TransitionSpec.continueOrbit();
            default -> throw new IllegalArgumentException("Unknown transition '" + value
                    + "'; expected cut, damped, match_move, or continue_orbit");
        };
        return this;
    }
    CinematicPreset build() {
        return new StructureScenePreset(NamespacedId.parse(id), NamespacedId.parse(structureTypeId), style, weight,
                distanceScale, speed, elevation, new CinematicPreset.DurationRange(minimumDuration, maximumDuration),
                transition, fov);
    }
}
