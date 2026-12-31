package com.more_recipes.even_more_recipes.travel.launch;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Column height is |RPM| / 8 blocks (16 at most), cut short by a full block. */
public class UpdraftVentBlockEntity extends KineticBlockEntity {

    public static final int MAX_HEIGHT = 16;
    public static final float RPM_PER_BLOCK = 8;
    private static final double LIFT = 0.45;

    private int clear;

    public UpdraftVentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    private int height() {
        if (isOverStressed())
            return 0;
        return Math.min(clear, (int) (Math.abs(getSpeed()) / RPM_PER_BLOCK));
    }

    @Override
    public void initialize() {
        super.initialize();
        scan();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        scan();
    }

    private void scan() {
        int found = 0;
        while (found < MAX_HEIGHT) {
            BlockPos pos = worldPosition.above(found + 1);
            if (level.getBlockState(pos).isCollisionShapeFullBlock(level, pos))
                break;
            found++;
        }
        clear = found;
    }

    @Override
    public void tick() {
        super.tick();
        int height = height();
        if (height <= 0)
            return;
        double top = worldPosition.getY() + 1 + height;
        AABB column = new AABB(worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(),
            worldPosition.getX() + 1, top, worldPosition.getZ() + 1);
        // The lift must push every tick, so this cannot be throttled; one column, only while powered.
        for (Entity entity : level.getEntitiesOfClass(Entity.class, column, // perf-ok
                e -> (e instanceof LivingEntity || e instanceof ItemEntity) && !e.isPassenger() && !e.isSpectator())) {
            entity.resetFallDistance();
            // A player's movement is decided by their own client.
            if (!entity.isControlledByLocalInstance())
                continue;
            Vec3 v = entity.getDeltaMovement();
            double y;
            if (entity.isShiftKeyDown())
                y = Math.max(v.y, -0.15);
            else if (entity.getY() > top - 1)
                y = 0.08;
            else
                y = Math.min(LIFT, Math.max(v.y, 0) + 0.12);
            entity.setDeltaMovement(v.x, y, v.z);
        }
    }
}
