package com.more_recipes.even_more_recipes.homestead.storage;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Single-item bulk storage (24 stacks = 1536 items).
 */
public class GrainBinBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int MAX_COUNT = 24 * 64;

    private final ItemStackHandler handler = new ItemStackHandler(1) {
        @Override
        public int getSlotLimit(int slot) {
            return MAX_COUNT;
        }

        @Override
        protected int getStackLimit(int slot, ItemStack stack) {
            return Math.min(MAX_COUNT, stack.getMaxStackSize() * 24);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public GrainBinBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler handler() {
        return handler;
    }

    public ItemStack extractStack(int max) {
        return handler.extractItem(0, max, false);
    }

    public void dropAll(Level level, BlockPos pos) {
        ItemStack stored = handler.getStackInSlot(0);
        while (!stored.isEmpty()) {
            int take = Math.min(stored.getMaxStackSize(), stored.getCount());
            ItemStack drop = stored.copyWithCount(take);
            stored.shrink(take);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), drop);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", handler.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Items")) handler.deserializeNBT(registries, tag.getCompound("Items"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        ItemStack s = handler.getStackInSlot(0);
        if (s.isEmpty()) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.homestead.bin.empty"))
                .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.literal("    ").append(s.getHoverName()).append(" x" + s.getCount())
                .withStyle(ChatFormatting.GOLD));
        }
        return true;
    }
}
