package com.more_recipes.even_more_recipes.fluids3.power;

import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import com.more_recipes.even_more_recipes.industry5.RotorHost;
import com.more_recipes.even_more_recipes.industry5.RotorSlot;

/**
 * A generator that turns a piped-in fluid into rotation: the Hydro Turbine, the Binary-Cycle Turbine and the Redox Discharger.
 * Every {@value #STEP} ticks (a step) it drains {@link Draw#intake()} mB from the input tank and puts {@link Draw#returned()} mB of
 * the spent fluid into the output tank (the step is skipped, and the shaft stops, while the output tank has no room), and spins at
 * {@link #rpm()} with the stress capacity of its block times {@link Draw#factor()} (times the boost, if the optional boost tank
 * paid its fee this step). A redstone signal stops it. Pipes fill the input and boost tanks and drain the output tank.
 */
public abstract class TankGeneratorBlockEntity extends GeneratingKineticBlockEntity implements CompressedMachine, RotorHost {

    public static final int STEP = 20;
    public static final int CAPACITY = 4000;
    public static final String KEY = "createevenmorerecipes.fluids3.power.";

    public enum Status { IDLE, RUNNING, POWERED, OUTPUT_FULL }

    /**
     * What one step takes and gives.
     *
     * @param intake mB drained from the input tank
     * @param returned the spent fluid
     * @param returnedAmount mB of it put into the output tank
     * @param factor stress capacity factor of this fluid (1 = the block's capacity)
     */
    public record Draw(int intake, Fluid returned, int returnedAmount, float factor) {}

