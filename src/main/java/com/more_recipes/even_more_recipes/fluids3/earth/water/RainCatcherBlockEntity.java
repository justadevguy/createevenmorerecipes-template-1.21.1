package com.more_recipes.even_more_recipes.fluids3.earth.water;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids3.Tiered;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthTank;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Rain Catcher: every {@value #INTERVAL} ticks, with the sky open above it and rain falling on it, it adds
 * {@value #RATE} mB of Rain Water ({@value #STORM_FACTOR}x in a thunderstorm) to a {@value #CAPACITY} mB drain-only tank.
 */
public class RainCatcherBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, CompressedMachine {

    public static final String KEY = "createevenmorerecipes.fluids3.water.";
    public static final int CAPACITY = 4000;
    public static final int INTERVAL = 20;
    public static final int RATE = 20;
    public static final int STORM_FACTOR = 2;

    public enum Status { BLOCKED, DRY, RAINING, STORM }

    /** 1, or {@link Tiered#FACTOR} for the Compressed twin: tanks and output. */
    private final int scale = Tiered.scale(getBlockState());
    private final FluidTank tank = new FluidTank(CAPACITY * scale, stack -> stack.getFluid() == Fluids3.RAIN_WATER.source().get()) {
        @Override
        protected void onContentsChanged() {
            tankDirty = true;
            setChanged();
        }
    };
    private final IFluidHandler handler = new EarthTank(tank);
    private boolean tankDirty;
    private Status status = Status.DRY;

    public RainCatcherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public boolean isCompressed() {
        return scale > 1;
    }

    public FluidTank tank() {
        return tank;
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        long now = server.getGameTime();
        if (tankDirty && now % 10 == 0) {
            tankDirty = false;
            sendData();
        }
        if ((now + worldPosition.asLong()) % INTERVAL != 0)
            return;
        BlockPos above = worldPosition.above();
        Status next = !server.canSeeSky(above) ? Status.BLOCKED
            : !server.isRainingAt(above) ? Status.DRY
            : server.isThundering() ? Status.STORM : Status.RAINING;
        if (next == Status.RAINING || next == Status.STORM)
            tank.fill(new FluidStack(Fluids3.RAIN_WATER.source().get(), amount(next) * scale), IFluidHandler.FluidAction.EXECUTE);
        if (next != status) {
            status = next;
            setChanged();
            sendData();
        }
    }

    /** mB added per interval in a status. */
    public static int amount(Status status) {
        return status == Status.STORM ? RATE * STORM_FACTOR : status == Status.RAINING ? RATE : 0;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        compressionTier().addGoggleLine(tooltip);
        ChatFormatting colour = switch (status) {
            case BLOCKED -> ChatFormatting.RED;
            case DRY -> ChatFormatting.GRAY;
            case RAINING -> ChatFormatting.AQUA;
            case STORM -> ChatFormatting.BLUE;
        };
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "rain." + status.name().toLowerCase(java.util.Locale.ROOT),
            amount(status) * scale).withStyle(colour)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Status", status.ordinal());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        status = Status.values()[Math.max(0, Math.min(tag.getInt("Status"), Status.values().length - 1))];
    }
}
