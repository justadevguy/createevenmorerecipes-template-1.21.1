package com.more_recipes.even_more_recipes.culinary.bakery;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** The Cupcake Tower's 12 slots, one cupcake each: only items of {@code #createevenmorerecipes:cupcakes}. Pipes, hoppers and chutes reach them from every side. */
public class CupcakeTowerBlockEntity extends BlockEntity {

    public static final int SLOTS = 12;

    private final ItemStackHandler inv = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level == null || level.isClientSide)
                return;
            int fill = CupcakeTowerBlock.fillOf(count());
            BlockState state = getBlockState();
            if (state.getValue(CupcakeTowerBlock.FILL) != fill)
                level.setBlock(worldPosition, state.setValue(CupcakeTowerBlock.FILL, fill), Block.UPDATE_ALL);
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(BakeryShowpieces.CUPCAKES);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    public CupcakeTowerBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler handler() {
        return inv;
    }

    /** How many cupcakes the tower holds. */
    public int count() {
        int n = 0;
        for (int i = 0; i < SLOTS; i++)
            if (!inv.getStackInSlot(i).isEmpty())
                n++;
        return n;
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
