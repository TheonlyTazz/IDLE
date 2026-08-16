package dev.theonlytazz.idlecinematics.api;

import dev.theonlytazz.idlecinematics.client.structure.StructureRegistry;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Objects;
import java.util.function.Consumer;

/** Version-one entry point for exact, server-supplied structure landmarks. */
public final class CinematicStructures {
    public static final int API_VERSION = 1;
    private static boolean completed;

    private CinematicStructures() {}
    public static synchronized void register(CinematicStructureDefinition definition) {
        if (completed) throw new IllegalStateException("Cinematic structure registration is already complete");
        StructureRegistry.active().register(Objects.requireNonNull(definition, "definition"));
    }
    public static synchronized boolean isRegistrationOpen() { return !completed; }
    public static void bootstrap() { StructureRegistry.active(); }
    public static void completeRegistration() { completeRegistration(event -> NeoForge.EVENT_BUS.post(event)); }
    static synchronized void completeRegistration(Consumer<RegisterCinematicStructuresEvent> dispatcher) {
        if (completed) return;
        StructureRegistry registry = StructureRegistry.active();
        dispatcher.accept(new RegisterCinematicStructuresEvent(registry));
        registry.freeze();
        completed = true;
    }
}
