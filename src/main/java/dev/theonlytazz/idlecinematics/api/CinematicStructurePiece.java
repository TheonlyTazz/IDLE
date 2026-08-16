package dev.theonlytazz.idlecinematics.api;

import net.minecraft.world.phys.Vec3;

/** Server-supplied generated-piece bounds. Orientation is a horizontal direction value, or -1 when absent. */
public record CinematicStructurePiece(int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
                                      int orientation) {
    public CinematicStructurePiece {
        if (minX > maxX || minY > maxY || minZ > maxZ) throw new IllegalArgumentException("Invalid structure piece bounds");
        if (orientation < -1 || orientation > 3) throw new IllegalArgumentException("Invalid structure piece orientation");
    }
    public Vec3 center() {
        return new Vec3((minX + maxX + 1) * 0.5, (minY + maxY + 1) * 0.5, (minZ + maxZ + 1) * 0.5);
    }
}