    /** 1, or {@link Tiered#FACTOR} for the Compressed twin: tanks, draw and returned amounts (the block's capacity is registered times it). */
    protected final int scale = Tiered.scale(getBlockState());
    /** Tank multiplier: 1, 8 or 32 (Supercompressed). */
    private final int tanks = Tiered.tanks(getBlockState());
    private final FluidTank input = new FluidTank(CAPACITY * tanks, stack -> drawFor(stack.getFluid()) != null) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
        }
    };
    private final FluidTank output = new FluidTank(CAPACITY * tanks) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
        }
    };
    private final @Nullable FluidTank boost;
    private final IFluidHandler handler = new Handler();

    private int stepLeft;
    private boolean running;
    private boolean boosted;
    private boolean powered;
    private float factor = 1f;
    private Status status = Status.IDLE;
    private boolean dirty;
    private final RotorSlot rotor = new RotorSlot();

    protected TankGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, @Nullable Predicate<FluidStack> boostFilter) {
        super(type, pos, state);
        boost = boostFilter == null ? null : new FluidTank(1000 * tanks, boostFilter) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    /** What a step draws from this fluid, or null if it is no input of this generator. Called from a tank validator: keep it cheap. */
    protected abstract @Nullable Draw drawFor(Fluid fluid);

    /** The shaft speed while running. */
    protected abstract int rpm();

    /** Stress capacity factor while the boost is paid (the boost tank's fluid is drained {@link #boostUse()} per step). */
    protected float boostFactor() {
        return 1f;
    }

    /** True: the boost tank is a second ingredient, without {@link #boostUse} of it the generator stops. */
    protected boolean needsBoost() {
        return false;
    }

    protected int boostUse() {
        return 0;
    }

    /** The fluid with its flowing form turned into the source (tanks hold sources, but a bucket or a pipe could hand over flowing). */
    protected static Fluid source(Fluid fluid) {
        return fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid;
    }

    @Override
    public boolean isCompressed() {
        return scale > 1;
    }

    @Override
    public CompressionTier compressionTier() {
        return Tiered.tier(getBlockState());
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    public boolean isRunning() {
        return running;
    }

    public Status status() {
        return status;
    }

    @Override
    public float getGeneratedSpeed() {
        if (!(getBlockState().getBlock() instanceof TankGeneratorBlock))
            return 0;
        return convertToDirection(running ? rpm() : 0, getBlockState().getValue(TankGeneratorBlock.FACING));
    }

    @Override
    public float calculateAddedStressCapacity() {
        float capacity = super.calculateAddedStressCapacity();
        float total = factor * (boosted ? boostFactor() : 1f) * rotor.factor();
        if (total != 1f) {
            capacity *= total;
            lastCapacityProvided = capacity;
        }
        return capacity;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed())
            updateGeneratedRotation();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean changed = false;
        boolean nowPowered = level.hasNeighborSignal(worldPosition);
        if (nowPowered != powered) {
            powered = nowPowered;
            dirty = true;
        }
        if (powered && running) {
            running = false;
            boosted = false;
            stepLeft = 0;
            changed = true;
        }

        if (stepLeft > 0)
            stepLeft--;
        if (stepLeft <= 0) {
            boolean wasRunning = running;
            boolean wasBoosted = boosted;
            float wasFactor = factor;
            Status next = nextStep();
            if (next != status) {
                status = next;
                dirty = true;
            }
            changed |= wasRunning != running || wasBoosted != boosted || wasFactor != factor;
        }

        if (running && rotor.wear(level, worldPosition)) {
            dirty = true;
            changed = true;
        }

        BlockState state = getBlockState();
        if (state.getBlock() instanceof TankGeneratorBlock && state.getValue(TankGeneratorBlock.LIT) != running)
            level.setBlock(worldPosition, state.setValue(TankGeneratorBlock.LIT, running), Block.UPDATE_ALL);
        if (changed)
            updateGeneratedRotation();
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    /** Starts the next step if it can: sets {@code running}, {@code boosted}, {@code factor}, {@code stepLeft}. */
    private Status nextStep() {
        running = false;
        boosted = false;
        if (powered)
            return Status.POWERED;
        Draw draw = input.isEmpty() ? null : drawFor(input.getFluid().getFluid());
        int intake = draw == null ? 0 : draw.intake * scale;
        if (draw == null || input.getFluidAmount() < intake)
            return Status.IDLE;
        if (needsBoost() && boost.getFluidAmount() < boostUse() * scale)
            return Status.IDLE;
        FluidStack back = new FluidStack(draw.returned, draw.returnedAmount * scale);
        if (output.fill(back, IFluidHandler.FluidAction.SIMULATE) < back.getAmount())
            return Status.OUTPUT_FULL;
        input.drain(intake, IFluidHandler.FluidAction.EXECUTE);
        output.fill(back, IFluidHandler.FluidAction.EXECUTE);
        if (boost != null && boostUse() > 0 && boost.getFluidAmount() >= boostUse() * scale) {
            boost.drain(boostUse() * scale, IFluidHandler.FluidAction.EXECUTE);
            boosted = !needsBoost();
        }
        running = true;
        factor = draw.factor;
        stepLeft = STEP;
        return Status.RUNNING;
    }

    /** Only the turbines take a rotor; the other tank generators override nothing. */
    @Override
    public boolean takesRotor() {
        return false;
    }

    @Override
    public RotorSlot rotor() {
        return rotor;
    }

    @Override
    public void rotorChanged() {
        updateGeneratedRotation();
        setChanged();
        sendData();
    }

    @Override
    public void destroy() {
        super.destroy();
        rotor.drop(level, worldPosition);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
        compound.put("Output", output.writeToNBT(registries, new CompoundTag()));
        if (boost != null)
            compound.put("Boost", boost.writeToNBT(registries, new CompoundTag()));
        compound.putInt("StepLeft", stepLeft);
        compound.putBoolean("Running", running);
        compound.putBoolean("Boosted", boosted);
        compound.putBoolean("Powered", powered);
        compound.putFloat("Factor", factor);
        compound.putInt("Status", status.ordinal());
        rotor.write(compound, registries);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        input.readFromNBT(registries, compound.getCompound("Input"));
        output.readFromNBT(registries, compound.getCompound("Output"));
        if (boost != null)
            boost.readFromNBT(registries, compound.getCompound("Boost"));
        stepLeft = compound.getInt("StepLeft");
        running = compound.getBoolean("Running");
        boosted = compound.getBoolean("Boosted");
        powered = compound.getBoolean("Powered");
        factor = compound.contains("Factor") ? compound.getFloat("Factor") : 1f;
        rotor.read(compound, registries);
        status = Status.values()[Math.max(0, Math.min(compound.getInt("Status"), Status.values().length - 1))];
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        compressionTier().addGoggleLine(tooltip);
        ChatFormatting colour = switch (status) {
            case RUNNING -> ChatFormatting.GREEN;
            case POWERED, OUTPUT_FULL -> ChatFormatting.RED;
            default -> ChatFormatting.GRAY;
        };
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "status." + status.name().toLowerCase(java.util.Locale.ROOT)).withStyle(colour)));
        if (boosted)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "boosted").withStyle(ChatFormatting.AQUA)));
        rotor.addGoggleLine(tooltip);
        containedFluidTooltip(tooltip, isPlayerSneaking, handler);
        return true;
    }

    /** Tank 0 is the input (fill only), tank 1 the spent output (drain only), tank 2 the optional boost (fill only). */
    private final class Handler implements IFluidHandler {

        @Override
        public int getTanks() {
            return boost == null ? 2 : 3;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? input.getFluid() : tank == 1 ? output.getFluid() : boost.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? input.getCapacity() : tank == 1 ? output.getCapacity() : boost.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 ? input.isFluidValid(stack) : tank == 2 && boost != null && boost.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (input.isFluidValid(resource))
                return input.fill(resource, action);
            if (boost != null && boost.isFluidValid(resource))
                return boost.fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return output.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return output.drain(maxDrain, action);
        }
    }
}
