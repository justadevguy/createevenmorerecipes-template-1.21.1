package com.more_recipes.even_more_recipes.fluids.settling;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Settling Tank: a passive bronze-banded tank that separates one fluid into two. An empty-handed click takes the
 * item in the output slot; everything else goes through the capabilities (pipes, arms, funnels).
 */
public class SettlingTankBlock extends Block implements IBE<SettlingTankBlockEntity>, IWrenchable {

    private final boolean compressed;

    public SettlingTankBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, tank -> {
            ItemStack inSlot = tank.outputInv.getStackInSlot(0);
            if (inSlot.isEmpty())
                return;
            player.getInventory().placeItemBackInInventory(inSlot.copy());
            tank.outputInv.setStackInSlot(0, ItemStack.EMPTY);
        });
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<SettlingTankBlockEntity> getBlockEntityClass() {
        return SettlingTankBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SettlingTankBlockEntity> getBlockEntityType() {
        return Settling.TANK.type().get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
