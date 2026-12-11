package com.more_recipes.even_more_recipes.revolution.steel;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Steel-tier Continuous Caster: pours molten Bronze, Cast Iron, or Steel into continuous ingots, sheets, or rods (1:1 90 mB).
 */
public class ContinuousCasterBlock extends HorizontalKineticBlock implements IBE<ContinuousCasterBlockEntity> {

    public ContinuousCasterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        withBlockEntityDo(level, pos, be -> be.extractToPlayer(player));
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<ContinuousCasterBlockEntity> getBlockEntityClass() {
        return ContinuousCasterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ContinuousCasterBlockEntity> getBlockEntityType() {
        return SteelManufacturing.CONTINUOUS_CASTER.type().get();
    }
}
