package com.more_recipes.even_more_recipes.millworks.water;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import com.more_recipes.even_more_recipes.util.ControllerLookup;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * One block of a Water Tower: a vertical column (1 to {@link #MAX_HEIGHT} blocks, width 1) joined by Create's
 * {@link ConnectivityHandler}; the controller (the lowest block) owns the water tank and does all the work. Water only.
 *
 * <ul>
 * <li>Rain: every {@link #RAIN_INTERVAL} ticks, in rain with open sky above the top block, the tower gains
 * {@code rainFill} mB.</li>
 * <li>Gravity feed: every tick the controller pushes water into the fluid handler below the bottom block (or the first one
 * straight down through air and fluid pipes, at most {@link #FEED_RANGE} blocks): {@code perDrop x drop} mB per tick up to
 * a cap. The target is cached and looked for again every {@link #RESCAN_INTERVAL} ticks and on a neighbour change; a
 * target that takes nothing is left alone for {@link #BACKOFF} ticks.</li>
 * </ul>
 * Numbers quoted in lang text and the JEI page: PER_BLOCK, RAIN, PER_DROP, FEED_CAP (normal and compressed).
 */
public class WaterTowerBlockEntity extends SmartBlockEntity implements IMultiBlockEntityContainer.Fluid, IHaveGoggleInformation {

    public static final int MAX_HEIGHT = 8;
    public static final int PER_BLOCK = 8000;
    public static final int PER_BLOCK_COMPRESSED = 32000;
    public static final int RAIN = 100;
    public static final int RAIN_COMPRESSED = 400;
    public static final int RAIN_INTERVAL = 20;
    public static final int PER_DROP = 20;
    public static final int PER_DROP_COMPRESSED = 50;
    public static final int FEED_CAP = 400;
    public static final int FEED_CAP_COMPRESSED = 2000;
    public static final int FEED_RANGE = 16;
    private static final int RESCAN_INTERVAL = 20;
    private static final int BACKOFF = 10;
    private static final int SYNC_INTERVAL = 10;

    private final boolean compressed;
    private final com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier compressionTier;
    private final int perBlock;
    private final FluidTank tank;
    protected @Nullable BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int height = 1;

    private final int offset;
    private boolean syncDirty;
    private int lastSignal = -1;
    // Controller only: the cached gravity feed target.
    private boolean targetDirty = true;
    private @Nullable BlockPos target;
    private int drop;
    private long nextScan;
    private long resumeTime;

    public WaterTowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        this.compressionTier = com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.tierOf(compressed, state);
        this.perBlock = compressionTier.tanks(compressed ? PER_BLOCK_COMPRESSED : PER_BLOCK);
        this.offset = Math.floorMod(pos.hashCode(), RAIN_INTERVAL);
        this.tank = new FluidTank(perBlock, stack -> stack.getFluid() == Fluids.WATER) {
            @Override
            protected void onContentsChanged() {
                syncDirty = true;
                setChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    // ---- numbers -------------------------------------------------------------------------------------------------

    private int rainFill() {
        return compressed ? compressionTier.batch(RAIN_COMPRESSED) : RAIN;
    }

    private int feedPerDrop() {
        return compressed ? compressionTier.batch(PER_DROP_COMPRESSED) : PER_DROP;
    }

    private int feedCap() {
        return compressed ? compressionTier.batch(FEED_CAP_COMPRESSED) : FEED_CAP;
    }

    // ---- tank ----------------------------------------------------------------------------------------------------

    /** The tank of the whole column (the controller's), or this block's own while it has no controller. */
    public FluidTank tank() {
        WaterTowerBlockEntity ctrl = getControllerBE();
        return ctrl == null ? tank : ctrl.tank;
    }

    @Nullable
    public IFluidHandler fluidHandler() {
        return tank();
    }

    /** Controller: comparator output, 0 to 15. */
    public int signal() {
        return Mth.lerpDiscrete(tank.getFluidAmount() / (float) Math.max(1, tank.getCapacity()), 0, 15);
    }

    public int percentFull() {
        return (int) (tank.getFluidAmount() * 100L / Math.max(1, tank.getCapacity()));
    }

    public int amount() {
        return tank.getFluidAmount();
    }

    public int capacity() {
        return tank.getCapacity();
    }

    public int towerHeight() {
        return height;
    }

    public void markTargetDirty() {
        WaterTowerBlockEntity ctrl = getControllerBE();
        if (ctrl != null)
            ctrl.targetDirty = true;
    }

    // ---- tick ----------------------------------------------------------------------------------------------------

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

        if (time % RAIN_INTERVAL == offset && level.isRaining()
            && level.isRainingAt(worldPosition.above(height))) {
            tank.fill(new FluidStack(Fluids.WATER, rainFill()), IFluidHandler.FluidAction.EXECUTE);
        }

        if (!tank.isEmpty() && time >= resumeTime)
            feed(time);

        if (syncDirty && time % SYNC_INTERVAL == offset % SYNC_INTERVAL) {
            syncDirty = false;
            sendData();
            int signal = signal();
            if (signal != lastSignal) {
                lastSignal = signal;
                Block block = getBlockState().getBlock();
                for (int y = 0; y < height; y++)
                    level.updateNeighbourForOutputSignal(worldPosition.above(y), block);
            }
        }
    }

    /** Gravity feed: pushes water into the cached target below. */
    private void feed(long time) {
        if (targetDirty || time >= nextScan) {
            targetDirty = false;
            nextScan = time + RESCAN_INTERVAL;
            scan();
        }
        if (target == null)
            return;
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, target, Direction.UP);
        if (handler == null) {
            target = null;
            return;
        }
        int rate = Math.min(feedCap(), feedPerDrop() * drop);
        FluidStack offer = tank.drain(rate, IFluidHandler.FluidAction.SIMULATE);
        if (offer.isEmpty())
            return;
        int accepted = handler.fill(offer, IFluidHandler.FluidAction.EXECUTE);
        if (accepted > 0)
            tank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
        else
            resumeTime = time + BACKOFF;
    }

    /** Finds the fluid handler below the bottom block, looking through air and fluid pipes. */
    private void scan() {
        target = null;
        BlockPos.MutableBlockPos cursor = worldPosition.mutable();
        for (int i = 0; i < FEED_RANGE; i++) {
            cursor.move(Direction.DOWN);
            if (!level.isLoaded(cursor))
                return;
            BlockState state = level.getBlockState(cursor);
            if (state.hasBlockEntity() && level.getCapability(Capabilities.FluidHandler.BLOCK, cursor, Direction.UP) != null) {
                target = cursor.immutable();
                drop = i + 1;
                return;
            }
            Block block = state.getBlock();
            boolean passable = state.isAir() || block instanceof FluidPipeBlock || block instanceof GlassFluidPipeBlock
                || block instanceof EncasedPipeBlock;
            if (!passable)
                return;
        }
    }

    // ---- multiblock ----------------------------------------------------------------------------------------------

    @Override
    public BlockPos getLastKnownPos() {
        return lastKnownPos;
    }

    @Override
    public boolean isController() {
        return controller == null || worldPosition.equals(controller);
    }

    @Override
    public WaterTowerBlockEntity getControllerBE() {
        return ControllerLookup.of(this, isController(), controller, WaterTowerBlockEntity.class);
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
        targetDirty = true;
        lastSignal = -1;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof WaterTowerBlock && state.getValue(WaterTowerBlock.PART) != WaterTowerBlock.Part.SINGLE)
            level.setBlock(worldPosition, state.setValue(WaterTowerBlock.PART, WaterTowerBlock.Part.SINGLE),
                Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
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
        if (level != null && state.getBlock() instanceof WaterTowerBlock) {
            int baseY = (controller == null ? worldPosition : controller).getY();
            boolean bottom = worldPosition.getY() == baseY;
            boolean top = worldPosition.getY() == baseY + height - 1;
            WaterTowerBlock.Part part = bottom && top ? WaterTowerBlock.Part.SINGLE
                : bottom ? WaterTowerBlock.Part.BOTTOM : top ? WaterTowerBlock.Part.TOP : WaterTowerBlock.Part.MIDDLE;
            if (state.getValue(WaterTowerBlock.PART) != part)
                level.setBlock(worldPosition, state.setValue(WaterTowerBlock.PART, part),
                    Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
        }
        targetDirty = true;
        lastSignal = -1;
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
        return perBlock;
    }

    @Override
    public void setTankSize(int tank, int blocks) {
        applyTankSize(blocks);
    }

    private void applyTankSize(int blocks) {
        tank.setCapacity(blocks * perBlock);
        int overflow = tank.getFluidAmount() - tank.getCapacity();
        if (overflow > 0)
            tank.drain(overflow, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public IFluidTank getTank(int tank) {
        return this.tank;
    }

    @Override
    public FluidStack getFluid(int tank) {
        return this.tank.getFluid().copy();
    }

    // ---- persistence ---------------------------------------------------------------------------------------------

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        updateConnectivity = compound.contains("Uninitialized");
        lastKnownPos = compound.contains("LastKnownPos") ? NBTHelper.readBlockPos(compound, "LastKnownPos") : null;
        controller = compound.contains("Controller") ? NBTHelper.readBlockPos(compound, "Controller") : null;
        if (isController())
            height = Math.max(1, compound.getInt("Length"));
        tank.setCapacity((isController() ? height : 1) * perBlock);
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        if (tank.getFluidAmount() > tank.getCapacity())
            tank.drain(tank.getFluidAmount() - tank.getCapacity(), IFluidHandler.FluidAction.EXECUTE);
        targetDirty = true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (updateConnectivity)
            compound.putBoolean("Uninitialized", true);
        if (lastKnownPos != null)
            compound.put("LastKnownPos", NbtUtils.writeBlockPos(lastKnownPos));
        if (!isController() && controller != null)
            compound.put("Controller", NbtUtils.writeBlockPos(controller));
        if (isController())
            compound.putInt("Length", height);
        super.write(compound, registries, clientPacket);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    // ---- goggles -------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        WaterTowerBlockEntity ctrl = getControllerBE();
        if (ctrl == null)
            return false;
        String key = "createevenmorerecipes.millworks.water_tower.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        compressionTier.addGoggleLine(tooltip);
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "height", ctrl.height)
            .withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "water", ctrl.amount(), ctrl.capacity(),
            ctrl.percentFull()).withStyle(ChatFormatting.AQUA)));
        return true;
    }
}
