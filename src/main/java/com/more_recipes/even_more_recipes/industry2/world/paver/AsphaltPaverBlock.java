package com.more_recipes.even_more_recipes.industry2.world.paver;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The Asphalt Paver: a shaft runs through its sides, it lays Asphalt in front of it (see {@link AsphaltPaverBlockEntity}). */
public class AsphaltPaverBlock extends HorizontalKineticBlock implements IBE<AsphaltPaverBlockEntity> {

    public AsphaltPaverBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getClockWise().getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    /** Asphalt in hand goes into the buffer; an empty hand takes it back. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!stack.is(AsphaltPavers.ASPHALT_ITEM.get()))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> {
                ItemStack left = stack;
                for (int slot = 0; slot < be.inventory.getSlots() && !left.isEmpty(); slot++)
                    left = be.inventory.insertItem(slot, left, false);
                if (left.getCount() != stack.getCount() && !player.isCreative())
                    stack.setCount(left.getCount());
            });
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<AsphaltPaverBlockEntity> getBlockEntityClass() {
        return AsphaltPaverBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AsphaltPaverBlockEntity> getBlockEntityType() {
        return AsphaltPavers.ASPHALT_PAVER_BE.get();
    }
}
