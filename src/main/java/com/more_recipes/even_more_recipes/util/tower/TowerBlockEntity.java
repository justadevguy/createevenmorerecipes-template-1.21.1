package com.more_recipes.even_more_recipes.util.tower;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.util.ControllerLookup;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The shared half of a connected tank or store, joined by Create's {@link ConnectivityHandler}. Every block type has its own
 * {@code BlockEntityType}, so only equal blocks join. The controller is the lowest corner.
 */
public abstract class TowerBlockEntity extends SmartBlockEntity implements IMultiBlockEntityContainer, IHaveGoggleInformation {

    protected BlockPos controller;
    protected BlockPos lastKnownPos;
    protected int width = 1;
    protected int height = 1;
    protected boolean updateConnectivity = true;
    protected boolean syncDirty;
    private int lastComparator = -1;

    protected TowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TowerSpec spec() {
        return ((TowerBlock<?>) getBlockState().getBlock()).spec();
    }

    /** 0 to 1, asked of the controller. */
    public abstract float fillRatio();

    /** A click with an item on any block of the tank. */
    public abstract ItemInteractionResult click(ItemStack stack, Player player, InteractionHand hand);

    /** Called before this block is removed: what only this block holds falls out. */
    public void dropOwnContents() {}

    /** The contents line or lines of the goggle overlay, asked of the controller. */
    protected abstract void addContents(List<Component> tooltip);

    /** The structure changed: forget any cached view. */
    protected void onShapeChanged() {}

    protected abstract void writeContents(CompoundTag compound, HolderLookup.Provider registries);

    protected abstract void readContents(CompoundTag compound, HolderLookup.Provider registries);

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int blocks() {
        return width * width * height;
    }

    /** The other blocks of this structure, this one first. Asked of the controller. */
    public <T extends TowerBlockEntity> List<T> parts(Class<T> type) {
        List<T> found = new ArrayList<>();
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                for (int z = 0; z < width; z++) {
                    BlockEntity be = level.getBlockEntity(worldPosition.offset(x, y, z));
                    if (type.isInstance(be) && be.getType() == getType() && !be.isRemoved())
                        found.add(type.cast(be));
                }
        return found;
    }

    public void updateConnectivity() {
        updateConnectivity = false;
        if (level == null || level.isClientSide() || !isController())
            return;
        ConnectivityHandler.formMulti(this);
    }

    public void contentsChanged() {
        TowerBlockEntity ctrl = getControllerBE();
        if (ctrl != null)
            ctrl.syncDirty = true;
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (lastKnownPos == null)
            lastKnownPos = getBlockPos();
        else if (!lastKnownPos.equals(worldPosition)) {
            removeController(true);
            lastKnownPos = worldPosition;
            return;
        }
        if (updateConnectivity)
            updateConnectivity();
        if (level.isClientSide || !isController())
            return;
        if (syncDirty && level.getGameTime() % 10 == Math.floorMod(worldPosition.hashCode(), 10)) {
            syncDirty = false;
            sendData();
            int comparator = Mth.lerpDiscrete(fillRatio(), 0, 15);
            if (comparator != lastComparator) {
                lastComparator = comparator;
                Block block = getBlockState().getBlock();
                for (int y = 0; y < height; y++)
                    for (int x = 0; x < width; x++)
                        for (int z = 0; z < width; z++)
                            level.updateNeighbourForOutputSignal(worldPosition.offset(x, y, z), block);
            }
        }
    }

    @Override
    public BlockPos getLastKnownPos() {
        return lastKnownPos;
    }

    @Override
    public boolean isController() {
        return controller == null || worldPosition.equals(controller);
    }

    @Override
    @SuppressWarnings("unchecked")
    public TowerBlockEntity getControllerBE() {
        return ControllerLookup.of(this, isController(), controller, TowerBlockEntity.class);
    }

    @Override
    public BlockPos getController() {
        return isController() ? worldPosition : controller;
    }

    @Override
    public void setController(BlockPos controller) {
        if (level != null && level.isClientSide && !isVirtual())
            return;
        if (controller.equals(this.controller))
            return;
        this.controller = controller;
        onShapeChanged();
        invalidateCapabilities();
        setChanged();
        sendData();
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level == null || level.isClientSide())
            return;
        updateConnectivity = true;
        controller = null;
        width = 1;
        height = 1;
        onShapeChanged();
        setPart(TowerBlock.Part.SINGLE);
        invalidateCapabilities();
        setChanged();
        sendData();
    }

    private void setPart(TowerBlock.Part part) {
        BlockState state = getBlockState();
        if (state.getBlock() instanceof TowerBlock<?> && state.getValue(TowerBlock.PART) != part)
            level.setBlock(worldPosition, state.setValue(TowerBlock.PART, part), Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
    }

    @Override
    public void preventConnectivityUpdate() {
        updateConnectivity = false;
    }

    @Override
    public void notifyMultiUpdated() {
        if (level != null) {
            int dy = worldPosition.getY() - getController().getY();
            boolean bottom = dy == 0;
            boolean top = dy == height - 1;
            setPart(bottom && top ? TowerBlock.Part.SINGLE
                : bottom ? TowerBlock.Part.BOTTOM : top ? TowerBlock.Part.TOP : TowerBlock.Part.MIDDLE);
        }
        lastComparator = -1;
        syncDirty = true;
        onShapeChanged();
        invalidateCapabilities();
        setChanged();
    }

    @Override
    public Direction.Axis getMainConnectionAxis() {
        return Direction.Axis.Y;
    }

    @Override
    public int getMaxLength(Direction.Axis longAxis, int width) {
        return longAxis == Direction.Axis.Y ? spec().height() : spec().width();
    }

    @Override
    public int getMaxWidth() {
        return spec().width();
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
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        updateConnectivity = compound.contains("Uninitialized");
        lastKnownPos = compound.contains("LastKnownPos") ? NBTHelper.readBlockPos(compound, "LastKnownPos") : null;
        controller = compound.contains("Controller") ? NBTHelper.readBlockPos(compound, "Controller") : null;
        if (isController()) {
            width = Math.max(1, compound.getInt("Width"));
            height = Math.max(1, compound.getInt("Height"));
        }
        readContents(compound, registries);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (updateConnectivity)
            compound.putBoolean("Uninitialized", true);
        if (lastKnownPos != null)
            compound.put("LastKnownPos", NbtUtils.writeBlockPos(lastKnownPos));
        if (!isController())
            compound.put("Controller", NbtUtils.writeBlockPos(controller));
        else {
            compound.putInt("Width", width);
            compound.putInt("Height", height);
        }
        writeContents(compound, registries);
        super.write(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        TowerBlockEntity ctrl = getControllerBE();
        if (ctrl == null)
            return false;
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.tower.size",
            ctrl.width, ctrl.width, ctrl.height).withStyle(ChatFormatting.GRAY)));
        ctrl.addContents(tooltip);
        return true;
    }
}
