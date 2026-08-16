package dev.theonlytazz.idlecinematics.client.structure;

import dev.theonlytazz.idlecinematics.api.CinematicStructure;
import dev.theonlytazz.idlecinematics.api.CinematicStructureDefinition;
import dev.theonlytazz.idlecinematics.api.CinematicStructurePiece;
import dev.theonlytazz.idlecinematics.core.NamespacedId;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class StructureRegistry {
    private static StructureRegistry active;
    private final Map<NamespacedId, CinematicStructureDefinition> definitions = new LinkedHashMap<>();
    private final Map<NamespacedId, List<CinematicStructureDefinition>> definitionsByStructure = new LinkedHashMap<>();
    private boolean frozen;

    public synchronized StructureRegistry register(CinematicStructureDefinition definition) {
        if (frozen) throw new IllegalStateException("Cinematic structure registry is immutable");
        CinematicStructureDefinition previous = definitions.putIfAbsent(definition.id(), definition);
        if (previous != null) throw new IllegalArgumentException("Duplicate cinematic structure identifier: " + definition.id());
        for (NamespacedId structure : definition.structures()) {
            definitionsByStructure.computeIfAbsent(structure, ignored -> new ArrayList<>()).add(definition);
        }
        return this;
    }

    public synchronized List<CinematicStructureDefinition> definitions() { return List.copyOf(definitions.values()); }

    public List<CinematicStructure> detect(NamespacedId structureId, int minX, int minY, int minZ,
                                            int maxX, int maxY, int maxZ, Vec3 playerFocus,
                                            List<CinematicStructurePiece> pieces) {
        List<CinematicStructureDefinition> matching;
        synchronized (this) { matching = List.copyOf(definitionsByStructure.getOrDefault(structureId, List.of())); }
        List<CinematicStructure> result = new ArrayList<>();
        for (CinematicStructureDefinition definition : matching) {
            definition.detect(structureId, minX, minY, minZ, maxX, maxY, maxZ, playerFocus, pieces).ifPresent(result::add);
        }
        return List.copyOf(result);
    }

    public synchronized void freeze() { frozen = true; }
    public synchronized boolean frozen() { return frozen; }
    public static StructureRegistry createBuiltIns() {
        StructureRegistry registry = new StructureRegistry();
        BuiltInStructures.create().forEach(registry::register);
        return registry;
    }
    public static synchronized StructureRegistry active() {
        if (active == null) active = createBuiltIns();
        return active;
    }
}
