package com.more_recipes.even_more_recipes.millworks.water.fountain;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Entity queries around a block, with the box given in the block's own frame (a Sable sub-level's plot when the block
 * is on one). One query on the enclosing global box, then each entity is tested in the block's frame
 * ({@link SableCompat#toFrameOf}). Without Sable this is a plain {@code getEntitiesOfClass}.
 */
public final class FountainSable {

    private FountainSable() {}

    public static <T extends Entity> List<T> entitiesIn(Level level, BlockPos anchor, AABB local, Class<T> type) {
        SubLevelAccess sub = SableCompanion.INSTANCE.getContaining(level, anchor);
        if (sub == null)
            return level.getEntitiesOfClass(type, local);
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            Vec3 g = sub.logicalPose().transformPosition(new Vec3((i & 1) == 0 ? local.minX : local.maxX,
                (i & 2) == 0 ? local.minY : local.maxY, (i & 4) == 0 ? local.minZ : local.maxZ));
            minX = Math.min(minX, g.x); minY = Math.min(minY, g.y); minZ = Math.min(minZ, g.z);
            maxX = Math.max(maxX, g.x); maxY = Math.max(maxY, g.y); maxZ = Math.max(maxZ, g.z);
        }
        return level.getEntitiesOfClass(type, new AABB(minX, minY, minZ, maxX, maxY, maxZ),
            e -> local.contains(SableCompat.toFrameOf(level, anchor, e.getBoundingBox().getCenter())));
    }

    /** A direction in the block's frame, as a global vector (a sub-level can be rotated). */
    public static Vec3 toGlobalNormal(Level level, BlockPos anchor, Vec3 local) {
        SubLevelAccess sub = SableCompanion.INSTANCE.getContaining(level, anchor);
        return sub == null ? local : sub.logicalPose().transformNormal(local);
    }

    /** A block-frame point as a global one (particles, distance checks start from here). */
    public static Vec3 toGlobal(Level level, BlockPos anchor, Vec3 local) {
        SubLevelAccess sub = SableCompanion.INSTANCE.getContaining(level, anchor);
        return sub == null ? local : sub.logicalPose().transformPosition(local);
    }
}
