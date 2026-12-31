package com.more_recipes.even_more_recipes.util.tower;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * A connected item store: every block keeps its own slots (as Create's Item Vault does) and every block hands out all of them,
 * so splitting loses nothing and breaking a block drops only what that block held.
 */
public class ItemTowerBlockEntity extends TowerBlockEntity implements IMultiBlockEntityContainer.Inventory {

    private final ItemStackHandler own;
    private IItemHandler combined;

    public ItemTowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        own = new ItemStackHandler(spec().perBlock()) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return spec().acceptsItem(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                contentsChanged();
            }
        };
    }

    public ItemStackHandler ownSlots() {
        return own;
    }

    /** All slots of the structure, from any block of it. */
    public IItemHandler itemHandler() {
        return getControllerBE() instanceof ItemTowerBlockEntity ctrl ? ctrl.allSlots() : own;
    }

    private IItemHandler allSlots() {
        if (combined == null)
            combined = new CombinedInvWrapper(parts(ItemTowerBlockEntity.class).stream()
                .map(ItemTowerBlockEntity::ownSlots).toArray(IItemHandlerModifiable[]::new));
        return combined;
    }

    @Override
    protected void onShapeChanged() {
        combined = null;
    }

    @Override
    public boolean hasInventory() {
        return true;
    }

    @Override
    public float fillRatio() {
        IItemHandler all = allSlots();
        float filled = 0;
        for (int slot = 0; slot < all.getSlots(); slot++) {
            ItemStack stack = all.getStackInSlot(slot);
            if (!stack.isEmpty())
                filled += (float) stack.getCount() / Math.min(all.getSlotLimit(slot), stack.getMaxStackSize());
        }
        return all.getSlots() == 0 ? 0 : filled / all.getSlots();
    }

    @Override
    public ItemInteractionResult click(ItemStack stack, Player player, InteractionHand hand) {
        if (stack.isEmpty() || !spec().acceptsItem(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            player.setItemInHand(hand, ItemHandlerHelper.insertItemStacked(itemHandler(), stack.copy(), false));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void dropOwnContents() {
        for (int slot = 0; slot < own.getSlots(); slot++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), own.getStackInSlot(slot));
            own.setStackInSlot(slot, ItemStack.EMPTY);
        }
    }

    @Override
    protected void addContents(List<Component> tooltip) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.tower.items",
            Math.round(fillRatio() * 100), allSlots().getSlots()).withStyle(ChatFormatting.GOLD)));
    }

    @Override
    protected void writeContents(CompoundTag compound, HolderLookup.Provider registries) {
        compound.put("Items", own.serializeNBT(registries));
    }

    @Override
    protected void readContents(CompoundTag compound, HolderLookup.Provider registries) {
        own.deserializeNBT(registries, compound.getCompound("Items"));
        combined = null;
    }
}
