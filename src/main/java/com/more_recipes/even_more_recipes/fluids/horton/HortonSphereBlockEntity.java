package com.more_recipes.even_more_recipes.fluids.horton;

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
 * One block of a Horton Sphere: a 2x2 or 3x3 footprint, 1 to {@value #MAX_HEIGHT} high, joined by Create's
 * {@link ConnectivityHandler}. Each block adds {@value #PER_BLOCK} mB; the controller (the lowest corner) owns the one tank,
 * which holds a single gas ({@link FluidHazards#isGas}) and refuses every other fluid. Every block exposes the tank through its
 * fluid capability. The item keeps no fluid.
 */
public class HortonSphereBlockEntity extends SmartBlockEntity implements IMultiBlockEntityContainer.Fluid, IHaveGoggleInformation {

    /** Capacity per block in mB, the widest footprint and the tallest sphere (the info page quotes them). */
    public static final int PER_BLOCK = 64_000;
    public static final int MAX_WIDTH = 3;
    public static final int MAX_HEIGHT = 3;

    private final FluidTank tank = new FluidTank(PER_BLOCK, FluidHazards::isGas) {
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

    public HortonSphereBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public FluidTank tank() {
        return tank;
    }

    /** The fluid handler of the whole sphere (what every block of it exposes). */
    @Nullable
    public IFluidHandler fluidHandler() {
        HortonSphereBlockEntity ctrl = getControllerBE();
        return ctrl == null ? null : ctrl.tank;
    }

    public float fillRatio() {
        return tank.getCapacity() == 0 ? 0 : tank.getFluidAmount() / (float) tank.getCapacity();
    }

    public int blocks() {
        return width * width * height;
    }

    public int totalCapacity() {
        return blocks() * PER_BLOCK;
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
    public HortonSphereBlockEntity getControllerBE() {
        if (isController())
            return this;
        if (level == null)
            return null;
        BlockEntity be = level.getBlockEntity(controller);
        return be instanceof HortonSphereBlockEntity h ? h : null;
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
        if (state.getBlock() instanceof HortonSphereBlock)
            setShape(state, HortonSphereBlock.Part.SINGLE, HortonSphereBlock.Column.SINGLE, Direction.NORTH,
                Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
        invalidateCapabilities();
        setChanged();
        sendData();
    }

    private void setShape(BlockState state, HortonSphereBlock.Part part, HortonSphereBlock.Column column, Direction facing,
                          int flags) {
        BlockState next = state.setValue(HortonSphereBlock.PART, part).setValue(HortonSphereBlock.COLUMN, column)
            .setValue(HortonSphereBlock.FACING, facing);
        if (next != state)
            level.setBlock(worldPosition, next, flags);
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

    /** Works out which model this block gets from its place in the sphere (the controller is the lowest corner). */
    @Override
    public void notifyMultiUpdated() {
        BlockState state = getBlockState();
        if (level != null && state.getBlock() instanceof HortonSphereBlock) {
            BlockPos origin = controller == null ? worldPosition : controller;
            int dx = worldPosition.getX() - origin.getX();
            int dy = worldPosition.getY() - origin.getY();
            int dz = worldPosition.getZ() - origin.getZ();
            boolean bottom = dy == 0;
            boolean top = dy == height - 1;
            HortonSphereBlock.Part part = bottom && top ? HortonSphereBlock.Part.SINGLE
                : bottom ? HortonSphereBlock.Part.BOTTOM : top ? HortonSphereBlock.Part.TOP : HortonSphereBlock.Part.MIDDLE;
            boolean west = dx == 0, east = dx == width - 1, north = dz == 0, south = dz == width - 1;
            int exposed = (west ? 1 : 0) + (east ? 1 : 0) + (north ? 1 : 0) + (south ? 1 : 0);
            HortonSphereBlock.Column column;
            Direction facing = Direction.NORTH;
            if (exposed >= 4) {
                column = HortonSphereBlock.Column.SINGLE;
            } else if (exposed == 2) {
                column = HortonSphereBlock.Column.CORNER;
                // facing = the exposed side whose clockwise neighbour (N -> E -> S -> W) is exposed too
                facing = north && east ? Direction.NORTH : east && south ? Direction.EAST
                    : south && west ? Direction.SOUTH : Direction.WEST;
            } else if (exposed == 1) {
                column = HortonSphereBlock.Column.EDGE;
                facing = north ? Direction.NORTH : east ? Direction.EAST : south ? Direction.SOUTH : Direction.WEST;
            } else {
                column = HortonSphereBlock.Column.CENTER;
            }
            setShape(state, part, column, facing, Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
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
            tank.setCapacity(blocks() * PER_BLOCK);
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
        HortonSphereBlockEntity ctrl = getControllerBE();
        if (ctrl == null)
            return false;
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.horton_sphere")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fluids.horton.size",
            ctrl.width, ctrl.width, ctrl.height).withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fluids.horton.tank",
            ctrl.amount(), ctrl.totalCapacity()).withStyle(ChatFormatting.GOLD)));
        tooltip.add(Component.literal("    ").append(ctrl.tank.isEmpty()
            ? Component.translatable("createevenmorerecipes.fluids.horton.empty").withStyle(ChatFormatting.DARK_GRAY)
            : ctrl.tank.getFluid().getHoverName().copy().withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
