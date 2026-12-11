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

public class ChalkCrateBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    private final ItemStackHandler inv = new ItemStackHandler(27) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public ChalkCrateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler inv() {
        return inv;
    }

    public ItemStack insert(ItemStack stack) {
        for (int i = 0; i < inv.getSlots(); i++) {
            stack = inv.insertItem(i, stack, false);
            if (stack.isEmpty()) break;
        }
        return stack;
    }

    public ItemStack extractAny() {
        for (int i = inv.getSlots() - 1; i >= 0; i--) {
            ItemStack s = inv.extractItem(i, 64, false);
            if (!s.isEmpty()) return s;
        }
        return ItemStack.EMPTY;
    }

    public void dropAll(Level level, BlockPos pos) {
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (!s.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", inv.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Items")) inv.deserializeNBT(registries, tag.getCompound("Items"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        int used = 0;
        for (int i = 0; i < inv.getSlots(); i++) {
            if (!inv.getStackInSlot(i).isEmpty()) used++;
        }
        tooltip.add(Component.literal("    ").append(
            Component.translatable("createevenmorerecipes.homestead.crate.slots", used, inv.getSlots())
                .withStyle(ChatFormatting.GOLD)));
        return true;
    }
}
