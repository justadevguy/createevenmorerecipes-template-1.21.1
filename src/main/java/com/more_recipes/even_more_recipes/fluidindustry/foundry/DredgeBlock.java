package com.more_recipes.even_more_recipes.fluidindustry.foundry;

import com.more_recipes.even_more_recipes.util.ItemStackLists;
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

/** The Bucket Dredge (and Compressed): a shaft runs through along the facing; empty-hand right-click takes the items. */
public class DredgeBlock extends HorizontalKineticBlock implements IBE<DredgeBlockEntity> {

    private final boolean compressed;

    public DredgeBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        DredgeBlockEntity be = getBlockEntity(level, pos);
        if (be == null)
            return InteractionResult.PASS;
        if (!level.isClientSide)
            ItemStackLists.takeAll(be.items, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<DredgeBlockEntity> getBlockEntityClass() {
        return DredgeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DredgeBlockEntity> getBlockEntityType() {
        return (compressed ? BronzeFoundry.COMPRESSED_BUCKET_DREDGE : BronzeFoundry.BUCKET_DREDGE).type().get();
    }
}
