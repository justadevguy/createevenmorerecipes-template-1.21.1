package com.more_recipes.even_more_recipes.frontier.bench;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Brass Crafting Bench (see {@link BrassCraftingBenchBlockEntity}): a kinetic block turned by a shaft from below,
 * like the Millstone. A click opens its menu; a redstone signal pauses it; a comparator reads the output buffer.
 */
public class BrassCraftingBenchBlock extends KineticBlock implements IBE<BrassCraftingBenchBlockEntity> {

    public BrassCraftingBenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof BrassCraftingBenchBlockEntity bench)
            player.openMenu(bench, pos);
        return InteractionResult.CONSUME;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, BrassCraftingBenchBlockEntity::updatePowered);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(BrassCraftingBenchBlockEntity::comparatorSignal).orElse(0);
    }

    @Override
    public Class<BrassCraftingBenchBlockEntity> getBlockEntityClass() {
        return BrassCraftingBenchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BrassCraftingBenchBlockEntity> getBlockEntityType() {
        return CraftingBenches.BENCH_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
