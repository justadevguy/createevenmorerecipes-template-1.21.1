package com.more_recipes.even_more_recipes.oilworks.units;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Block entity of a Parallel / Routed row of a kinetic chemistry machine, for the master AND the two
 * {@link ChemRowLaneBlock} lanes: each is a full {@link ChemKineticBlockEntity} (own tanks, catalyst slot, output
 * buffer, own burner below). A lane's speed is its master's; the master also holds the three {@link LaneRoute}s.
 * <p>
 * <b>Routed tier</b>: a package whose address the lane's route accepts and that holds a catalyst the machine takes can
 * be inserted by an item handler (an extra last slot). The lane opens it a few times a second: the catalyst goes to the
 * catalyst slot when that is empty, anything else straight to the output buffer. Once a package has been taken, the
 * lane packs the item results in its output buffer into packages in the style of the original, addressed by the route's
 * output (or the package's own address) and marked done by the master. A machine without a catalyst slot or item
 * results (the Fuel Blending Tank) accepts no package: its routes exist but are inert. Reactions are as fast as in the
 * Parallel tier. An unconfigured lane (empty route filter) accepts no package.
 */
public class ChemRowBlockEntity extends ChemKineticBlockEntity implements RoutedMachine {

    private final ParallelTier tier;
    private LaneRoutes routes;
    /** The package being opened (at most one). */
    private final ItemStackHandler packageInv = new ItemStackHandler(1);
    /** The package item to pack the results in (empty until the lane has taken a package). */
    private ItemStack packItem = ItemStack.EMPTY;
    private String packAddress = "";
    private final IItemHandler handler = new RoutedItems();

    public ChemRowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier,
                              ChemRecipe.Kind kind, ChemCore.Layout layout) {
        super(type, pos, state, kind, layout, 1f);
        this.tier = tier;
    }

    public ParallelTier tier() {
        return tier;
    }

    /** The item handler the capability exposes: the core's slots plus, on the Routed tier, a package slot last. */
    public IItemHandler itemHandler() {
        return tier.routed() ? handler : core.itemHandler;
    }

    // ---- Lanes ----------------------------------------------------------------------------------------------------

    private boolean isLane() {
        return getBlockState().getBlock() instanceof ChemRowLaneBlock;
    }

    private @Nullable ChemRowBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(ChemRowLaneBlock.masterPos(getBlockState(), worldPosition))
            instanceof ChemRowBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? ChemRowLaneBlock.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    /** A lane turns at its master's speed. */
    @Override
    public float getSpeed() {
        if (!isLane())
            return super.getSpeed();
        ChemRowBlockEntity master = master();
        return master == null ? 0 : master.getSpeed();
    }

    @Override
    public float getTheoreticalSpeed() {
        if (!isLane())
            return super.getTheoreticalSpeed();
        ChemRowBlockEntity master = master();
        return master == null ? 0 : master.getTheoreticalSpeed();
    }

    // ---- Packages (Routed) ----------------------------------------------------------------------------------------

    private boolean isCatalyst(ItemStack stack) {
        return core.catalystInv.getSlots() > 0 && core.catalystInv.isItemValid(0, stack);
    }

    private boolean acceptsPackage(ItemStack stack) {
        ChemRowBlockEntity master = master();
        if (!tier.routed() || level == null || master == null || !PackageItem.isPackage(stack))
            return false;
        if (!packageInv.getStackInSlot(0).isEmpty())
            return false;
        if (!master.route(laneIndex()).accepts(stack) || PackageProcessing.isDone(stack, master.worldPosition))
            return false;
        for (ItemStack content : PackageProcessing.contents(stack))
            if (isCatalyst(content))
                return true;
        return false;
    }

    private ItemStack insertPackage(ItemStack stack, boolean simulate) {
        if (!acceptsPackage(stack))
            return stack;
        if (!simulate) {
            packageInv.setStackInSlot(0, stack.copyWithCount(1));
            setChanged();
        }
        return stack.getCount() > 1 ? stack.copyWithCount(stack.getCount() - 1) : ItemStack.EMPTY;
    }

    @Override
    public void tick() {
        super.tick();
        if (tier.routed() && level != null && !level.isClientSide && level.getGameTime() % 4 == 0) {
            open();
            pack();
        }
    }

    /** Moves what fits of the package into the catalyst slot and the output buffer. */
    private void open() {
        ItemStack box = packageInv.getStackInSlot(0);
        ChemRowBlockEntity master = master();
        if (box.isEmpty() || master == null)
            return;
        if (packItem.isEmpty()) {
            packItem = new ItemStack(box.getItem());
            packAddress = master.route(laneIndex()).outputFor(PackageItem.getAddress(box));
        }
        List<ItemStack> slots = PackageProcessing.slots(box);
        boolean changed = false;
        for (int i = 0; i < slots.size(); i++) {
            ItemStack stack = slots.get(i);
            if (stack.isEmpty())
                continue;
            ItemStack rest = place(stack.copy());
            if (rest.getCount() != stack.getCount()) {
                slots.set(i, rest);
                changed = true;
            }
        }
        if (!changed)
            return;
        boolean any = false;
        for (ItemStack stack : slots)
            any |= !stack.isEmpty();
        packageInv.setStackInSlot(0, any ? withSlots(box, slots) : ItemStack.EMPTY);
        setChanged();
    }

    private ItemStack place(ItemStack stack) {
        if (!PackageItem.isPackage(stack) && isCatalyst(stack) && core.catalystInv.getStackInSlot(0).isEmpty())
            return core.catalystInv.insertItem(0, stack, false);
        return ItemHandlerHelper.insertItemStacked(core.outputInv, stack, false);
    }

    /** A package has been taken and emptied: repack the output buffer's items, addressed and marked done. */
    private void pack() {
        ChemRowBlockEntity master = master();
        if (packItem.isEmpty() || master == null || !packageInv.getStackInSlot(0).isEmpty())
            return;
        List<ItemStack> items = new ArrayList<>();
        for (int slot = 0; slot < core.outputInv.getSlots(); slot++) {
            ItemStack stack = core.outputInv.getStackInSlot(slot);
            if (!stack.isEmpty() && !PackageItem.isPackage(stack)) {
                items.add(stack.copy());
                core.outputInv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
        if (items.isEmpty())
            return;
        // There are never more packages than the stacks they replace, so they always fit.
        for (ItemStack box : PackageProcessing.pack(items, packItem, packAddress, master.worldPosition))
            ItemHandlerHelper.insertItemStacked(core.outputInv, box, false);
    }

    private static ItemStack withSlots(ItemStack box, List<ItemStack> slots) {
        ItemStack copy = box.copy();
        ItemStackHandler inv = new ItemStackHandler(PackageItem.SLOTS);
        for (int slot = 0; slot < Math.min(slots.size(), inv.getSlots()); slot++)
            inv.setStackInSlot(slot, slots.get(slot));
        copy.set(AllDataComponents.PACKAGE_CONTENTS, ItemHelper.containerContentsFromHandler(inv));
        return copy;
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, packageInv);
    }

    /** The core's slots, then the package slot (insert only, shown empty). */
    private final class RoutedItems implements IItemHandler {

        @Override
        public int getSlots() {
            return core.itemHandler.getSlots() + 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < core.itemHandler.getSlots() ? core.itemHandler.getStackInSlot(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < core.itemHandler.getSlots() ? core.itemHandler.insertItem(slot, stack, simulate)
                : insertPackage(stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < core.itemHandler.getSlots() ? core.itemHandler.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < core.itemHandler.getSlots() ? core.itemHandler.getSlotLimit(slot) : 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < core.itemHandler.getSlots() ? core.itemHandler.isItemValid(slot, stack) : acceptsPackage(stack);
        }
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

    @Override
    public int routeCount() {
        return LaneBasins.LANES;
    }

    @Override
    public LaneRoute route(int index) {
        ChemRowBlockEntity master = master();
        return master == null ? LaneRoute.EMPTY : master.routes().get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        ChemRowBlockEntity master = master();
        if (master == null)
            return;
        master.routes().set(index, route);
        master.notifyUpdate();
    }

    @Override
    public void write(net.minecraft.nbt.CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("PackageSlot", packageInv.serializeNBT(registries));
        compound.put("PackItem", packItem.saveOptional(registries));
        compound.putString("PackAddress", packAddress);
        if (!isLane())
            routes().write(compound);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        packageInv.deserializeNBT(registries, compound.getCompound("PackageSlot"));
        packItem = ItemStack.parseOptional(registries, compound.getCompound("PackItem"));
        packAddress = compound.getString("PackAddress");
        if (!isLane())
            routes().read(compound);
    }
}
