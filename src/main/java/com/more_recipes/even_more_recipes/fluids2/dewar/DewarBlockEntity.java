package com.more_recipes.even_more_recipes.fluids2.dewar;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.mechanics.FluidHazards;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * One block of a Cryo Dewar: a 1x1 to 3x3 footprint, 1 to {@value #MAX_HEIGHT} high, joined by Create's
 * {@link ConnectivityHandler}. Each block adds {@code perBlock} mB (32,000 Steel, 128,000 Compressed); the controller (the lowest
 * corner) owns the one tank, which holds a single gas or cryogenic fluid and refuses every other. Every block exposes the tank
 * through its fluid capability. The item keeps no fluid.
 */
public class DewarBlockEntity extends SmartBlockEntity implements IMultiBlockEntityContainer.Fluid, IHaveGoggleInformation {

    /** The widest footprint and the tallest dewar (the info page quotes them). */
    public static final int MAX_WIDTH = 3;
    public static final int MAX_HEIGHT = 4;

    /** Gases and cryogenic liquids only. */
    public static boolean accepts(FluidStack stack) {
        return FluidHazards.isGas(stack) || FluidHazards.isCryogenic(stack);
    }

    private final int perBlock;
    private final FluidTank tank = new FluidTank(0, DewarBlockEntity::accepts) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            syncDirty = true;
        }
    };
    protected @Nullable BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int width = 1;
    protected int height = 1;
    private boolean syncDirty;
    private int lastComparator = -1;

    public DewarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int perBlock) {
        super(type, pos, state);
        this.perBlock = perBlock;
        tank.setCapacity(perBlock);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public FluidTank tank() {
        return tank;
    }

    /** The fluid handler of the whole dewar (what every block of it exposes). */
    @Nullable
    public IFluidHandler fluidHandler() {
        DewarBlockEntity ctrl = getControllerBE();
        return ctrl == null ? null : ctrl.tank;
    }

    public float fillRatio() {
        return tank.getCapacity() == 0 ? 0 : tank.getFluidAmount() / (float) tank.getCapacity();
    }

    public int blocks() {
        return width * width * height;
    }

    public int totalCapacity() {
        return blocks() * perBlock;
    }

    public int amount() {
        return tank.getFluidAmount();
    }

    public int percent() {
        return (int) (tank.getFluidAmount() * 100L / Math.max(1, tank.getCapacity()));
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

    @SuppressWarnings("unchecked")
    @Override
    public DewarBlockEntity getControllerBE() {
        if (isController())
            return this;
        if (level == null)
            return null;
        BlockEntity be = level.getBlockEntity(controller);
        return be instanceof DewarBlockEntity h ? h : null;
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level == null || level.isClientSide())
            return;
        updateConnectivity = true;
        if (!keepContents)
            applyTankSize(1);
        controller = null;
        width = 1;
        height = 1;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof DewarBlock)
            setShape(state, DewarBlock.Part.SINGLE, Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
        invalidateCapabilities();
        setChanged();
        sendData();
    }

    private void setShape(BlockState state, DewarBlock.Part part, int flags) {
        BlockState next = state.setValue(DewarBlock.PART, part);
        if (next != state)
            level.setBlock(worldPosition, next, flags);
    }

    private void applyTankSize(int blocks) {
        tank.setCapacity(blocks * perBlock);
        int overflow = tank.getFluidAmount() - tank.getCapacity();
        if (overflow > 0)
            tank.drain(overflow, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public void setController(BlockPos controller) {
        if (level != null && level.isClientSide && !isVirtual())
            return;
        if (controller.equals(this.controller))
            return;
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

    /** Works out which model this block gets from its place in the stack (the controller is the lowest corner). */
    @Override
    public void notifyMultiUpdated() {
        BlockState state = getBlockState();
        if (level != null && state.getBlock() instanceof DewarBlock) {
            BlockPos origin = controller == null ? worldPosition : controller;
            int dy = worldPosition.getY() - origin.getY();
            boolean bottom = dy == 0;
            boolean top = dy == height - 1;
            DewarBlock.Part part = bottom && top ? DewarBlock.Part.SINGLE
                : bottom ? DewarBlock.Part.BOTTOM : top ? DewarBlock.Part.TOP : DewarBlock.Part.MIDDLE;
            setShape(state, part, Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
        }
        lastComparator = -1;
        syncDirty = true;
        invalidateCapabilities();
        setChanged();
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

    @Override
    public boolean hasTank() {
        return true;
    }

    @Override
    public int getTankSize(int tank) {
        return perBlock;
    }

    @Override
    public void setTankSize(int tank, int blocks) {
        applyTankSize(blocks);
    }

    @Override
    public IFluidTank getTank(int tank) {
        return this.tank;
    }

    @Override
    public FluidStack getFluid(int tank) {
        return this.tank.getFluid().copy();
    }

    // ---- persistence -----------------------------------------------------------------------------------------------

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        updateConnectivity = compound.contains("Uninitialized");
        lastKnownPos = compound.contains("LastKnownPos") ? NBTHelper.readBlockPos(compound, "LastKnownPos") : null;
        controller = compound.contains("Controller") ? NBTHelper.readBlockPos(compound, "Controller") : null;
        if (isController()) {
            width = Math.max(1, compound.getInt("Width"));
            height = Math.max(1, compound.getInt("Height"));
            tank.setCapacity(blocks() * perBlock);
            tank.readFromNBT(registries, compound.getCompound("TankContent"));
            if (tank.getSpace() < 0)
                tank.drain(-tank.getSpace(), IFluidHandler.FluidAction.EXECUTE);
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
            compound.put("TankContent", tank.writeToNBT(registries, new CompoundTag()));
        }
        super.write(compound, registries, clientPacket);
    }

    // ---- goggles ---------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        DewarBlockEntity ctrl = getControllerBE();
        if (ctrl == null)
            return false;
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.dewar.size",
            ctrl.width, ctrl.width, ctrl.height).withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.dewar.tank",
            ctrl.amount(), ctrl.totalCapacity()).withStyle(ChatFormatting.GOLD)));
        tooltip.add(Component.literal("    ").append(ctrl.tank.isEmpty()
            ? Component.translatable("createevenmorerecipes.dewar.empty").withStyle(ChatFormatting.DARK_GRAY)
            : ctrl.tank.getFluid().getHoverName().copy().withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
