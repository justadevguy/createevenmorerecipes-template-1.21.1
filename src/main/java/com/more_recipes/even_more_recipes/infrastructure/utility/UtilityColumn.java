package com.more_recipes.even_more_recipes.infrastructure.utility;

import java.util.List;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The column of air above a Steam Vent, also when the vent sits on a Sable sub-level (positions in its own frame). */
final class UtilityColumn {

    private UtilityColumn() {}

    private static boolean liftable(Entity entity) {
        if (entity.isSpectator() || entity.isShiftKeyDown() || entity.isPassenger())
            return false;
        return !(entity instanceof Player player && player.getAbilities().flying);
    }

    /** The 1-wide column of {@code height} blocks directly above the vent at {@code pos}. */
    static AABB columnAbove(BlockPos pos, int height) {
        return new AABB(pos.getX(), pos.getY() + 1, pos.getZ(), pos.getX() + 1, pos.getY() + 1 + height, pos.getZ() + 1);
    }

    /** Entities in the column; on a sub-level the query runs around the column's world position and filters in its frame. */
    static List<Entity> entitiesIn(Level level, BlockPos pos, int height) {
        AABB column = columnAbove(pos, height);
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(level, pos);
        if (subLevel == null)
            return level.getEntitiesOfClass(Entity.class, column, UtilityColumn::liftable);
        Vec3 center = subLevel.logicalPose().transformPosition(column.getCenter());
        AABB world = new AABB(center, center).inflate(height / 2.0 + 1.0);
        return level.getEntitiesOfClass(Entity.class, world, entity -> liftable(entity)
            && column.contains(subLevel.logicalPose().transformPositionInverse(entity.position())));
    }

    /** The vent's "up" in world space. */
    static Vec3 up(Level level, BlockPos pos) {
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(level, pos);
        return subLevel == null ? new Vec3(0, 1, 0) : subLevel.logicalPose().transformNormal(new Vec3(0, 1, 0));
    }
}
