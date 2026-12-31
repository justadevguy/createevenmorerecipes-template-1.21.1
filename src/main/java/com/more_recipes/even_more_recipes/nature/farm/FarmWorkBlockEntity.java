package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;
import java.util.function.BiPredicate;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** The one block entity of every table-made farm machine: its {@link FarmWork} says what a pass does. */
public class FarmWorkBlockEntity extends CropAreaBlockEntity {

    private final FarmWork work;
    private final IItemHandler outside;

    public FarmWorkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed, FarmWork work) {
        super(type, pos, state, compressed);
        this.work = work;
        this.outside = outside(restricted(inventory, true, true));
    }

    /** Automation fills in seeds or feed and takes out products, never the seeds or feed again. */
    private IItemHandler outside(IItemHandler all) {
        return new IItemHandler() {
            @Override
            public int getSlots() {
                return all.getSlots();
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return all.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return all.insertItem(slot, stack, simulate);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return work.takes(all.getStackInSlot(slot)) ? ItemStack.EMPTY : all.extractItem(slot, amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return all.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return all.isItemValid(slot, stack);
            }
        };
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        // the work is not set yet while the inventory is built
        return work != null && work.takes(stack);
    }

    @Override
    public IItemHandler handler() {
        return outside;
    }

    @Override
    public boolean isAnimalMachine() {
        return work.animals();
    }

    @Override
    protected void pass(ServerLevel level, int radius, int actions) {
        work.pass(this, level, radius, actions);
    }

    ItemStackHandler inventory() {
        return inventory;
    }

    int slotOf(net.minecraft.world.item.Item item) {
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            if (inventory.getStackInSlot(slot).is(item))
                return slot;
        return -1;
    }

    /** Whether all of these find room together. */
    boolean fits(List<ItemStack> stacks) {
        ItemStackHandler copy = new ItemStackHandler(inventory.getSlots());
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            copy.setStackInSlot(slot, inventory.getStackInSlot(slot).copy());
        for (ItemStack stack : stacks)
            if (!insert(copy, stack).isEmpty())
                return false;
        return true;
    }

    void store(ItemStack stack) {
        ItemStack rest = insert(inventory, stack);
        if (!rest.isEmpty() && level != null)
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                worldPosition.getZ() + 0.5, rest);
    }

    /** Products go past {@code acceptsItem}, which is only about what comes from outside. */
    private static ItemStack insert(ItemStackHandler handler, ItemStack stack) {
        ItemStack rest = stack.copy();
        for (int pass = 0; pass < 2; pass++)
            for (int slot = 0; slot < handler.getSlots() && !rest.isEmpty(); slot++) {
                ItemStack held = handler.getStackInSlot(slot);
                if (pass == 0 && !held.isEmpty() && ItemStack.isSameItemSameComponents(held, rest)) {
                    int moved = Math.min(held.getMaxStackSize() - held.getCount(), rest.getCount());
                    handler.setStackInSlot(slot, held.copyWithCount(held.getCount() + moved));
                    rest.shrink(moved);
                } else if (pass == 1 && held.isEmpty()) {
                    handler.setStackInSlot(slot, rest.copy());
                    rest = ItemStack.EMPTY;
                }
            }
        return rest;
    }

    /** Runs {@code action} on loaded blocks of the area, from {@code top} down to {@code bottom}, until it did {@code actions}. */
    void eachBlock(ServerLevel server, int radius, int actions, int bottom, int top, BiPredicate<BlockPos, BlockState> action) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int done = 0;
        for (int dy = top; dy >= bottom && done < actions; dy--)
            for (int dx = -radius; dx <= radius && done < actions; dx++)
                for (int dz = -radius; dz <= radius && done < actions; dz++) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (server.isLoaded(pos) && action.test(pos.immutable(), server.getBlockState(pos)))
                        done++;
                }
    }

    /** Takes a plant's drops and leaves {@code after} (null: air). False when the drops would not fit. */
    boolean reap(ServerLevel server, BlockPos pos, BlockState state, BlockState after) {
        List<ItemStack> drops = state.getDrops(new LootParams.Builder(server)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
            .withParameter(LootContextParams.TOOL, new ItemStack(Items.IRON_HOE))
            .withOptionalParameter(LootContextParams.BLOCK_ENTITY, null));
        if (!fits(drops))
            return false;
        drops.forEach(this::store);
        if (after == null)
            server.removeBlock(pos, false);
        else
            server.setBlock(pos, after, 3);
        return true;
    }
}
