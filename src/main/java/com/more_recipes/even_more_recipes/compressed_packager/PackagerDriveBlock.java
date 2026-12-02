package com.more_recipes.even_more_recipes.compressed_packager;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Packager Drive. FACING points at the Compressed Packager it drives; the shaft input is on the opposite face.
 */
public class PackagerDriveBlock extends DirectionalKineticBlock implements IBE<PackagerDriveBlockEntity> {

    /** Stress impact in SU per RPM. */
    public static final double STRESS_IMPACT = 8;

    public PackagerDriveBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        if (!sneaking) {
            LevelReader level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            // Prefer the packager that was clicked on, then any other one touching this spot.
            Direction towardsClicked = context.getClickedFace().getOpposite();
            if (isPackagerTowards(level, pos, towardsClicked))
                return defaultBlockState().setValue(FACING, towardsClicked);
            for (Direction direction : Direction.values())
                if (isPackagerTowards(level, pos, direction))
                    return defaultBlockState().setValue(FACING, direction);
        }
        // No packager nearby (or sneaking): Create's directional placement, which lines up with neighbouring shafts.
        return super.getStateForPlacement(context);
    }

    private static boolean isPackagerTowards(LevelReader level, BlockPos pos, Direction towards) {
        return level.getBlockState(pos.relative(towards)).getBlock() instanceof CompressedPackagerBlock;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public Class<PackagerDriveBlockEntity> getBlockEntityClass() {
        return PackagerDriveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PackagerDriveBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.PACKAGER_DRIVE_BE.get();
    }
}
