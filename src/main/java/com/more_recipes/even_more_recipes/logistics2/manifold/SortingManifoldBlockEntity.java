package com.more_recipes.even_more_recipes.logistics2.manifold;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.SidedFilteringBehaviour;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The manifold holds nothing: its item handler passes each insertion straight on to the inventory next to one of its
 * sides, so there is no buffer to clog and no tick to pay for. The face an item came in through is never an output.
 * <ol>
 * <li>A side with a filter that matches takes the item (first matching side with room, so two sides with the same
 * filter share the load by order);</li>
 * <li>an item that no side's filter matches goes to a side with no filter (the overflow);</li>
 * <li>an item that is refused (every side that could take it is full) is handed back, and whatever fed it waits. An item
 * that has a matching side never spills into the overflow.</li>
 * </ol>
 */
public class SortingManifoldBlockEntity extends SmartBlockEntity {

    /** Manifolds feeding manifolds: stop a ring from recursing forever. */
    private static final int MAX_DEPTH = 6;
    private static int depth;

    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private SidedFilteringBehaviour filtering;

    private final IItemHandler[] handlers = new IItemHandler[7];

    public SortingManifoldBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<SortingManifoldBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.handlerFor(side));
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new SidedFilteringBehaviour(this, new FaceSlot(), this::makeFilter, side -> true);
        behaviours.add(filtering);
    }

    private FilteringBehaviour makeFilter(Direction side, FilteringBehaviour filter) {
        filter.setLabel(Component.translatable("createevenmorerecipes.sorting_manifold.filter"));
        return filter;
    }

    private IItemHandler handlerFor(@Nullable Direction side) {
        int index = side == null ? 6 : side.get3DDataValue();
        IItemHandler handler = handlers[index];
        if (handler == null)
            handler = handlers[index] = new Intake(side);
        return handler;
    }

    /** Offers the stack to the output sides; returns what is left. */
    private ItemStack route(ItemStack stack, @Nullable Direction from, boolean simulate) {
        if (level == null || level.isClientSide || filtering == null || stack.isEmpty() || depth >= MAX_DEPTH)
            return stack;
        depth++;
        try {
            ItemStack rest = stack;
            for (Direction side : Direction.values()) {
                FilteringBehaviour filter = filtering.get(side);
                if (side == from || filter == null || filter.getFilter().isEmpty() || !filter.test(rest))
                    continue;
                rest = push(side, rest, simulate);
                if (rest.isEmpty())
                    return ItemStack.EMPTY;
            }
            // Overflow: only for an item no filter matches, so a full output blocks its items instead of spilling them
            // where they don't belong.
            if (!anyFilterMatches(stack, from)) {
                for (Direction side : Direction.values()) {
                    FilteringBehaviour filter = filtering.get(side);
                    if (side == from || filter == null || !filter.getFilter().isEmpty())
                        continue;
                    rest = push(side, rest, simulate);
                    if (rest.isEmpty())
                        return ItemStack.EMPTY;
                }
            }
            return rest;
        } finally {
            depth--;
        }
    }

    private boolean anyFilterMatches(ItemStack stack, @Nullable Direction from) {
        for (Direction side : Direction.values()) {
            FilteringBehaviour filter = filtering.get(side);
            if (side != from && filter != null && !filter.getFilter().isEmpty() && filter.test(stack))
                return true;
        }
        return false;
    }

    private ItemStack push(Direction side, ItemStack stack, boolean simulate) {
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(side), side.getOpposite());
        return target == null ? stack : ItemHandlerHelper.insertItemStacked(target, stack, simulate);
    }

    /** One slot that is always empty and accepts whatever an output side will take. */
    private final class Intake implements IItemHandler {

        private final @Nullable Direction from;

        Intake(@Nullable Direction from) {
            this.from = from;
        }

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return route(stack, from, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    }

    /** A filter slot in the middle of each face. */
    private static class FaceSlot extends ValueBoxTransform.Sided {

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 8, 15.5f);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return true;
        }
    }
}
