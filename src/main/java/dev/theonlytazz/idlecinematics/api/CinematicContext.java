package dev.theonlytazz.idlecinematics.api;

import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record CinematicContext(
        CinematicSubject player,
        DimensionKind dimension,
        DayPhase dayPhase,
        boolean enclosed,
        boolean openSky,
        Weather weather,
        FluidState fluidState,
        int lightLevel,
        int effectiveRenderDistance,
        double ceilingClearance,
        double floorDrop,
        List<DirectionalProbe> directions,
        List<CinematicSubject> nearbySubjects,
        Optional<CinematicSubject> selectedSubject,
        Optional<CinematicSubject> terrainTarget,
        Optional<CinematicSubject> celestialTarget,
        List<CinematicLandmark> nearbyLandmarks,
        Optional<CinematicLandmark> selectedLandmark,
        List<CinematicStructure> nearbyStructures,
        Optional<CinematicStructure> selectedStructure) {

    public CinematicContext {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(dimension, "dimension");
        Objects.requireNonNull(dayPhase, "dayPhase");
        Objects.requireNonNull(weather, "weather");
        Objects.requireNonNull(fluidState, "fluidState");
        directions = List.copyOf(directions);
        nearbySubjects = List.copyOf(nearbySubjects);
        selectedSubject = Objects.requireNonNull(selectedSubject, "selectedSubject");
        terrainTarget = Objects.requireNonNull(terrainTarget, "terrainTarget");
        celestialTarget = Objects.requireNonNull(celestialTarget, "celestialTarget");
        nearbyLandmarks = List.copyOf(nearbyLandmarks);
        selectedLandmark = Objects.requireNonNull(selectedLandmark, "selectedLandmark");
        nearbyStructures = List.copyOf(nearbyStructures);
        selectedStructure = Objects.requireNonNull(selectedStructure, "selectedStructure");
        lightLevel = Math.max(0, Math.min(15, lightLevel));
        effectiveRenderDistance = Math.max(2, effectiveRenderDistance);
    }

    /** Source-compatible API-v1 constructor for presets that do not consume landmarks. */
    public CinematicContext(CinematicSubject player, DimensionKind dimension, DayPhase dayPhase, boolean enclosed,
                            boolean openSky, Weather weather, FluidState fluidState, int lightLevel,
                            int effectiveRenderDistance, double ceilingClearance, double floorDrop,
                            List<DirectionalProbe> directions, List<CinematicSubject> nearbySubjects,
                            Optional<CinematicSubject> selectedSubject, Optional<CinematicSubject> terrainTarget,
                            Optional<CinematicSubject> celestialTarget) {
        this(player, dimension, dayPhase, enclosed, openSky, weather, fluidState, lightLevel,
                effectiveRenderDistance, ceilingClearance, floorDrop, directions, nearbySubjects, selectedSubject,
                terrainTarget, celestialTarget, List.of(), Optional.empty(), List.of(), Optional.empty());
    }

    /** Source-compatible API-v1 constructor for presets that consume landmarks but not structures. */
    public CinematicContext(CinematicSubject player, DimensionKind dimension, DayPhase dayPhase, boolean enclosed,
                            boolean openSky, Weather weather, FluidState fluidState, int lightLevel,
                            int effectiveRenderDistance, double ceilingClearance, double floorDrop,
                            List<DirectionalProbe> directions, List<CinematicSubject> nearbySubjects,
                            Optional<CinematicSubject> selectedSubject, Optional<CinematicSubject> terrainTarget,
                            Optional<CinematicSubject> celestialTarget, List<CinematicLandmark> nearbyLandmarks,
                            Optional<CinematicLandmark> selectedLandmark) {
        this(player, dimension, dayPhase, enclosed, openSky, weather, fluidState, lightLevel,
                effectiveRenderDistance, ceilingClearance, floorDrop, directions, nearbySubjects, selectedSubject,
                terrainTarget, celestialTarget, nearbyLandmarks, selectedLandmark, List.of(), Optional.empty());
    }

    public boolean openArea() { return directions.stream().filter(probe -> probe.openDistance() >= 11.9).count() >= 4; }
    public Optional<DirectionalProbe> mostOpenDirection() {
        return directions.stream().max(java.util.Comparator.comparingDouble(DirectionalProbe::openDistance));
    }
    public Optional<DirectionalProbe> parallaxDirection() {
        return directions.stream().filter(probe -> probe.foreground().isPresent() && probe.openDistance() >= 8.0)
                .max(java.util.Comparator.comparingDouble(DirectionalProbe::openDistance));
    }

    public enum DimensionKind { OVERWORLD, NETHER, END, OTHER }
    public enum DayPhase { SUNRISE, DAY, SUNSET, NIGHT }
    public enum Weather { CLEAR, RAIN, THUNDER }
    public enum FluidState { DRY, WATER, LAVA, OTHER }

    public record DirectionalProbe(Vec3 direction, double openDistance, Optional<Vec3> foreground,
                                   Optional<Vec3> wallTarget, double floorDrop, double cameraClearance) {
        public DirectionalProbe {
            Objects.requireNonNull(direction, "direction");
            Objects.requireNonNull(foreground, "foreground");
            Objects.requireNonNull(wallTarget, "wallTarget");
        }
    }
}
