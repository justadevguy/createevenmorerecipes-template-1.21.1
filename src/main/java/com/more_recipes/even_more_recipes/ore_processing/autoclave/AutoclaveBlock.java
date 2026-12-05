package com.more_recipes.even_more_recipes.ore_processing.autoclave;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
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
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Autoclave and Compressed Autoclave. Powered by a shaft from the top, because the Blaze Burner that heats it sits
 * below. An empty-handed click takes everything in the item output buffer.
 */
public class AutoclaveBlock extends KineticBlock implements IBE<AutoclaveBlockEntity> {

    private final boolean compressed;

    public AutoclaveBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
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
        if (!stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, autoclave -> {
            ItemStackHandler inv = autoclave.outputInv;
            for (int slot = 0; slot < inv.getSlots(); slot++) {
                ItemStack inSlot = inv.getStackInSlot(slot);
                if (inSlot.isEmpty())
                    continue;
                player.getInventory().placeItemBackInInventory(inSlot.copy());
                inv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        });
        return ItemInteractionResult.SUCCESS;
    }

    /** The burner below may have changed its heat: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, AutoclaveBlockEntity::requestHeatScan);
    }

    @Override
    public Class<AutoclaveBlockEntity> getBlockEntityClass() {
        return AutoclaveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AutoclaveBlockEntity> getBlockEntityType() {
        return compressed ? Autoclaves.COMPRESSED_AUTOCLAVE_BE.get() : Autoclaves.AUTOCLAVE_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
