package com.more_recipes.even_more_recipes.culinary.mithai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** The serving bowl's four slots, one jamun each ({@code #createevenmorerecipes:gulab_jamuns}). Pipes and hoppers reach them. */
public class JamunBowlBlockEntity extends BlockEntity {

    public static final int SLOTS = 4;

    private final ItemStackHandler inv = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level == null || level.isClientSide)
                return;
            BlockState state = getBlockState();
            int count = count();
            if (state.getValue(JamunBowlBlock.FILL) != count)
                level.setBlock(worldPosition, state.setValue(JamunBowlBlock.FILL, count), Block.UPDATE_ALL);
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Mithai.JAMUNS);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    public JamunBowlBlockEntity(BlockPos pos, BlockState state) {
        super(Mithai.BOWL_BE.get(), pos, state);
    }

    public IItemHandler handler() {
        return inv;
    }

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
