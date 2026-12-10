package com.more_recipes.even_more_recipes.oilworks.offshore;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Oil Skimmer: while it turns at {@value #MIN_RPM} RPM or more it removes one oil source block (Oil Slick, Crude Oil,
 * Bitumen or Heavy Crude) from the {@value #RADIUS}-block radius 9x9 of its own layer, nearest first, every
 * {@value #INTERVAL} ticks, into a 4000 mB drain-only tank (1000 mB per block; the tank holds one kind at a time).
 */
public class OilSkimmerBlockEntity extends KineticBlockEntity {

    public static final int CAPACITY = 4000;
    public static final int INTERVAL = 20;
    public static final int RADIUS = 4;
    public static final float MIN_RPM = 16f;
    public static final double STRESS_IMPACT = 4;
    public static final String KEY = "createevenmorerecipes.oilworks.skimmer.";

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> skimmable(stack.getFluid())) {
        @Override
        protected void onContentsChanged() {
            tankDirty = true;
            setChanged();
        }
    };
    private final IFluidHandler drainOnly = new DrainOnly();
    private boolean tankDirty;
    private int cooldown;

    public OilSkimmerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The source fluids a Skimmer takes. */
    public static boolean skimmable(Fluid fluid) {
        return fluid == ExpansionFluids.OIL_SLICK.source().get() || fluid == ExpansionFluids.CRUDE_OIL.source().get()
            || fluid == ExpansionFluids.BITUMEN.source().get() || fluid == ExpansionFluids.HEAVY_CRUDE.source().get();
    }

    public FluidTank tank() {
        return tank;
    }

    public IFluidHandler fluidHandler() {
        return drainOnly;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server)) 
            return;
        if (tankDirty && server.getGameTime() % 10 == 0) {
            tankDirty = false;
            sendData();
        }
        if (Math.abs(getSpeed()) < MIN_RPM || tank.getSpace() < 1000)
            return;
        if (++cooldown < INTERVAL)
            return;
        cooldown = 0;
        skim(server);
    }

    /** Takes one source block; returns true if one was taken. */
    public boolean skim(ServerLevel server) {
        for (int r = 0; r <= RADIUS; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r)
                        continue;
                    BlockPos pos = worldPosition.offset(dx, 0, dz);
                    BlockState state = server.getBlockState(pos);
                    FluidState fluid = state.getFluidState();
                    if (!(state.getBlock() instanceof LiquidBlock) || !fluid.isSource() || !skimmable(fluid.getType()))
                        continue;
                    FluidStack stack = new FluidStack(fluid.getType(), 1000);
                    if (tank.fill(stack, IFluidHandler.FluidAction.SIMULATE) < 1000)
                        continue;
                    tank.fill(stack, IFluidHandler.FluidAction.EXECUTE);
                    server.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        if (getSpeed() != 0 && Math.abs(getSpeed()) < MIN_RPM)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "slow", (int) MIN_RPM).withStyle(ChatFormatting.RED)));
        else if (tank.getSpace() < 1000)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "full").withStyle(ChatFormatting.RED)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("Cooldown", cooldown);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        cooldown = compound.getInt("Cooldown");
        super.read(compound, registries, clientPacket);
    }

    /** Pipes and pumps take oil out; nothing goes in. */
    private final class DrainOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return tank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return tank.drain(maxDrain, action);
        }
    }
}
