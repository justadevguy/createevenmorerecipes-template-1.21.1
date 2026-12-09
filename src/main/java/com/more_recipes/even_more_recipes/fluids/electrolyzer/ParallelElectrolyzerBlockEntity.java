package com.more_recipes.even_more_recipes.fluids.electrolyzer;

import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Block entity of the Parallel and Routed Electrolyzers, for the master AND the two {@link ElectrolyzerLaneBlock}
 * lanes: each is a full {@link ElectrolyzerBlockEntity} (own tanks, own electrode). A lane's speed is its master's.
 * The master also holds the three {@link LaneRoute}s.
 * <p>
 * <b>Routed tier</b>: the Electrolyzer has no item outputs, so a route here sorts what it does take: the electrodes.
 * A lane has a second input slot (the package slot); a package whose address the lane's route accepts and that holds
 * only Copper Electrodes can be inserted into it. Whenever the electrode slot is empty (a worn electrode breaks), the
 * lane takes the next electrode out of the package, and the empty package is discarded. An unconfigured lane (empty
 * route filter) accepts no package and acts like the Parallel tier.
 */
public class ParallelElectrolyzerBlockEntity extends ElectrolyzerBlockEntity implements RoutedMachine {

    /** The Routed tier's extra input slot. */
    public static final int PACKAGE_SLOT = 1;
    public static final MachineLayout ROUTED_LAYOUT = MachineLayout.items(2, 0).withInputTank(8000).withOutputTanks(3, 4000)
        .withMinRpm(MIN_RPM);

    private final ParallelTier tier;
    private LaneRoutes routes;

    public ParallelElectrolyzerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, false, tier.routed() ? ROUTED_LAYOUT : LAYOUT);
        this.tier = tier;
    }

    public ParallelTier tier() {
        return tier;
    }

    // ---- Lanes ----------------------------------------------------------------------------------------------------

    private boolean isLane() {
        return getBlockState().getBlock() instanceof ElectrolyzerLaneBlock;
    }

    private @Nullable ParallelElectrolyzerBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(ElectrolyzerLaneBlock.masterPos(getBlockState(), worldPosition))
            instanceof ParallelElectrolyzerBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? ElectrolyzerLaneBlock.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    /** A lane turns at its master's speed. */
    @Override
    public float getSpeed() {
        if (!isLane())
            return super.getSpeed();
        ParallelElectrolyzerBlockEntity master = master();
        return master == null ? 0 : master.getSpeed();
    }

    @Override
    public float getTheoreticalSpeed() {
        if (!isLane())
            return super.getTheoreticalSpeed();
        ParallelElectrolyzerBlockEntity master = master();
        return master == null ? 0 : master.getTheoreticalSpeed();
    }

    // ---- Electrode packages (Routed) ------------------------------------------------------------------------------

    private boolean acceptsPackage(ItemStack stack) {
        ParallelElectrolyzerBlockEntity master = master();
        if (!tier.routed() || level == null || master == null || !PackageItem.isPackage(stack))
            return false;
        if (!master.route(laneIndex()).accepts(stack) || PackageProcessing.isDone(stack, master.worldPosition))
            return false;
        List<ItemStack> contents = PackageProcessing.contents(stack);
        if (contents.isEmpty())
            return false;
        for (ItemStack content : contents)
            if (!content.is(ExpansionItems.COPPER_ELECTRODE.get()))
                return false;
        return true;
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (slot == PACKAGE_SLOT)
            return acceptsPackage(stack);
        return super.canInsert(slot, stack);
    }

    @Override
    public void tick() {
        super.tick();
        if (tier.routed() && level != null && !level.isClientSide && level.getGameTime() % 10 == 0)
            feedElectrode();
    }

    /** With the electrode slot empty, moves the next electrode of the package into it. */
    private void feedElectrode() {
        ItemStack box = inputInv.getStackInSlot(PACKAGE_SLOT);
        if (box.isEmpty() || !inputInv.getStackInSlot(0).isEmpty())
            return;
        List<ItemStack> slots = PackageProcessing.slots(box);
        boolean moved = false;
        for (ItemStack stack : slots) {
            if (!stack.is(ExpansionItems.COPPER_ELECTRODE.get()))
                continue;
            if (!moved) {
                inputInv.setStackInSlot(0, stack.copyWithCount(1));
                stack.shrink(1);
                moved = true;
            }
        }
        if (!moved && !hasContents(slots)) {
            inputInv.setStackInSlot(PACKAGE_SLOT, ItemStack.EMPTY);
            return;
        }
        inputInv.setStackInSlot(PACKAGE_SLOT, hasContents(slots) ? withSlots(box, slots) : ItemStack.EMPTY);
    }

    private static boolean hasContents(List<ItemStack> slots) {
        for (ItemStack stack : slots)
            if (!stack.isEmpty())
                return true;
        return false;
    }

    private static ItemStack withSlots(ItemStack box, List<ItemStack> slots) {
        ItemStack copy = box.copy();
        ItemStackHandler inv = new ItemStackHandler(PackageItem.SLOTS);
        for (int slot = 0; slot < Math.min(slots.size(), inv.getSlots()); slot++)
            inv.setStackInSlot(slot, slots.get(slot));
        copy.set(AllDataComponents.PACKAGE_CONTENTS, ItemHelper.containerContentsFromHandler(inv));
        return copy;
    }

    // ---- Routes ---------------------------------------------------------------------------------------------------

    /** Created lazily: Create calls into this before subclass fields are initialised. */
    private LaneRoutes routes() {
        if (routes == null)
            routes = new LaneRoutes(LaneBasins.LANES);
        return routes;
    }

    @Override
    public boolean isRouted() {
        return tier.routed();
    }

    /** Nothing is packed again: a route here only picks which packages the lane takes. */
    @Override
    public boolean routesOutput() {
        return false;
    }

    @Override
    public int routeCount() {
        return LaneBasins.LANES;
    }

    @Override
    public LaneRoute route(int index) {
        ParallelElectrolyzerBlockEntity master = master();
        return master == null ? LaneRoute.EMPTY : master.routes().get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        ParallelElectrolyzerBlockEntity master = master();
        if (master == null)
            return;
        master.routes().set(index, route);
        master.notifyUpdate();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (!isLane())
            routes().write(compound);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (!isLane())
            routes().read(compound);
    }
}
