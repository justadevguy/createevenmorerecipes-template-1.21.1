package com.more_recipes.even_more_recipes.millworks.gas;

import java.util.List;

import org.jetbrains.annotations.Nullable;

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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * One block of a Gasometer: a vertical column of 1x1 blocks joined by Create's {@link ConnectivityHandler}, each adding
 * {@value #PER_BLOCK} mB of lamp gas (1 to {@value #MAX_HEIGHT} high). The controller (the lowest block) owns the tank; every block
 * exposes it through its fluid capability. The bell rises inside the frame with the fill level (renderer on the controller).
 */
public class GasometerBlockEntity extends SmartBlockEntity implements IMultiBlockEntityContainer.Fluid, IHaveGoggleInformation {

    /** Capacity per block in mB and the tallest column (the info page quotes both). */
    public static final int PER_BLOCK = 16000;
    public static final int MAX_HEIGHT = 8;

    private final GasTank tank = new GasTank(PER_BLOCK, this::onTankChanged);
    protected @Nullable BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int height = 1;
    private boolean syncDirty;
    private int lastComparator = -1;

    /** Client: the bell's smoothed fill (0 to 1) this tick and the last. */
    public float renderFill, lastRenderFill;

    public GasometerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    private void onTankChanged() {
        setChanged();
        syncDirty = true;
    }

    public GasTank tank() {
        return tank;
    }

    /** The fluid handler of the whole column (what every block of it exposes). */
    @Nullable
    public IFluidHandler fluidHandler() {
        GasometerBlockEntity ctrl = getControllerBE();
        return ctrl == null ? null : ctrl.tank;
    }

    public float fillRatio() {
        return tank.getCapacity() == 0 ? 0 : tank.getFluidAmount() / (float) tank.getCapacity();
    }

    public int totalCapacity() {
        return height * PER_BLOCK;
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
        if (level.isClientSide) {
            if (isController()) {
                lastRenderFill = renderFill;
                renderFill += (fillRatio() - renderFill) * 0.15f;
            }
            return;
        }
        if (!isController())
            return;
        if (syncDirty && level.getGameTime() % 10 == Math.floorMod(worldPosition.hashCode(), 10)) {
            syncDirty = false;
            sendData();
            int comparator = net.minecraft.util.Mth.lerpDiscrete(fillRatio(), 0, 15);
            if (comparator != lastComparator) {
                lastComparator = comparator;
                Block block = getBlockState().getBlock();
                for (int y = 0; y < height; y++)
                    level.updateNeighbourForOutputSignal(worldPosition.above(y), block);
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
    public GasometerBlockEntity getControllerBE() {
        if (isController())
            return this;
        if (level == null)
            return null;
        BlockEntity be = level.getBlockEntity(controller);
        return be instanceof GasometerBlockEntity g ? g : null;
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level == null || level.isClientSide())
            return;
        updateConnectivity = true;
        if (!keepContents)
            applyTankSize(1);
        controller = null;
        height = 1;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof GasometerBlock && state.getValue(GasometerBlock.PART) != GasometerBlock.Part.SINGLE)
            level.setBlock(worldPosition, state.setValue(GasometerBlock.PART, GasometerBlock.Part.SINGLE),
                Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
        invalidateCapabilities();
        setChanged();
        sendData();
    }

    private void applyTankSize(int blocks) {
        tank.setCapacity(blocks * PER_BLOCK);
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

    @Override
    public void notifyMultiUpdated() {
        BlockState state = getBlockState();
        if (level != null && state.getBlock() instanceof GasometerBlock) {
            int baseY = (controller == null ? worldPosition : controller).getY();
            boolean bottom = worldPosition.getY() == baseY;
            boolean top = worldPosition.getY() == baseY + height - 1;
            GasometerBlock.Part part = bottom && top ? GasometerBlock.Part.SINGLE
                : bottom ? GasometerBlock.Part.BOTTOM : top ? GasometerBlock.Part.TOP : GasometerBlock.Part.MIDDLE;
            if (state.getValue(GasometerBlock.PART) != part)
                level.setBlock(worldPosition, state.setValue(GasometerBlock.PART, part), Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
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
        return MAX_HEIGHT;
    }

    @Override
    public int getMaxWidth() {
        return 1;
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
        return 1;
    }

    @Override
    public void setWidth(int width) {}

    @Override
    public boolean hasTank() {
        return true;
    }

    @Override
    public int getTankSize(int tank) {
        return PER_BLOCK;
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

    @Override
    public AABB getRenderBoundingBox() {
        return isController() ? new AABB(worldPosition).expandTowards(0, height, 0) : super.getRenderBoundingBox();
    }

    // ---- persistence -----------------------------------------------------------------------------------------------

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        updateConnectivity = compound.contains("Uninitialized");
        lastKnownPos = compound.contains("LastKnownPos") ? NBTHelper.readBlockPos(compound, "LastKnownPos") : null;
        controller = compound.contains("Controller") ? NBTHelper.readBlockPos(compound, "Controller") : null;
        if (isController()) {
            height = Math.max(1, compound.getInt("Height"));
            tank.setCapacity(height * PER_BLOCK);
            tank.readFromNBT(registries, compound.getCompound("TankContent"));
            if (tank.getSpace() < 0)
                tank.drain(-tank.getSpace(), IFluidHandler.FluidAction.EXECUTE);
            if (!clientPacket)
                renderFill = lastRenderFill = fillRatio();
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
            compound.putInt("Height", height);
            compound.put("TankContent", tank.writeToNBT(registries, new CompoundTag()));
        }
        super.write(compound, registries, clientPacket);
    }

    // ---- goggles ---------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        GasometerBlockEntity ctrl = getControllerBE();
        if (ctrl == null)
            return false;
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.gasometer")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.gasometer.size", ctrl.height)
            .withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.gas.tank",
            ctrl.amount(), ctrl.totalCapacity()).withStyle(ChatFormatting.GOLD)));
        if (!ctrl.tank.isEmpty())
            tooltip.add(Component.literal("    ").append(ctrl.tank.getFluid().getHoverName().copy().withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
