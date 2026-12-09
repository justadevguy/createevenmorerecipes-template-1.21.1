package com.more_recipes.even_more_recipes.fluids.reactor;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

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
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Block entity of the Parallel and Routed Chemical Reactors, for the master AND the two {@link ReactorLaneBlock} lanes:
 * each is a full {@link ReactorBlockEntity} (own tanks, input slots, catalyst slot, output buffer, own burner below).
 * A lane's speed is its master's. The master also holds the three {@link LaneRoute}s.
 * <p>
 * <b>Routed tier</b>: a package whose address the lane's route accepts can be inserted by an item handler (a package
 * slot of its own, not in the capability's slot list). The lane then <i>opens</i> it a few times a second: catalysts
 * go to the catalyst slot (if it is empty), recipe items into the input slots as far as they fit, anything else
 * straight to the output buffer; what does not fit yet stays in the package. Once the package is empty and the input
 * slots have run dry (every run consumed), the lane packs everything in its output buffer (not packages) into new
 * packages in the style of the original, addressed by the route's output (or the package's own address), marked done
 * by this machine, and puts them back in the output buffer. Reactions are as fast as in the Parallel tier: routing
 * adds only the automation. An unconfigured lane (empty route filter) accepts no package.
 */
public class ParallelReactorBlockEntity extends ReactorBlockEntity implements RoutedMachine {

    private final ParallelTier tier;
    private LaneRoutes routes;
    /** The package being opened (at most one). */
    private final ItemStackHandler packageInv = new ItemStackHandler(1);
    /** The package item to pack the results in (empty while the lane isn't packing). */
    private ItemStack packItem = ItemStack.EMPTY;
    private String packAddress = "";

    public ParallelReactorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, false);
        this.tier = tier;
    }

    public ParallelTier tier() {
        return tier;
    }

    // ---- Lanes ----------------------------------------------------------------------------------------------------

    private boolean isLane() {
        return getBlockState().getBlock() instanceof ReactorLaneBlock;
    }

    private @Nullable ParallelReactorBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(ReactorLaneBlock.masterPos(getBlockState(), worldPosition))
            instanceof ParallelReactorBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? ReactorLaneBlock.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    /** A lane turns at its master's speed. */
    @Override
    public float getSpeed() {
        if (!isLane())
            return super.getSpeed();
        ParallelReactorBlockEntity master = master();
        return master == null ? 0 : master.getSpeed();
    }

    @Override
    public float getTheoreticalSpeed() {
        if (!isLane())
            return super.getTheoreticalSpeed();
        ParallelReactorBlockEntity master = master();
        return master == null ? 0 : master.getTheoreticalSpeed();
    }

    // ---- Packages (Routed) ----------------------------------------------------------------------------------------

    private boolean acceptsPackage(ItemStack stack) {
        ParallelReactorBlockEntity master = master();
        if (!tier.routed() || level == null || master == null || !PackageItem.isPackage(stack))
            return false;
        if (!packageInv.getStackInSlot(0).isEmpty() || !packItem.isEmpty())
            return false;
        if (!master.route(laneIndex()).accepts(stack) || PackageProcessing.isDone(stack, master.worldPosition))
            return false;
        for (ItemStack content : PackageProcessing.contents(stack))
            if (isCatalyst(content) || isRecipeItem(content))
                return true;
        return false;
    }

    /** A package goes to the package slot (the capability's slots are the inputs, the catalyst and the outputs). */
    @Override
    protected ItemStack insertExtra(ItemStack stack, boolean simulate) {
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

    /** Moves what fits of the package into the catalyst slot, the input slots and the output buffer. */
    private void open() {
        ItemStack box = packageInv.getStackInSlot(0);
        ParallelReactorBlockEntity master = master();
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
        if (!PackageItem.isPackage(stack)) {
            if (isCatalyst(stack) && catalystInv.getStackInSlot(0).isEmpty())
                return catalystInv.insertItem(0, stack, false);
            if (isRecipeItem(stack)) {
                for (int slot = 0; slot < inputInv.getSlots() && !stack.isEmpty(); slot++)
                    stack = inputInv.insertItem(slot, stack, false);
                return stack;
            }
        }
        return ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
    }

    /** Package opened and every run done: repack the output buffer's items, addressed and marked done. */
    private void pack() {
        ParallelReactorBlockEntity master = master();
        if (packItem.isEmpty() || master == null || !packageInv.getStackInSlot(0).isEmpty())
            return;
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (!inputInv.getStackInSlot(slot).isEmpty())
                return;
        List<ItemStack> items = new ArrayList<>();
        for (int slot = 0; slot < outputInv.getSlots(); slot++) {
            ItemStack stack = outputInv.getStackInSlot(slot);
            if (!stack.isEmpty() && !PackageItem.isPackage(stack)) {
                items.add(stack.copy());
                outputInv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
        // There are never more packages than the stacks they replace, so they always fit.
        for (ItemStack box : PackageProcessing.pack(items, packItem, packAddress, master.worldPosition))
            ItemHandlerHelper.insertItemStacked(outputInv, box, false);
        packItem = ItemStack.EMPTY;
        packAddress = "";
        setChanged();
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
        ParallelReactorBlockEntity master = master();
        return master == null ? LaneRoute.EMPTY : master.routes().get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        ParallelReactorBlockEntity master = master();
        if (master == null)
            return;
        master.routes().set(index, route);
        master.notifyUpdate();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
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
