package com.more_recipes.even_more_recipes.bitsbobs.storage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** The Parts Hopper's five slots and its transfer cycle: every {@value #PERIOD} ticks up to {@value #BATCH} items move out, then in. */
public class PartsHopperBlockEntity extends BlockEntity {

    public static final int SLOTS = 5;
    public static final int PERIOD = 8;
    public static final int BATCH = 8;

    private final BitsStorage.PartsHandler inv = new BitsStorage.PartsHandler(SLOTS, this::setChanged);
    private int cooldown;

    public PartsHopperBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler handler() {
        return inv;
    }

    void serverTick(Level level, BlockState state) {
        if (!state.getValue(PartsHopperBlock.ENABLED))
            return;
        if (--cooldown > 0)
            return;
        cooldown = PERIOD;
        Direction facing = state.getValue(PartsHopperBlock.FACING);
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
        if (target != null)
            move(inv, target);
        IItemHandler above = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.above(), Direction.DOWN);
        if (above != null)
            move(above, inv);
    }

    /** Moves up to a batch of items; the source's slots are tried in order, an item only goes where the target takes it. */
    private static void move(IItemHandler from, IItemHandler to) {
        int left = BATCH;
        for (int slot = 0; slot < from.getSlots() && left > 0; slot++) {
            ItemStack peek = from.extractItem(slot, left, true);
            if (peek.isEmpty())
                continue;
            ItemStack rest = ItemHandlerHelper.insertItem(to, peek, true);
            int moved = peek.getCount() - rest.getCount();
            if (moved <= 0)
                continue;
            ItemStack taken = from.extractItem(slot, moved, false);
            ItemStack leftover = ItemHandlerHelper.insertItem(to, taken, false);
            left -= taken.getCount() - leftover.getCount();
            if (!leftover.isEmpty())
                ItemHandlerHelper.insertItem(from, leftover, false);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", inv.serializeNBT(registries));
        tag.putInt("Cooldown", cooldown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inv.deserializeNBT(registries, tag.getCompound("Items"));
        cooldown = tag.getInt("Cooldown");
    }
}
