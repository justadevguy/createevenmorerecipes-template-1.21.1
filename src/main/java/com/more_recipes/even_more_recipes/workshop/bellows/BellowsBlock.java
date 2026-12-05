package com.more_recipes.even_more_recipes.workshop.bellows;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Bellows. FACING is the block it blows into; the shaft input is on the opposite face (like the Packager Drive).
 * Placed against a furnace, a campfire, a Blaze Burner or a {@link BellowsTarget}, it turns to face it.
 */
public class BellowsBlock extends DirectionalKineticBlock implements IBE<BellowsBlockEntity> {

    public BellowsBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        if (!sneaking) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            // Prefer the block that was clicked on, then any other target touching this spot (sideways first).
            Direction towardsClicked = context.getClickedFace().getOpposite();
            if (isTarget(level, pos.relative(towardsClicked)))
                return defaultBlockState().setValue(FACING, towardsClicked);
            for (Direction direction : Direction.values())
                if (direction.getAxis().isHorizontal() && isTarget(level, pos.relative(direction)))
                    return defaultBlockState().setValue(FACING, direction);
        }
        // Otherwise Create's placement next to a shaft, else the nozzle faces away from the player (towards when sneaking).
        Direction preferred = getPreferredFacing(context);
        if (preferred != null && !sneaking)
            return defaultBlockState().setValue(FACING, preferred.getOpposite());
        Direction look = context.getNearestLookingDirection();
        return defaultBlockState().setValue(FACING, sneaking ? look.getOpposite() : look);
    }

    /** Whether there is something here a Bellows can blow into. */
    public static boolean isTarget(BlockGetter level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof AbstractFurnaceBlockEntity || be instanceof CampfireBlockEntity
            || be instanceof BlazeBurnerBlockEntity || be instanceof BellowsTarget;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public Class<BellowsBlockEntity> getBlockEntityClass() {
        return BellowsBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BellowsBlockEntity> getBlockEntityType() {
        return Bellows.BELLOWS.type().get();
    }
}
