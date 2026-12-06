package com.more_recipes.even_more_recipes.infrastructure.storage;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.ICapabilityProvider;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryWrapper;
import com.simibubi.create.foundation.mixin.accessor.ItemStackHandlerAccessor;
import com.simibubi.create.foundation.utility.SameSizeCombinedInvWrapper;

import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * One block of a Steel Silo: a vertical multiblock (width 1 to 3, height up to 24) joined by Create's
 * {@link ConnectivityHandler}. Every block owns {@link #SLOTS_PER_BLOCK} slots; the controller (the lowest corner)
 * exposes all of them as one inventory and runs the bottom outlet.
 *
 * Performance: nothing walks the inventory on a timer unless there are items to push. Fill (comparator, goggles, Display
 * Source) is kept incrementally in integers: each block tracks a fixed point fill per slot and passes the change to the
 * controller, so a change costs O(1). The outlet runs once per {@link #OUTLET_INTERVAL} ticks, only while the silo may hold
 * items, and backs off when its target refuses everything.
 */
public class SteelSiloBlockEntity extends SmartBlockEntity implements IMultiBlockEntityContainer.Inventory,
    IHaveGoggleInformation, Clearable {

    public static final int SLOTS_PER_BLOCK = 20;
    public static final int MAX_WIDTH = 3;
    public static final int MAX_HEIGHT = 24;
    public static final int OUTLET_INTERVAL = 10;
    public static final int OUTLET_ITEMS = 16;
    /** Ticks the outlet waits after a run in which the target accepted nothing. */
    private static final int OUTLET_BACKOFF = 40;
    /** Fixed point scale of one slot's fill (1.0 = a full stack). */
    private static final int FILL_ONE = 1024;

    final ItemStackHandler inventory;
    protected @Nullable BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int width = 1;
    protected int height = 1;
    private @Nullable ICapabilityProvider<IItemHandler> itemCapability;

    // Own fill, per slot and summed (exact integers).
    private final int[] slotFill = new int[SLOTS_PER_BLOCK];
    private int ownFill;
    private int ownUsed;

    // Controller only: sums over all blocks, last comparator signal, outlet state.
    private int totalFill;
    private int totalUsed;
    private boolean totalsDirty = true;
    private int lastSignal = -1;
    private boolean mayHaveItems = true;
    private long outletResumeTime;
    private boolean syncDirty;
    private final int outletOffset;

    public SteelSiloBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        outletOffset = Math.floorMod(pos.hashCode(), OUTLET_INTERVAL);
        inventory = new ItemStackHandler(SLOTS_PER_BLOCK) {
            @Override
            protected void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                onSlotChanged(slot);
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    // ---- fill bookkeeping --------------------------------------------------------------------------------------

    private int fillOf(ItemStack stack) {
        if (stack.isEmpty())
            return 0;
        return Math.min(FILL_ONE, stack.getCount() * FILL_ONE / Math.min(inventory.getSlotLimit(0), stack.getMaxStackSize()));
    }

    private void recomputeOwnFill() {
        ownFill = 0;
        ownUsed = 0;
        for (int slot = 0; slot < SLOTS_PER_BLOCK; slot++) {
            slotFill[slot] = fillOf(inventory.getStackInSlot(slot));
            ownFill += slotFill[slot];
            if (!inventory.getStackInSlot(slot).isEmpty())
                ownUsed++;
        }
    }

    private void onSlotChanged(int slot) {
        int old = slotFill[slot];
        int now = fillOf(inventory.getStackInSlot(slot));
        int usedDelta = (now > 0 ? 1 : 0) - (old > 0 ? 1 : 0);
        slotFill[slot] = now;
        ownFill += now - old;
        ownUsed += usedDelta;
        setChanged();
        if (level == null || level.isClientSide)
            return;
        SteelSiloBlockEntity ctrl = getControllerBE();
        if (ctrl == null)
            return;
        ctrl.mayHaveItems = true;
        if (ctrl.totalsDirty) {
            ctrl.recomputeTotals(); // already includes this change
        } else {
            ctrl.totalFill += now - old;
            ctrl.totalUsed += usedDelta;
        }
        ctrl.syncDirty = true;
        ctrl.checkSignal();
    }

    /** Controller: rebuilds the totals from the blocks (only after the structure changed or on load). */
    private void recomputeTotals() {
        totalsDirty = false;
        totalFill = 0;
        totalUsed = 0;
        if (level == null)
            return;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < width; z++) {
                    SteelSiloBlockEntity part = x == 0 && y == 0 && z == 0 ? this
                        : ConnectivityHandler.partAt(getType(), level, worldPosition.offset(x, y, z));
                    if (part != null) {
                        totalFill += part.ownFill;
                        totalUsed += part.ownUsed;
                    }
                }
            }
        }
    }

    private void ensureTotals() {
        if (totalsDirty)
            recomputeTotals();
    }

    public int totalSlots() {
        return width * width * height * SLOTS_PER_BLOCK;
    }

    /** Controller: slots holding something. */
    public int usedSlots() {
        ensureTotals();
        return totalUsed;
    }

    /** Controller: comparator output, 0 to 15 (the Item Vault's formula). */
    public int signal() {
        ensureTotals();
        return Mth.lerpDiscrete(totalFill / (float) ((long) totalSlots() * FILL_ONE), 0, 15);
    }

    public int percentFull() {
        ensureTotals();
        return (int) (totalFill * 100L / ((long) totalSlots() * FILL_ONE));
    }

    private void checkSignal() {
        int signal = signal();
        if (signal == lastSignal)
            return;
        lastSignal = signal;
        updateComparators();
    }

    /** Pokes the comparators around the surface of the silo (only called when the signal changed). */
    private void updateComparators() {
        if (level == null)
            return;
        Block block = getBlockState().getBlock();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < width; z++) {
                    boolean surface = y == 0 || y == height - 1 || x == 0 || x == width - 1 || z == 0 || z == width - 1;
                    if (surface)
                        level.updateNeighbourForOutputSignal(worldPosition.offset(x, y, z), block);
                }
            }
        }
    }

    // ---- inventory / capability -------------------------------------------------------------------------------

    public ItemStackHandler getInventoryOfBlock() {
        return inventory;
    }

    public void applyInventoryToBlock(ItemStackHandler handler) {
        for (int i = 0; i < inventory.getSlots(); i++)
            inventory.setStackInSlot(i, i < handler.getSlots() ? handler.getStackInSlot(i) : ItemStack.EMPTY);
    }

    /** The item handler of the whole silo (what every block of it exposes). */
    @Nullable
    public IItemHandler itemHandler() {
        initCapability();
        return itemCapability == null ? null : itemCapability.getCapability();
    }

    private void initCapability() {
        if (itemCapability != null && itemCapability.getCapability() != null)
            return;
        if (!isController()) {
            SteelSiloBlockEntity controllerBE = getControllerBE();
            if (controllerBE == null)
                return;
            controllerBE.initCapability();
            itemCapability = ICapabilityProvider.of(() -> {
                if (controllerBE.isRemoved() || controllerBE.itemCapability == null)
                    return null;
                return controllerBE.itemCapability.getCapability();
            });
            return;
        }
        // Bottom layer first, so the outlet and the Item Vault order agree: index = layer * w * w + x * w + z.
        IItemHandlerModifiable[] invs = new IItemHandlerModifiable[width * width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < width; z++) {
                    SteelSiloBlockEntity part = x == 0 && y == 0 && z == 0 ? this
                        : ConnectivityHandler.partAt(getType(), level, worldPosition.offset(x, y, z));
                    invs[y * width * width + x * width + z] = part != null ? part.inventory : new ItemStackHandler(SLOTS_PER_BLOCK);
                }
            }
        }
        itemCapability = ICapabilityProvider.of(new VersionedInventoryWrapper(SameSizeCombinedInvWrapper.create(invs)));
    }

    // ---- multiblock ----------------------------------------------------------------------------------------------

    public void updateConnectivity() {
        updateConnectivity = false;
        if (level == null || level.isClientSide() || !isController())
            return;
        ConnectivityHandler.formMulti(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (lastKnownPos == null)
            lastKnownPos = getBlockPos();
        else if (!lastKnownPos.equals(worldPosition) && worldPosition != null) {
            removeController(true);
            lastKnownPos = worldPosition;
            return;
        }
        if (updateConnectivity)
            updateConnectivity();
        if (level.isClientSide || !isController())
            return;
        long time = level.getGameTime();
        if (syncDirty && time % OUTLET_INTERVAL == outletOffset) {
            syncDirty = false;
            sendData();
        }
        if (time % OUTLET_INTERVAL == outletOffset && mayHaveItems && time >= outletResumeTime)
            runOutlet(time);
    }

    /** Pushes up to {@link #OUTLET_ITEMS} items into the handler below the bottom layer's centre (or below the controller). */
    private void runOutlet(long time) {
        BlockPos below = worldPosition.offset(width / 2, -1, width / 2);
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, below, Direction.UP);
        if (target == null && width > 1)
            target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.below(), Direction.UP);
        if (target == null) {
            outletResumeTime = time + OUTLET_BACKOFF;
            return;
        }
        if (isPowered(level, worldPosition, width))
            return;
        IItemHandler inv = itemHandler();
        if (inv == null)
            return;
        int moved = 0;
        boolean any = false;
        int slots = inv.getSlots();
        for (int slot = 0; slot < slots && moved < OUTLET_ITEMS; slot++) {
            if (inv.getStackInSlot(slot).isEmpty())
                continue;
            any = true;
            ItemStack wanted = inv.extractItem(slot, OUTLET_ITEMS - moved, true);
            if (wanted.isEmpty())
                continue;
            int accepted = wanted.getCount() - ItemHandlerHelper.insertItem(target, wanted.copy(), true).getCount();
            if (accepted <= 0)
                continue;
            ItemStack taken = inv.extractItem(slot, accepted, false);
            ItemStack rest = ItemHandlerHelper.insertItem(target, taken, false);
            if (!rest.isEmpty())
                ItemHandlerHelper.insertItem(inv, rest, false);
            moved += taken.getCount() - rest.getCount();
        }
        if (!any)
            mayHaveItems = false;
        else if (moved == 0)
            outletResumeTime = time + OUTLET_BACKOFF;
    }

    @Override
    public BlockPos getLastKnownPos() {
        return lastKnownPos;
    }

    @Override
    public boolean isController() {
        return controller == null || worldPosition.equals(controller);
    }

    @SuppressWarnings("unchecked")
    @Override
    public SteelSiloBlockEntity getControllerBE() {
        if (isController())
            return this;
        if (level == null)
            return null;
        BlockEntity be = level.getBlockEntity(controller);
        return be instanceof SteelSiloBlockEntity silo ? silo : null;
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level == null || level.isClientSide())
            return;
        updateConnectivity = true;
        controller = null;
        width = 1;
        height = 1;
        totalsDirty = true;
        lastSignal = -1;
        mayHaveItems = true;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof SteelSiloBlock && state.getValue(SteelSiloBlock.PART) != SteelSiloBlock.Part.SINGLE)
            level.setBlock(worldPosition, state.setValue(SteelSiloBlock.PART, SteelSiloBlock.Part.SINGLE),
                Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
        itemCapability = null;
        invalidateCapabilities();
        setChanged();
        sendData();
    }

    @Override
    public void setController(BlockPos controller) {
        if (level != null && level.isClientSide && !isVirtual())
            return;
        if (controller.equals(this.controller))
            return;
        this.controller = controller;
        itemCapability = null;
        invalidateCapabilities();
        setChanged();
        sendData();
    }

    @Override
    public BlockPos getController() {
        return isController() ? worldPosition : controller;
    }

    @Override
    public void preventConnectivityUpdate() {
        updateConnectivity = false;
    }

    @Override
    public void notifyMultiUpdated() {
        BlockState state = getBlockState();
        if (level != null && state.getBlock() instanceof SteelSiloBlock) {
            int baseY = (controller == null ? worldPosition : controller).getY();
            boolean bottom = worldPosition.getY() == baseY;
            boolean top = worldPosition.getY() == baseY + height - 1;
            SteelSiloBlock.Part part = bottom && top ? SteelSiloBlock.Part.SINGLE
                : bottom ? SteelSiloBlock.Part.BOTTOM : top ? SteelSiloBlock.Part.TOP : SteelSiloBlock.Part.MIDDLE;
            if (state.getValue(SteelSiloBlock.PART) != part)
                level.setBlock(worldPosition, state.setValue(SteelSiloBlock.PART, part),
                    Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
        }
        totalsDirty = true;
        lastSignal = -1;
        itemCapability = null;
        invalidateCapabilities();
        setChanged();
    }

    @Override
    public Direction.Axis getMainConnectionAxis() {
        return Direction.Axis.Y;
    }

    @Override
    public int getMaxLength(Direction.Axis longAxis, int width) {
        return MAX_HEIGHT;
    }

    @Override
    public int getMaxWidth() {
        return MAX_WIDTH;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public void setHeight(int height) {
        this.height = height;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public void setWidth(int width) {
        this.width = width;
    }

    @Override
    public boolean hasInventory() {
        return true;
    }

    @Override
    public void clearContent() {
        ((ItemStackHandlerAccessor) inventory).create$getStacks().clear();
    }

    // ---- persistence -----------------------------------------------------------------------------------------------

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        BlockPos controllerBefore = controller;
        int prevWidth = width;
        int prevHeight = height;

        updateConnectivity = compound.contains("Uninitialized");
        lastKnownPos = compound.contains("LastKnownPos") ? NBTHelper.readBlockPos(compound, "LastKnownPos") : null;
        controller = compound.contains("Controller") ? NBTHelper.readBlockPos(compound, "Controller") : null;
        if (isController()) {
            width = Math.max(1, compound.getInt("Size"));
            height = Math.max(1, compound.getInt("Length"));
        }

        if (!clientPacket) {
            inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
            recomputeOwnFill();
            totalsDirty = true;
            mayHaveItems = true;
            return;
        }
        if (isController()) {
            totalFill = compound.getInt("TotalFill");
            totalUsed = compound.getInt("TotalUsed");
            totalsDirty = false;
        }
        boolean changeOfController = controllerBefore == null ? controller != null : !controllerBefore.equals(controller);
        if (hasLevel() && (changeOfController || prevWidth != width || prevHeight != height))
            level.setBlocksDirty(getBlockPos(), Blocks.AIR.defaultBlockState(), getBlockState());
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (updateConnectivity)
            compound.putBoolean("Uninitialized", true);
        if (lastKnownPos != null)
            compound.put("LastKnownPos", NbtUtils.writeBlockPos(lastKnownPos));
        if (!isController() && controller != null)
            compound.put("Controller", NbtUtils.writeBlockPos(controller));
        if (isController()) {
            compound.putInt("Size", width);
            compound.putInt("Length", height);
        }
        super.write(compound, registries, clientPacket);
        if (!clientPacket) {
            compound.put("Inventory", inventory.serializeNBT(registries));
        } else if (isController()) {
            ensureTotals();
            compound.putInt("TotalFill", totalFill);
            compound.putInt("TotalUsed", totalUsed);
        }
    }

    // ---- goggles ---------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        SteelSiloBlockEntity ctrl = getControllerBE();
        if (ctrl == null)
            return false;
        String key = "createevenmorerecipes.steel_silo.";
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.steel_silo")));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "size", ctrl.width, ctrl.width, ctrl.height)
            .withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "slots", ctrl.usedSlots(), ctrl.totalSlots(),
            ctrl.percentFull()).withStyle(ChatFormatting.GOLD)));
        return true;
    }

    /** Whether any block of the bottom layer is powered (the outlet stops). */
    public static boolean isPowered(Level level, BlockPos controllerPos, int width) {
        for (int x = 0; x < width; x++)
            for (int z = 0; z < width; z++)
                if (level.hasNeighborSignal(controllerPos.offset(x, 0, z)))
                    return true;
        return false;
    }
}
