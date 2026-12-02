package com.more_recipes.even_more_recipes.fan_extension;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Encased Fan Extension.
 *
 * FACING points at the fan it boosts. The shaft input is on the opposite face (the back),
 * so rotation goes in the back and the front sits flat against the side of an Encased Fan.
 */
public class FanExtensionBlock extends DirectionalKineticBlock implements IBE<FanExtensionBlockEntity> {

    public FanExtensionBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        if (!sneaking) {
            LevelReader level = context.getLevel();
            BlockPos pos = context.getClickedPos();

            // Prefer the fan that was clicked on, then any other fan touching this spot.
            Direction towardsClicked = context.getClickedFace().getOpposite();
            if (isFanSideTowards(level, pos, towardsClicked))
                return defaultBlockState().setValue(FACING, towardsClicked);
            for (Direction direction : Direction.values())
                if (isFanSideTowards(level, pos, direction))
                    return defaultBlockState().setValue(FACING, direction);
        }
        // No fan nearby (or sneaking): use Create's normal directional placement,
        // which turns the shaft towards any neighbouring shaft.
        return super.getStateForPlacement(context);
    }

    /**
     * True if the block next to {@code pos} in {@code towards} is an Encased Fan and we would be
     * touching one of its sides (not its front, where air comes out, or its back, where its shaft is).
     */
    public static boolean isFanSideTowards(LevelReader level, BlockPos pos, Direction towards) {
        BlockState neighbour = level.getBlockState(pos.relative(towards));
        return neighbour.getBlock() instanceof EncasedFanBlock
            && neighbour.getValue(EncasedFanBlock.FACING).getAxis() != towards.getAxis();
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
    public Class<FanExtensionBlockEntity> getBlockEntityClass() {
        return FanExtensionBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FanExtensionBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.FAN_EXTENSION_BE.get();
    }
}
