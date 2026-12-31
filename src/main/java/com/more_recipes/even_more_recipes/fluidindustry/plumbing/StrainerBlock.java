package com.more_recipes.even_more_recipes.fluidindustry.plumbing;

import com.more_recipes.even_more_recipes.util.ItemStackLists;
import com.simibubi.create.content.kinetics.base.KineticBlock;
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

/** The Strainer (and Compressed): a shaft comes in from below; empty-hand right-click takes the items. */
public class StrainerBlock extends KineticBlock implements IBE<StrainerBlockEntity> {

    private final boolean compressed;

    public StrainerBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        StrainerBlockEntity be = getBlockEntity(level, pos);
        if (be == null)
            return InteractionResult.PASS;
        if (!level.isClientSide)
            ItemStackLists.takeAll(be.items, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<StrainerBlockEntity> getBlockEntityClass() {
        return StrainerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends StrainerBlockEntity> getBlockEntityType() {
        return (compressed ? BronzePlumbing.COMPRESSED_STRAINER : BronzePlumbing.STRAINER).type().get();
    }
}
