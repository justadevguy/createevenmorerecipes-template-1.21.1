package com.more_recipes.even_more_recipes.frontier.glassworks;

import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Glassworks and the Compressed Glassworks (see {@link GlassworksBlockEntity}): a casing turned by a shaft that
 * runs through two opposite sides ({@code axis}, like Create's encased shaft), with a glory hole on each of the other
 * two sides. Its heater sits below. Behaves like a Workshop machine block: an empty-handed click takes the output
 * buffer (or, when it is empty, the inputs) and items dropped onto it go in through its item handler.
 */
public class GlassworksBlock extends HorizontalAxisKineticBlock implements IBE<GlassworksBlockEntity> {

    private final boolean compressed;

    public GlassworksBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    /** The heater below may have changed its heat: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, GlassworksBlockEntity::requestHeatScan);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, machine -> {
            if (!takeAll(machine.outputInv, player))
                takeAll(machine.inputInv, player);
            machine.notifyUpdate();
        });
        return ItemInteractionResult.SUCCESS;
    }

    /** Moves an inventory into the player's; true if it held anything. */
    private static boolean takeAll(ItemStackHandler inv, Player player) {
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack inSlot = inv.getStackInSlot(slot);
            if (inSlot.isEmpty())
                continue;
            any = true;
            player.getInventory().placeItemBackInInventory(inSlot.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return any;
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        super.updateEntityAfterFallOn(level, entity);
        if (entity.level().isClientSide || !(entity instanceof ItemEntity item) || !item.isAlive())
            return;
        GlassworksBlockEntity machine = getBlockEntity(level, entity.blockPosition().below());
        if (machine == null)
            machine = getBlockEntity(level, entity.blockPosition());
        if (machine == null)
            return;
        ItemStack remainder = item.getItem().copy();
        for (int slot = 0; slot < machine.layout().inputSlots() && !remainder.isEmpty(); slot++)
            remainder = machine.itemHandler().insertItem(slot, remainder, false);
        if (remainder.isEmpty())
            item.discard();
        else if (remainder.getCount() < item.getItem().getCount())
            item.setItem(remainder);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<GlassworksBlockEntity> getBlockEntityClass() {
        return GlassworksBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GlassworksBlockEntity> getBlockEntityType() {
        return compressed ? Glassworks.COMPRESSED_GLASSWORKS.type().get() : Glassworks.GLASSWORKS.type().get();
    }
}
