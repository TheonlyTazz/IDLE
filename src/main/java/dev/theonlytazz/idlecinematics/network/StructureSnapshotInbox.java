package dev.theonlytazz.idlecinematics.network;

import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.concurrent.atomic.AtomicReference;

/** Side-neutral handoff that keeps client classes out of dedicated-server payload registration. */
public final class StructureSnapshotInbox {
    private static final AtomicReference<StructureSnapshotPayload> LATEST = new AtomicReference<>();
    private StructureSnapshotInbox() {}
    public static void accept(StructureSnapshotPayload payload, IPayloadContext context) { LATEST.set(payload); }
    public static StructureSnapshotPayload poll() { return LATEST.getAndSet(null); }
    public static void clear() { LATEST.set(null); }
}
