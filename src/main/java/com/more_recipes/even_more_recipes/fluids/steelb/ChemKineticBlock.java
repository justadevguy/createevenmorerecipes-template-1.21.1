package com.more_recipes.even_more_recipes.fluids.steelb;

import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Block of a kinetic chemistry machine: a shaft on the TOP face (the heat comes from below), a click inserts the
 * catalyst or takes the output (see {@link ChemInteraction}).
 */
public class ChemKineticBlock<BE extends ChemKineticBlockEntity> extends KineticBlock implements IBE<BE> {

    private final Class<BE> beClass;
    private final Supplier<BlockEntityType<? extends BE>> beType;

    public ChemKineticBlock(Properties properties, Class<BE> beClass, Supplier<BlockEntityType<? extends BE>> beType) {
        super(properties);
        this.beClass = beClass;
        this.beType = beType;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemInteractionResult[] result = {ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION};
        withBlockEntityDo(level, pos, machine -> result[0] = ChemInteraction.use(machine.core(), stack, player));
        return result[0];
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return useItemOn(ItemStack.EMPTY, state, level, pos, player, InteractionHand.MAIN_HAND, hit).result();
    }

    /** The burner below may have changed its heat. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, ChemKineticBlockEntity::requestHeatScan);
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return beClass;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return beType.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
