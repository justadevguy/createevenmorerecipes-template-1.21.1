package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Distance from the face to the first solid block ahead, up to {@value #RANGE} blocks. Never loads chunks. */
public class RangefinderBlockEntity extends PanelBlockEntity {

    public static final int RANGE = 64;

    public RangefinderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0);
    }

    protected int range() {
        return RANGE;
    }

    @Override
    protected Reading measure() {
        Direction facing = getBlockState().getValue(PanelBlock.FACING);
        int reach = 0;
        int range = range();
        while (reach < range && level.isLoaded(worldPosition.relative(facing, Math.min(range, reach + 8))))
            reach = Math.min(range, reach + 8);
        Vec3 step = Vec3.atLowerCornerOf(facing.getNormal());
        // The face of the plate is 3/16 in front of the block behind.
        Vec3 local = Vec3.atCenterOf(worldPosition).add(step.scale(-0.3));
        Vec3 from = SableCompat.toGlobal(level, worldPosition, local);
        Vec3 to = SableCompat.toGlobal(level, worldPosition, local.add(step.scale(reach + 0.3)));
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
            CollisionContext.empty()));
        if (hit.getType() == HitResult.Type.MISS)
            return new Reading(1f, "--", 0, false, false, List.of(line("range_none", reach)));
        double distance = Math.max(0, Math.sqrt(SableCompat.distanceSqr(level, from, hit.getLocation())) - 0.2);
        // Whole blocks of air between the face and what it sees.
        int blocks = (int) Math.round(distance);
        float share = Math.min(1f, (float) blocks / range);
        return new Reading(share, String.valueOf(blocks), range == RANGE ? Math.min(15, blocks) : Math.min(15, (blocks * 15 + range - 1) / range), false, false,
            List.of(line("range", blocks)));
    }
}
