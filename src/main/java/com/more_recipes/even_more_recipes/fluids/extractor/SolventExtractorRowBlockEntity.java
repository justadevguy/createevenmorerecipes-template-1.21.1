package com.more_recipes.even_more_recipes.fluids.extractor;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Block entity of the Parallel and Routed Solvent Extractors (master and side lanes). */
public class SolventExtractorRowBlockEntity extends SolventExtractorBlockEntity implements RoutedMachine {

    private final ParallelTier tier;
    private final IItemHandler routedItems = new RowItemHandler();
    private LaneRoutes routes;
    private boolean pkgOpen;
    private ItemStack pkgLike = ItemStack.EMPTY;
    private String pkgAddress = "";

    public SolventExtractorRowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, false);
        this.tier = tier;
    }

    public ParallelTier tier() {
        return tier;
    }

    private boolean isLane() {
        return getBlockState().getBlock() instanceof SolventExtractorLaneBlock;
    }

    private @Nullable SolventExtractorRowBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(SolventExtractorLaneBlock.masterPos(getBlockState(), worldPosition))
            instanceof SolventExtractorRowBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? SolventExtractorLaneBlock.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    @Override
    public float getSpeed() {
        if (!isLane())
            return super.getSpeed();
        SolventExtractorRowBlockEntity m = master();
        return m != null ? m.getSpeed() : 0f;
    }

    @Override
    public IItemHandler itemHandler() {
        return tier.routed() ? routedItems : super.itemHandler();
    }

    @Override
    public void tick() {
        super.tick();
        if (tier.routed() && level != null && !level.isClientSide)
            repackIfDone();
    }

    private boolean acceptsPackage(ItemStack stack) {
        if (!tier.routed() || !PackageItem.isPackage(stack) || pkgOpen)
            return false;
        SolventExtractorRowBlockEntity m = master();
        if (m == null || !m.route(laneIndex()).accepts(stack) || PackageProcessing.isDone(stack, m.worldPosition))
            return false;
        List<ItemStack> contents = PackageProcessing.contents(stack);
        if (contents.isEmpty())
            return false;
        ItemStackHandler test = new ItemStackHandler(inputInv.getSlots());
        for (int i = 0; i < test.getSlots(); i++)
            test.setStackInSlot(i, inputInv.getStackInSlot(i).copy());
        for (ItemStack c : contents) {
            if (PackageItem.isPackage(c) || !canInsert(0, c))
                return false;
            if (!ItemHandlerHelper.insertItemStacked(test, c, false).isEmpty())
                return false;
        }
        return true;
    }

    private void openPackage(ItemStack stack) {
        for (ItemStack c : PackageProcessing.contents(stack))
            ItemHandlerHelper.insertItemStacked(inputInv, c, false);
        pkgOpen = true;
        pkgLike = stack.copyWithCount(1);
        pkgAddress = PackageItem.getAddress(stack);
        setChanged();
    }

    private void repackIfDone() {
        if (!pkgOpen || level.getGameTime() % 10 != 0)
            return;
        for (int i = 0; i < inputInv.getSlots(); i++)
            if (!inputInv.getStackInSlot(i).isEmpty())
                return;
        SolventExtractorRowBlockEntity m = master();
        if (m == null)
            return;
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < outputInv.getSlots(); i++) {
            ItemStack s = outputInv.getStackInSlot(i);
            if (!s.isEmpty() && !PackageItem.isPackage(s))
                stacks.add(s.copy());
        }
        if (!stacks.isEmpty()) {
            List<ItemStack> boxes = PackageProcessing.pack(stacks, pkgLike,
                m.route(laneIndex()).outputFor(pkgAddress), m.worldPosition);
            ItemStackHandler test = new ItemStackHandler(outputInv.getSlots());
            for (int i = 0; i < outputInv.getSlots(); i++) {
                ItemStack cur = outputInv.getStackInSlot(i);
                if (PackageItem.isPackage(cur))
                    test.setStackInSlot(i, cur.copy());
            }
            for (ItemStack box : boxes)
                if (!ItemHandlerHelper.insertItemStacked(test, box.copy(), false).isEmpty())
                    return;
            for (int i = 0; i < outputInv.getSlots(); i++)
                if (!PackageItem.isPackage(outputInv.getStackInSlot(i)))
                    outputInv.setStackInSlot(i, ItemStack.EMPTY);
            for (ItemStack box : boxes)
                ItemHandlerHelper.insertItemStacked(outputInv, box, false);
        }
        pkgOpen = false;
        pkgLike = ItemStack.EMPTY;
        pkgAddress = "";
        setChanged();
    }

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
        return isLane() ? 0 : LaneBasins.LANES;
    }

    @Override
    public LaneRoute route(int lane) {
        return routes().get(lane);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        routes().set(index, route);
        setChanged();
        sendData();
    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (routes != null)
            routes.write(tag);
        if (pkgOpen) {
            tag.putBoolean("PkgOpen", true);
            tag.put("PkgLike", pkgLike.saveOptional(registries));
            tag.putString("PkgAddr", pkgAddress);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        routes().read(tag);
        pkgOpen = tag.getBoolean("PkgOpen");
        pkgLike = pkgOpen ? ItemStack.parseOptional(registries, tag.getCompound("PkgLike")) : ItemStack.EMPTY;
        pkgAddress = tag.getString("PkgAddr");
    }

    private final class RowItemHandler implements IItemHandler {

        private IItemHandler delegate() {
            return SolventExtractorRowBlockEntity.super.itemHandler();
        }

        @Override
        public int getSlots() {
            return delegate().getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return delegate().getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (PackageItem.isPackage(stack)) {
                if (!acceptsPackage(stack))
                    return stack;
                if (!simulate)
                    openPackage(stack);
                return stack.getCount() > 1 ? stack.copyWithCount(stack.getCount() - 1) : ItemStack.EMPTY;
            }
            return delegate().insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return delegate().extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return delegate().getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return PackageItem.isPackage(stack) ? acceptsPackage(stack) : delegate().isItemValid(slot, stack);
        }
    }
}
