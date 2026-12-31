package com.more_recipes.even_more_recipes.ironworks.scrap;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class SalvageBenchBlockEntity extends SmartBlockEntity {

    public static final int PROCESS_TICKS = 30;
    private static final ResourceLocation OFFCUTS_ID = ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "cast_iron_offcuts");

    private final ItemStackHandler inv;
    private int progress;

    public SalvageBenchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.inv = new ItemStackHandler(2) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot == 0 && isSalvageable(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                notifyUpdate();
            }
        };
    }

    public static boolean isSalvageable(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return stack.isDamaged() || (path.contains("cast_iron") && !path.contains("offcuts"));
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        ItemStack in = inv.getStackInSlot(0);
        if (in.isEmpty() || !isSalvageable(in)) {
            progress = 0;
            return;
        }
        Item offcuts = BuiltInRegistries.ITEM.get(OFFCUTS_ID); // perf-ok: one hash lookup, only while a salvageable item is in the slot
        if (offcuts == Items.AIR) {
            return;
        }
        ItemStack out = inv.getStackInSlot(1);
        if (!out.isEmpty() && (!out.is(offcuts) || out.getCount() >= out.getMaxStackSize())) {
            return;
        }
        progress++;
        if (progress >= PROCESS_TICKS) {
            progress = 0;
            in.shrink(1);
            inv.setStackInSlot(0, in);
            if (out.isEmpty()) {
                inv.setStackInSlot(1, new ItemStack(offcuts, 1));
            } else {
                out.grow(1);
                inv.setStackInSlot(1, out);
            }
            notifyUpdate();
        }
    }

    public boolean tryInsert(ItemStack stack) {
        if (!isSalvageable(stack)) {
            return false;
        }
        ItemStack rem = inv.insertItem(0, stack.copyWithCount(1), false);
        if (rem.isEmpty()) {
            stack.shrink(1);
            return true;
        }
        return false;
    }

    public ItemStack extractOutput() {
        return inv.extractItem(1, 64, false);
    }

    public IItemHandler itemHandler() {
        return inv;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null) {
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (!s.isEmpty()) {
                    Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), s);
                }
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inv", inv.serializeNBT(registries));
        tag.putInt("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inv.deserializeNBT(registries, tag.getCompound("Inv"));
        progress = tag.getInt("Progress");
    }
}
