package com.more_recipes.even_more_recipes.compressed_drain;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.mixin.ItemDrainBlockEntityAccessor;
import com.more_recipes.even_more_recipes.util.ItemStackLists;
import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Create's item drain with a 16,000 mB tank that empties a whole stack per cycle. Create's drain only takes one
 * item at a time; this one takes as many as its tank has room for (and as many empty containers as fit in one
 * stack), so the rest of a stack waits on the belt or in the funnel.
 */
public class CompressedItemDrainBlockEntity extends ItemDrainBlockEntity implements CompressedMachine {

    public static final int CAPACITY = 16_000;

    // Set from addBehaviours, which runs inside the super constructor: no field initialiser, or it would be reset.
    private SmartFluidTankBehaviour drainTank;
    private final Map<Direction, CompressedItemDrainItemHandler> sideHandlers = new EnumMap<>(Direction.class);

    public CompressedItemDrainBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (Direction side : Iterate.horizontalDirections)
            sideHandlers.put(side, new CompressedItemDrainItemHandler(this, side));
    }

    public static <T extends CompressedItemDrainBlockEntity> void registerCapabilities(RegisterCapabilitiesEvent event,
                                                                                       BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type,
            (be, side) -> side != null && side.getAxis().isHorizontal() ? ((CompressedItemDrainBlockEntity) be).sideHandlers.get(side) : null);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type,
            (be, side) -> side != Direction.UP ? ((CompressedItemDrainBlockEntity) be).drainTank.getCapability() : null);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        for (int i = 0; i < behaviours.size(); i++) {
            BlockEntityBehaviour behaviour = behaviours.get(i);
            if (behaviour instanceof DirectBeltInputBehaviour)
                behaviours.set(i, new DirectBeltInputBehaviour(this).allowingBeltFunnels()
                    .setInsertionHandler(this::insertFromSide));
            else if (behaviour instanceof SmartFluidTankBehaviour tank)
                drainTank = tank;
        }
        drainTank.getPrimaryHandler().setCapacity(capacity());
    }

    /** Tank size in mB. Called from addBehaviours (inside the super constructor): it must not read any field. */
    protected int capacity() {
        return CAPACITY;
    }

    @Override
    public boolean isCompressed() {
        return true;
    }

    @Override
    public CompressionTier compressionTier() {
        return CompressionTier.COMPRESSED;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        compressionTier().addGoggleLine(tooltip);
        return true;
    }

    TransportedItemStack heldItem() {
        return ((ItemDrainBlockEntityAccessor) this).createevenmorerecipes$getHeldItem();
    }

    void clearHeldItem() {
        ((ItemDrainBlockEntityAccessor) this).createevenmorerecipes$setHeldItem(null);
    }

    /**
     * How many items of this stack the drain takes in one go: the whole stack for items it can't empty (they just
     * pass through, as in Create), otherwise as many as the tank has room for and the empty containers fit in one
     * stack. Always at least one, so a full tank still takes an item and waits, like Create's drain.
     */
    int acceptedCount(ItemStack stack) {
        if (stack.getCount() <= 1 || !GenericItemEmptying.canItemBeEmptied(level, stack))
            return stack.getCount();
        Pair<FluidStack, ItemStack> one = GenericItemEmptying.emptyItem(level, stack.copy(), true);
        int count = stack.getCount();
        ItemStack container = one.getSecond();
        if (!container.isEmpty())
            count = Math.min(count, container.getMaxStackSize());
        FluidStack fluid = one.getFirst();
        if (fluid.getAmount() > 0) {
            SmartFluidTank tank = drainTank.getPrimaryHandler();
            boolean fits = tank.isEmpty() || FluidStack.isSameFluidSameComponents(tank.getFluid(), fluid);
            count = Math.min(count, fits ? tank.getSpace() / fluid.getAmount() : 0);
        }
        return Math.max(1, count);
    }

    /** Create's side insertion (belts, chutes, items thrown on top), taking {@link #acceptedCount} items. */
    private ItemStack insertFromSide(TransportedItemStack transported, Direction side, boolean simulate) {
        ItemStack inserted = transported.stack;
        if (!getHeldItemStack().isEmpty())
            return inserted;

        ItemStack returned = ItemStack.EMPTY;
        int accepted = acceptedCount(inserted);
        if (accepted < inserted.getCount()) {
            returned = inserted.copyWithCount(inserted.getCount() - accepted);
            inserted = inserted.copyWithCount(accepted);
        }
        if (simulate)
            return returned;

        transported = transported.copy();
        transported.stack = inserted.copy();
        transported.beltPosition = side.getAxis().isVertical() ? .5f : 0;
        transported.prevSideOffset = transported.sideOffset;
        transported.prevBeltPosition = transported.beltPosition;
        setHeldItem(transported, side);
        setChanged();
        sendData();
        return returned;
    }

    /** Create's processing, for the whole held stack instead of one item. */
    @Override
    protected boolean continueProcessing() {
        if (level.isClientSide && !isVirtual())
            return true;
        if (processingTicks < 5)
            return true;
        TransportedItemStack held = heldItem();
        if (!GenericItemEmptying.canItemBeEmptied(level, held.stack))
            return false;

        SmartFluidTank tank = drainTank.getPrimaryHandler();
        if (processingTicks > 5) {
            // Wait (restart the cycle) until the fluid from the whole stack fits in the tank.
            FluidStack total = GenericItemEmptying.emptyItem(level, held.stack.copy(), true).getFirst().copy();
            total.setAmount(total.getAmount() * held.stack.getCount());
            drainTank.allowInsertion();
            boolean fits = tank.fill(total, FluidAction.SIMULATE) == total.getAmount();
            drainTank.forbidInsertion();
            if (!fits)
                processingTicks = FILLING_TIME;
            return true;
        }

        // Process finished: empty every item of the stack (emptyItem shrinks the stack by one each time).
        ItemStack stack = held.stack.copy();
        FluidStack collected = FluidStack.EMPTY;
        List<ItemStack> containers = new ArrayList<>();
        while (!stack.isEmpty()) {
            Pair<FluidStack, ItemStack> emptied = GenericItemEmptying.emptyItem(level, stack, false);
            FluidStack fluid = emptied.getFirst();
            if (collected.isEmpty())
                collected = fluid.copy();
            else if (FluidStack.isSameFluidSameComponents(collected, fluid))
                collected.grow(fluid.getAmount());
            ItemStackLists.addMerged(containers, emptied.getSecond());
        }
        award(AllAdvancements.DRAIN);

        if (containers.isEmpty()) {
            clearHeldItem();
        } else {
            held.stack = containers.get(0);
            // Containers that didn't stack with the first (only possible with random or mixed results) pop out.
            for (int i = 1; i < containers.size(); i++)
                Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .8,
                    worldPosition.getZ() + .5, containers.get(i));
        }
        drainTank.allowInsertion();
        tank.fill(collected, FluidAction.EXECUTE);
        drainTank.forbidInsertion();
        notifyUpdate();
        return true;
    }
}
