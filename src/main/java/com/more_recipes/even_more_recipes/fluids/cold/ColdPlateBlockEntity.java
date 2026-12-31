package com.more_recipes.even_more_recipes.fluids.cold;

import java.util.List;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.deepfreeze.ColdNetwork;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Cold Plate's tanks and work. A fill-only 4000 mB input tank takes the three cold fluids of {@link #COOLINGS}
 * (Coolant: chilled, Chilled Brine: frozen, Liquid Nitrogen: cryogenic, Liquid Helium: absolute) and a drain-only 4000 mB output tank holds
 * what they turn into (Spent Coolant, Brine, Nitrogen gas). The block's {@code cold} state is the level of the fluid in
 * the input tank (at least {@value #DRAIN} mB of it), working or not. While a neighbouring {@link ColdDemander} asks
 * for cold the fluid gives, {@value #DRAIN} mB are drained every {@value #INTERVAL} ticks and the return goes into the
 * output tank. If the output tank cannot take the return the plate stops, reports "Output full" and gives no cold
 * (the machines next to it wait), so nothing runs for free. Lazy: the demand is looked up every {@value #CHECK} ticks.
 */
public class ColdPlateBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    /** mB drained per work interval. */
    public static final int DRAIN = 10;
    /** Ticks of work per drain. */
    public static final int INTERVAL = 20;
    /** How often the neighbours are asked for their demand. */
    public static final int CHECK = 5;

    /**
     * One cold fluid: its level, what it turns into and how many mB of that per {@link #DRAIN} mB drained
     * (Liquid Nitrogen boils into 4x gas: 40).
     */
    public record Cooling(Supplier<Fluid> fluid, ColdLevel level, Supplier<Fluid> returned, int returnedAmount) {}

    public static final List<Cooling> COOLINGS = List.of(
        new Cooling(() -> IndustryFluids.COOLANT.source().get(), ColdLevel.CHILLED,
            () -> ExpansionFluids.SPENT_COOLANT.source().get(), DRAIN),
        new Cooling(() -> ExpansionFluids.CHILLED_BRINE.source().get(), ColdLevel.FROZEN,
            () -> ExpansionFluids.BRINE.source().get(), DRAIN),
        new Cooling(() -> ExpansionFluids.LIQUID_NITROGEN.source().get(), ColdLevel.CRYOGENIC,
            () -> ExpansionFluids.NITROGEN.source().get(), DRAIN * 4),
        // Fluid Expansion II (X7)
        new Cooling(() -> com.more_recipes.even_more_recipes.fluids2.Fluids2.ANTIFREEZE.source().get(), ColdLevel.CHILLED,
            () -> ExpansionFluids.SPENT_COOLANT.source().get(), DRAIN),
        new Cooling(() -> com.more_recipes.even_more_recipes.fluids2.Fluids2.LIQUID_HELIUM.source().get(), ColdLevel.ABSOLUTE,
            () -> ExpansionFluids.HELIUM.source().get(), DRAIN * 4),
        // Fluid Expansion III (chat 3): the Heat Pump's Chilled Water comes back as Warm Water, which the Heat Pump heats with
        new Cooling(() -> com.more_recipes.even_more_recipes.fluids3.Fluids3.CHILLED_WATER.source().get(), ColdLevel.CHILLED,
            () -> com.more_recipes.even_more_recipes.fluids3.Fluids3.WARM_WATER.source().get(), DRAIN));

    /** What the plate is doing, for goggles. */
    public enum Status { IDLE, WORKING, OUTPUT_FULL }

    public final FluidTank input;
    public final FluidTank output;
    private final IFluidHandler handler = new Handler();

    private boolean changed = true;
    private int checkCooldown;
    private int workTicks;
    private boolean demanded;
    private Status status = Status.IDLE;

    public ColdPlateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, CAPACITY);
    }

    /** {@code capacity}: mB of each tank (4000 for the Cold Plate, 16000 for the Compressed Cold Plate). */
    public ColdPlateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
        super(type, pos, state);
        input = new FluidTank(capacity, stack -> coolingOf(stack) != null) {
            @Override
            protected void onContentsChanged() {
                changed = true;
                setChanged();
            }
        };
        output = new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                changed = true;
                setChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return handler;
    }

    public Status status() {
        return status;
    }

    /** The entry of the cold fluids for this fluid, or null. */
    public static @Nullable Cooling coolingOf(FluidStack stack) {
        if (stack.isEmpty())
            return null;
        for (Cooling cooling : COOLINGS)
            if (stack.getFluid().isSame(cooling.fluid().get()))
                return cooling;
        return null;
    }

    /** The level of the fluid in the input tank (none if it holds less than one drain). */
    public ColdLevel fluidLevel() {
        Cooling cooling = input.getFluidAmount() >= DRAIN ? coolingOf(input.getFluid()) : null;
        return cooling == null ? ColdLevel.NONE : cooling.level();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (checkCooldown-- <= 0 || changed) {
            checkCooldown = CHECK - 1;
            changed = false;
            demanded = demandedByNeighbour();
        }
        Cooling cooling = input.getFluidAmount() >= DRAIN ? coolingOf(input.getFluid()) : null;
        Status now = Status.IDLE;
        if (cooling != null && demanded) {
            FluidStack back = new FluidStack(cooling.returned().get(), cooling.returnedAmount());
            if (output.fill(back, IFluidHandler.FluidAction.SIMULATE) < back.getAmount()) {
                now = Status.OUTPUT_FULL;
                workTicks = 0;
            } else {
                now = Status.WORKING;
                if (++workTicks >= INTERVAL) {
                    workTicks = 0;
                    input.drain(DRAIN, IFluidHandler.FluidAction.EXECUTE);
                    output.fill(back, IFluidHandler.FluidAction.EXECUTE);
                }
            }
        } else {
            workTicks = 0;
        }
        setStatus(now);
        setCold(now == Status.OUTPUT_FULL ? ColdLevel.NONE : fluidLevel());
    }

    private boolean demandedByNeighbour() {
        ColdLevel mine = fluidLevel();
        return mine != ColdLevel.NONE && ColdNetwork.demanded(level, worldPosition, mine);
    }

    private void setStatus(Status now) {
        if (status == now)
            return;
        status = now;
        notifyUpdate();
    }

    private void setCold(ColdLevel cold) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof ColdPlateBlock) || state.getValue(ColdPlateBlock.COLD) == cold)
            return;
        level.setBlock(worldPosition, state.setValue(ColdPlateBlock.COLD, cold), 3);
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
        compound.putInt("WorkTicks", workTicks);
        if (clientPacket)
            compound.putInt("Status", status.ordinal());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        input.readFromNBT(registries, compound.getCompound("Input"));
        output.readFromNBT(registries, compound.getCompound("Output"));
        workTicks = compound.getInt("WorkTicks");
        changed = true;
        if (clientPacket)
            status = Status.values()[Math.max(0, Math.min(Status.values().length - 1, compound.getInt("Status")))];
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.cold_plate")));
        ColdLevel cold = getBlockState().getValue(ColdPlateBlock.COLD);
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.cold_plate.cold",
                Component.translatable("createevenmorerecipes.cold." + cold.key())).withStyle(ChatFormatting.AQUA))
            .forGoggles(tooltip, 1);
        ChatFormatting color = switch (status) {
            case WORKING -> ChatFormatting.GREEN;
            case OUTPUT_FULL -> ChatFormatting.RED;
            default -> ChatFormatting.GRAY;
        };
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.cold_plate.status." + status.name().toLowerCase())
                .withStyle(color))
            .forGoggles(tooltip, 1);
        tank(tooltip, "createevenmorerecipes.cold_plate.input", input);
        tank(tooltip, "createevenmorerecipes.cold_plate.output", output);
        return true;
    }

    private static void tank(List<Component> tooltip, String key, FluidTank tank) {
        Component contents = tank.isEmpty()
            ? Component.translatable("createevenmorerecipes.cold_plate.empty").withStyle(ChatFormatting.DARK_GRAY)
            : Component.empty().append(tank.getFluid().getHoverName())
                .append(" " + tank.getFluidAmount() + " / " + tank.getCapacity() + " mB").withStyle(ChatFormatting.AQUA);
        CreateLang.builder().add(Component.translatable(key, contents).withStyle(ChatFormatting.GRAY)).forGoggles(tooltip, 1);
    }

    // ---- Capability -------------------------------------------------------------------------------------------

    /** Tank 0 (the input) is fill-only, tank 1 (the output) drain-only. */
    private class Handler implements IFluidHandler {

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? input.getFluid() : output.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return input.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && coolingOf(stack) != null;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return input.fill(resource, action);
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
