package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * A Floor Grabber: a Load-only station whose "inventory" is the items lying in the area under it (3 x 3 blocks,
 * {@link Trolleys#GRABBER_DEPTH} blocks down). Nothing is scanned unless a trolley is offered or waits here.
 */
public class FloorGrabberBlockEntity extends LoadingStationBlockEntity {

    public FloorGrabberBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int stacksPerRound() {
        return Trolleys.GRABBER_STACKS;
    }

    @Override
    protected IItemHandler inventory() {
        double half = Trolleys.GRABBER_DEPTH / 2.0;
        Vec3 centre = SableCompat.toGlobal(level, worldPosition, Vec3.atCenterOf(worldPosition).subtract(0, 0.5 + half, 0));
        AABB box = new AABB(centre, centre).inflate(1.5, half, 1.5);
        return new Floor(level.getEntitiesOfClass(ItemEntity.class, box, e -> e.isAlive() && !e.getItem().isEmpty()));
    }

    /** The item entities as a take-only item handler, one slot each. */
    private record Floor(List<ItemEntity> items) implements IItemHandler {
        @Override
        public int getSlots() {
            return items.size();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            ItemEntity entity = items.get(slot);
            return entity.isAlive() ? entity.getItem() : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            ItemStack stack = getStackInSlot(slot);
            if (stack.isEmpty() || amount <= 0)
                return ItemStack.EMPTY;
            int count = Math.min(amount, stack.getCount());
            ItemStack out = stack.copyWithCount(count);
            if (!simulate) {
                ItemStack rest = stack.copyWithCount(stack.getCount() - count);
                if (rest.isEmpty())
                    items.get(slot).discard();
                else
                    items.get(slot).setItem(rest);
            }
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }
}
