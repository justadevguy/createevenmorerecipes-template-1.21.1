package com.more_recipes.even_more_recipes.fluids2.cask;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;

import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One block of a Large Cask: a 1x1 to 3x3 footprint, 1 to 3 high, joined by Create's {@link ConnectivityHandler}
 * (the full 3x3x3 holds 36,000 mB per tank, {@value #PER_BLOCK_THIRDS}/3 mB per block, and ages 25% faster). The controller
 * (the lowest corner) owns the one {@link CaskCore}; every block exposes it through its capabilities. When blocks join,
 * their contents move into the controller (fluids that do not merge are lost, items that do not fit drop).
 */
public class LargeCaskBlockEntity extends CaskBlockEntity implements IMultiBlockEntityContainer {

    /** Capacity of one block is this / 3 mB (a full 27-block cask holds 36,000 mB per tank). */
    public static final int PER_BLOCK_THIRDS = 4000;
    public static final int MAX_WIDTH = 3;
    public static final int MAX_HEIGHT = 3;
    /** Aging speed in percent (the quoted "25% faster"). */
    public static final int LARGE_SPEED_PERCENT = 125;

    protected @Nullable BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int width = 1;
    protected int height = 1;

    public LargeCaskBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        ownCore().setCapacity(capacityFor(1));
    }

    public static int capacityFor(int blocks) {
        return blocks * PER_BLOCK_THIRDS / 3;
    }

    public int blocks() {
        return width * width * height;
    }

    @Override
    public CaskCore core() {
        if (isController())
            return ownCore();
        LargeCaskBlockEntity ctrl = getControllerBE();
        return ctrl == null ? ownCore() : ctrl.ownCore();
    }

    @Override
    public float speed() {
        return LARGE_SPEED_PERCENT / 100f;
    }

    @Override
    protected boolean ticksCore() {
        return isController();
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
    public LargeCaskBlockEntity getControllerBE() {
        if (isController())
            return this;
        if (level == null)
            return null;
        BlockEntity be = level.getBlockEntity(controller);
        return be instanceof LargeCaskBlockEntity cask ? cask : null;
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level == null || level.isClientSide())
            return;
        updateConnectivity = true;
        controller = null;
        width = 1;
        height = 1;
        if (!keepContents)
            ownCore().setCapacity(capacityFor(1));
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
        // a block joining a cask hands its contents to the new controller
        if (level != null && !controller.equals(worldPosition) && level.getBlockEntity(controller) instanceof LargeCaskBlockEntity ctrl
            && ctrl != this) {
            for (ItemStack left : ctrl.ownCore().absorb(ownCore()))
                Block.popResource(level, worldPosition, left);
        }
        this.controller = controller;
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
        if (isController())
            applySize();
        invalidateCapabilities();
        dirty = true;
        setChanged();
    }

    private void applySize() {
        ownCore().setCapacity(capacityFor(blocks()));
    }

    @Override
    public Direction.Axis getMainConnectionAxis() {
        return Direction.Axis.Y;
    }

    @Override
    public int getMaxLength(Direction.Axis longAxis, int width) {
        return longAxis == Direction.Axis.Y ? MAX_HEIGHT : MAX_WIDTH;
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

    // ---- persistence ---------------------------------------------------------------------------------------------

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        updateConnectivity = compound.contains("Uninitialized");
        lastKnownPos = compound.contains("LastKnownPos") ? NBTHelper.readBlockPos(compound, "LastKnownPos") : null;
        controller = compound.contains("Controller") ? NBTHelper.readBlockPos(compound, "Controller") : null;
        if (isController()) {
            width = Math.max(1, compound.getInt("Width"));
            height = Math.max(1, compound.getInt("Height"));
        }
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
            compound.putInt("Width", width);
            compound.putInt("Height", height);
        }
        super.write(compound, registries, clientPacket);
    }
}
