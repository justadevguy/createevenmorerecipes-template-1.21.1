package com.more_recipes.even_more_recipes.fluids.fermentation;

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
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Fermentation Vat: a banded barrel. A bucket or tank item fills the input tanks or takes the output fluid; a held
 * recipe item goes into the four input slots; an empty hand takes the output items (or, with none, the inputs back).
 * Everything else goes through the capabilities (pipes, hoppers, arms).
 */
public class FermentationVatBlock extends Block implements IBE<FermentationVatBlockEntity> {

    private final boolean compressed;

    public FermentationVatBlock(Properties properties) {
        this(properties, false);
    }

    public FermentationVatBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty()) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, vat -> {
                if (!takeAll(vat.outputInv, player))
                    takeAll(vat.inputInv, player);
            });
            return ItemInteractionResult.SUCCESS;
        }
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        if (!getBlockEntityOptional(level, pos).map(vat -> vat.acceptsItem(stack)).orElse(false))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        withBlockEntityDo(level, pos, vat -> {
            ItemStack rest = ItemHandlerHelper.insertItemStacked(vat.inputInv, stack.copy(), false);
            if (!player.isCreative())
                player.setItemInHand(hand, rest);
        });
        return ItemInteractionResult.SUCCESS;
    }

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
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** The output fluid tank's fill level, 0 to 15. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(FermentationVatBlockEntity::comparatorSignal).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<FermentationVatBlockEntity> getBlockEntityClass() {
        return FermentationVatBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FermentationVatBlockEntity> getBlockEntityType() {
        return compressed ? FermentationVats.COMPRESSED_VAT.type().get() : FermentationVats.VAT.type().get();
    }
}
