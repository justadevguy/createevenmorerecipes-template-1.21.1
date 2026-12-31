package com.more_recipes.even_more_recipes.logistics2.fluid;

import com.more_recipes.even_more_recipes.supply.NetworkTanks;
import com.more_recipes.even_more_recipes.supply.FluidGauge;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.canister.CanisterItem;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.InvManipulationBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A packager that faces a tank (any block with a fluid handler) instead of an item inventory, and moves fluid in
 * {@link CanisterItem Canisters}. Shared by the Fluid Packager and the Tank Port.
 * <ul>
 * <li>Create's packager code packs from, and advertises, whatever its target inventory shows. The target behaviour is
 * replaced by {@link TankTarget}, whose inventory is {@link #canisterView()} (filled canisters for the Fluid Packager,
 * empties for the Tank Port) whenever there is a tank in front.</li>
 * <li>Received packages are opened by {@link #unwrapBox} instead of Create's unpacking handlers: every canister in it
 * is emptied into the tank and kept in the {@link #buffer} as an empty. All or nothing: only canisters, at most one
 * fluid per package, the tank must take all of it and the buffer must have room for every empty.</li>
 * </ul>
 * Both extend the Compressed Packager, so Stock Links, Frogports, a Packager Drive and every widened Packager check
 * work unchanged.
 */
public abstract class CanisterPackagerBlockEntity extends CompressedPackagerBlockEntity
    implements IHaveGoggleInformation, TankReadout {

    public static final int BUFFER_SLOTS = 18;

    /** Empty canisters (one per slot). Created on first use: addBehaviours runs inside the super constructor. */
    private ItemStackHandler buffer;
    /** Bumped on every buffer change, so cached views know to recompute. */
    protected int bufferVersion;

    protected CanisterPackagerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        int index = behaviours.indexOf(targetInventory);
        targetInventory = new TankTarget(this);
        behaviours.set(index, targetInventory);
    }

    public ItemStackHandler buffer() {
        if (buffer == null)
            buffer = newBuffer();
        return buffer;
    }

    private ItemStackHandler newBuffer() {
        return new ItemStackHandler(BUFFER_SLOTS) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return CanisterStock.isEmptyCanister(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                bufferVersion++;
                setChanged();
                if (level != null && !level.isClientSide)
                    sendData();
            }
        };
    }

    /** What the packager code packs from and advertises (only asked while a tank is in front). */
    protected abstract IItemHandler canisterView();

    /** The fluid handler in front, or null. Another packager there never counts, as with Create's packager. */
    @Override
    @Nullable
    public IFluidHandler tank() {
        if (level == null)
            return null;
        Direction facing = getBlockState().getOptionalValue(PackagerBlock.FACING).orElse(Direction.UP);
        BlockPos pos = worldPosition.relative(facing.getOpposite());
        if (!level.isLoaded(pos) || level.getBlockEntity(pos) instanceof PackagerBlockEntity)
            return null;
        return level.getCapability(Capabilities.FluidHandler.BLOCK, pos, facing);
    }

    /** The tank in front as one position for the whole multiblock ({@link NetworkTanks#key}), or null without a tank. */
    @Nullable
    public BlockPos tankKey() {
        return tank() == null ? null : NetworkTanks.key(level, worldPosition.relative(getBlockState()
            .getOptionalValue(PackagerBlock.FACING).orElse(Direction.UP).getOpposite()));
    }

    /**
     * The canister inventories shown to Create. Create has no inventory identifier for a tank, so whoever is told to
     * ignore "this inventory" (a restocker's own target) finds the tank through its owner.
     */
    public interface CanisterView extends IItemHandler {
        CanisterPackagerBlockEntity owner();
    }

    public int emptiesInBuffer() {
        int count = 0;
        ItemStackHandler buffer = buffer();
        for (int slot = 0; slot < buffer.getSlots(); slot++)
            if (!buffer.getStackInSlot(slot).isEmpty())
                count++;
        return count;
    }

    // --- unpacking ---

    /** Puts a received canister into the buffer as an empty; the Fluid Packager also takes empties from funnels. */
    public ItemStack storeEmpty(ItemStack empty, boolean simulate) {
        return ItemHandlerHelper.insertItem(buffer(), CanisterStock.emptied(empty), simulate);
    }

    @Override
    public boolean unwrapBox(ItemStack box, boolean simulate) {
        if (animationTicks > 0)
            return false;
        List<ItemStack> items = ItemHelper.getNonEmptyStacks(PackageItem.getContents(box));
        if (items.isEmpty())
            return true;
        IFluidHandler tank = tank();
        if (tank == null || !accepts(tank, items))
            return false;
        if (simulate)
            return true;

        FluidStack arrived = FluidStack.EMPTY;
        int total = 0;
        for (ItemStack stack : items)
            for (int i = 0; i < stack.getCount(); i++) {
                FluidStack inside = CanisterItem.contents(stack);
                if (!inside.isEmpty()) {
                    tank.fill(inside, FluidAction.EXECUTE);
                    arrived = inside;
                    total += inside.getAmount();
                }
                storeEmpty(stack, false);
            }
        FluidGauge.arrived(this, arrived, total);
        previouslyUnwrapped = box;
        animationInward = true;
        animationTicks = CYCLE;
        notifyUpdate();
        com.more_recipes.even_more_recipes.supply.tracking.Tracking.delivered(level, worldPosition, box);
        return true;
    }

    /** Only canisters, one fluid at most, the tank takes it all and every empty has a free buffer slot. */
    private boolean accepts(IFluidHandler tank, List<ItemStack> items) {
        FluidStack fluid = FluidStack.EMPTY;
        long total = 0;
        int canisters = 0;
        for (ItemStack stack : items) {
            if (!CanisterStock.isCanister(stack))
                return false;
            canisters += stack.getCount();
            FluidStack inside = CanisterItem.contents(stack);
            if (inside.isEmpty())
                continue;
            if (fluid.isEmpty())
                fluid = inside;
            else if (!FluidStack.isSameFluidSameComponents(fluid, inside))
                return false;
            total += (long) inside.getAmount() * stack.getCount();
        }
        if (canisters > BUFFER_SLOTS - emptiesInBuffer())
            return false;
        if (total > Integer.MAX_VALUE)
            return false;
        return total == 0 || tank.fill(fluid.copyWithAmount((int) total), FluidAction.SIMULATE) == total;
    }

    // --- saving and drops ---

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Canisters", buffer().serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Canisters")) {
            // deserializeNBT fires no change callback: nothing is synced in the middle of a load.
            ItemStackHandler loaded = newBuffer();
            loaded.deserializeNBT(registries, tag.getCompound("Canisters"));
            if (loaded.getSlots() != BUFFER_SLOTS) {
                ItemStackHandler resized = newBuffer();
                for (int slot = 0; slot < Math.min(BUFFER_SLOTS, loaded.getSlots()); slot++)
                    resized.setStackInSlot(slot, loaded.getStackInSlot(slot));
                loaded = resized;
            }
            buffer = loaded;
            bufferVersion++;
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, buffer());
    }

    @Override
    public void clearContent() {
        super.clearContent();
        ItemStackHandler buffer = buffer();
        for (int slot = 0; slot < buffer.getSlots(); slot++)
            buffer.setStackInSlot(slot, ItemStack.EMPTY);
    }

    // --- goggles ---

    protected static Component line(String key, Object... args) {
        return Component.literal("    ").append(Component.translatable("createevenmorerecipes.canister_packager." + key, args)
            .withStyle(ChatFormatting.GRAY));
    }

    protected static Component value(Object text) {
        return Component.literal(String.valueOf(text)).withStyle(ChatFormatting.WHITE);
    }

    /** Tank contents, then the empties line. */
    protected void addTankLines(List<Component> tooltip) {
        IFluidHandler tank = tank();
        if (tank == null) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.canister_packager.no_tank")
                .withStyle(ChatFormatting.RED)));
            return;
        }
        TankReadout.Reading reading = TankReadout.read(tank);
        tooltip.add(line("tank", reading.fluid().isEmpty() ? Component.translatable("createevenmorerecipes.canister_packager.empty")
            .withStyle(ChatFormatting.WHITE) : reading.fluid().getHoverName().copy().withStyle(ChatFormatting.WHITE),
            value(TankReadout.mb(reading.amount())), value(TankReadout.mb(reading.capacity()))));
        tooltip.add(line("empties", value(emptiesInBuffer()), value(BUFFER_SLOTS)));
    }

    /** Create's target behaviour, aimed at the tank: its inventory is this block's canister view. */
    private static final class TankTarget extends InvManipulationBehaviour {

        private final CanisterPackagerBlockEntity owner;

        TankTarget(CanisterPackagerBlockEntity owner) {
            super(owner, InterfaceProvider.oppositeOfBlockFacing());
            this.owner = owner;
        }

        @Override
        @Nullable
        public IItemHandler getInventory() {
            return owner.tank() == null ? null : owner.canisterView();
        }

        @Override
        public boolean hasInventory() {
            return getInventory() != null;
        }
    }
}
