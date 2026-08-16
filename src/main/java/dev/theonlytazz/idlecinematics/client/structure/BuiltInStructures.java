package dev.theonlytazz.idlecinematics.client.structure;

import dev.theonlytazz.idlecinematics.api.CinematicStructureDefinition;

import java.util.List;

final class BuiltInStructures {
    private BuiltInStructures() {}
    static List<CinematicStructureDefinition> create() {
        return List.of(
                CinematicStructureDefinition.builder("idlecinematics:village")
                        .structures("minecraft:village_plains", "minecraft:village_desert", "minecraft:village_savanna",
                                "minecraft:village_snowy", "minecraft:village_taiga").score(1.7)
                        .tags("flyby", "swirl", "flythrough").build(),
                CinematicStructureDefinition.builder("idlecinematics:nether_fortress")
                        .structure("minecraft:fortress").score(2.1).focusHeight(0.6).tags("nether", "flythrough").build(),
                CinematicStructureDefinition.builder("idlecinematics:bastion")
                        .structure("minecraft:bastion_remnant").score(2.2).focusHeight(0.6).tags("nether", "orbit").build(),
                CinematicStructureDefinition.builder("idlecinematics:end_city")
                        .structure("minecraft:end_city").score(2.2).focusHeight(0.62).tags("end", "swirl").build(),
                CinematicStructureDefinition.builder("idlecinematics:ocean_monument")
                        .structure("minecraft:monument").score(1.8).focusHeight(0.55).tags("orbit", "water").build(),
                CinematicStructureDefinition.builder("idlecinematics:ancient_city")
                        .structure("minecraft:ancient_city").score(1.9).focusHeight(0.42)
                        .tags("cave", "flythrough", "interior_route").build(),
                CinematicStructureDefinition.builder("idlecinematics:stronghold")
                        .structure("minecraft:stronghold").score(1.5).tags("cave", "flythrough").build(),
                CinematicStructureDefinition.builder("idlecinematics:trial_chambers")
                        .structure("minecraft:trial_chambers").score(1.8).tags("cave", "flythrough").build());
    }
}
