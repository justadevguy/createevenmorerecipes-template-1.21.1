package com.more_recipes.even_more_recipes.culinary.spices;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** The Spice Rack's nine slots: they hold only items of {@code #createevenmorerecipes:culinary_spices}. Pipes, hoppers and chutes reach them from every side. */
public class SpiceRackBlockEntity extends BlockEntity {

    public static final int SLOTS = 9;

    private final ItemStackHandler inv;

    public SpiceRackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, SLOTS);
    }

    /** The slot count is a parameter so the Large Spice Rack (Culinary II) can reuse this class. */
    protected SpiceRackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        inv = new ItemStackHandler(slots) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
                if (level != null)
                    level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is(Spices.SPICES);
            }
        };
    }

    public IItemHandler handler() {
        return inv;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", inv.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inv.deserializeNBT(registries, tag.getCompound("Items"));
    }
}
