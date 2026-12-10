package com.more_recipes.even_more_recipes.fluids.etcher;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.tier.FluidRowBlock;
import com.more_recipes.even_more_recipes.fluids.tier.RowMachine;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Block entity of the Parallel and Routed Acid Etching Baths: each of the three blocks owns 2 input slots, 9 output
 * slots, and its own etching cycle, while sharing the master's {@value #ROW_CAPACITY} mB acid bath.
 */
public class AcidEtcherRowBlockEntity extends AcidEtcherBlockEntity implements RowMachine {

    public static final int ROW_FACTOR = 3;
    public static final int ROW_CAPACITY = CAPACITY * ROW_FACTOR;

    private final ParallelTier tier;
    private final FluidTank sharedBath;
    private final IItemHandler routedItems = new RowItemHandler();
    private LaneRoutes routes;
    private boolean pkgOpen;
    private ItemStack pkgLike = ItemStack.EMPTY;
    private String pkgAddress = "";

    public AcidEtcherRowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, false);
        this.tier = tier;
        this.sharedBath = new FluidTank(ROW_CAPACITY, this::acceptsFluid) {
            @Override
            protected void onContentsChanged() {
                recheck = true;
                markDirty();
            }
        };
    }

    public ParallelTier tier() {
        return tier;
    }

    private boolean isLane() {
        return getBlockState().getBlock() instanceof FluidRowBlock.Lane<?>;
    }

    private @Nullable AcidEtcherRowBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(FluidRowBlock.Lane.masterPos(getBlockState(), worldPosition))
            instanceof AcidEtcherRowBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? FluidRowBlock.Lane.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    @Override
    protected FluidTank activeTank() {
        AcidEtcherRowBlockEntity m = master();
        return m != null ? m.sharedBath : sharedBath;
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
        AcidEtcherRowBlockEntity m = master();
        if (m == null || !m.route(laneIndex()).accepts(stack) || PackageProcessing.isDone(stack, m.worldPosition))
            return false;
        List<ItemStack> contents = PackageProcessing.contents(stack);
        if (contents.isEmpty())
            return false;
        ItemStackHandler test = new ItemStackHandler(inputInv.getSlots());
        for (int i = 0; i < test.getSlots(); i++)
            test.setStackInSlot(i, inputInv.getStackInSlot(i).copy());
        for (ItemStack c : contents) {
            if (PackageItem.isPackage(c) || !canInsert(c))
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
        markDirty();
    }

    private void repackIfDone() {
        if (!pkgOpen || level.getGameTime() % 10 != 0)
            return;
        for (int i = 0; i < inputInv.getSlots(); i++)
            if (!inputInv.getStackInSlot(i).isEmpty())
                return;
        AcidEtcherRowBlockEntity m = master();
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
        markDirty();
    }

    // ---- RowMachine / RoutedMachine ----------------------------------------------------------------------------

    @Override
    public ItemInteractionResult useItem(ItemStack stack, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, worldPosition, hit.getDirection()))
            return ItemInteractionResult.SUCCESS;
        if (tier.routed() && PackageItem.isPackage(stack)) {
            ItemStack rest = itemHandler().insertItem(0, stack.copy(), false);
            if (rest.getCount() != stack.getCount()) {
                if (!player.isCreative())
                    player.setItemInHand(hand, rest);
                return ItemInteractionResult.SUCCESS;
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (insertFromHand(stack, player.isCreative()))
            return ItemInteractionResult.SUCCESS;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public InteractionResult useEmpty(Player player) {
        ItemStack out = takeOneOutputOrInput();
        if (!out.isEmpty())
            player.getInventory().placeItemBackInInventory(out);
        return InteractionResult.SUCCESS;
    }

    @Override
    public int comparator() {
        return comparatorSignal();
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
        markDirty();
        sendData();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!isLane())
            tag.put("SharedBath", sharedBath.writeToNBT(registries, new CompoundTag()));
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
        if (tag.contains("SharedBath"))
            sharedBath.readFromNBT(registries, tag.getCompound("SharedBath"));
        routes().read(tag);
        pkgOpen = tag.getBoolean("PkgOpen");
        pkgLike = pkgOpen ? ItemStack.parseOptional(registries, tag.getCompound("PkgLike")) : ItemStack.EMPTY;
        pkgAddress = tag.getString("PkgAddr");
    }

    @Override
    public void destroy() {
        super.destroy();
    }

    private final class RowItemHandler implements IItemHandler {

        private IItemHandler delegate() {
            return AcidEtcherRowBlockEntity.super.itemHandler();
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
