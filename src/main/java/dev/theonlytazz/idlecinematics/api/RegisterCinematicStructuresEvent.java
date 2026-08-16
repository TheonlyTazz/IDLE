package dev.theonlytazz.idlecinematics.api;

import dev.theonlytazz.idlecinematics.client.structure.StructureRegistry;
import net.neoforged.bus.api.Event;

/** Client event fired once before the structure-definition registry becomes immutable. */
public final class RegisterCinematicStructuresEvent extends Event {
    private final StructureRegistry registry;
    public RegisterCinematicStructuresEvent(StructureRegistry registry) { this.registry = registry; }
    public void register(CinematicStructureDefinition definition) { registry.register(definition); }
}
