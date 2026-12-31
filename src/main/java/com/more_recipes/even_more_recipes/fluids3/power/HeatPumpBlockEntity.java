package com.more_recipes.even_more_recipes.fluids3.power;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.fluids3.Tiered;
import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.industry2.heat.HeatPipeBlock;
import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Heat Pump moves heat between the Heat and Cold Plate systems, by what is in its source tank:
 * <ul>
 * <li><b>Heating</b> (Warm Water, Hot Spring Water or Condensate): at {@value #MIN_RPM} RPM or more it gives {@link HeatLevel#KINDLED}
 * (Heated) to the Basin or heat-hungry machine above (through Heat Pipes too), like a Heat Exchanger, but burns nothing: every
 * {@value #HEAT_INTERVAL} ticks of work it pulls the heat out of {@value #HEAT_DRAIN} mB of the source, which leaves as Chilled Water.
 * It works only while something above wants Heated and the Chilled Water has room.</li>
 * <li><b>Cooling</b> (Water, Rain Water, Soft Water and other cool water): every {@value #COOL_INTERVAL} ticks it makes
 * {@value #COOL_BASE} mB x |RPM| / {@value #COOL_RPM_DIV} of Chilled Water from twice as much source (the waste heat is vented).</li>
 * </ul>
 * Chilled Water is a Cold Plate coolant (Chilled) that comes back as Warm Water, so the Heat Pump closes the loop.
 */
public class HeatPumpBlockEntity extends KineticBlockEntity implements CompressedMachine {

    public static final String KEY = "createevenmorerecipes.fluids3.power.heatpump.";
    public static final int CAPACITY = 4000;
    public static final float MIN_RPM = 32f;
    public static final double STRESS_IMPACT = 24;
    public static final int HEAT_DRAIN = 30;
    public static final int HEAT_INTERVAL = 60;
    public static final int COOL_INTERVAL = 20;
    public static final double COOL_BASE = 10;
    public static final double COOL_RPM_DIV = 32;
    public static final int CHECK_INTERVAL = 20;

    private static final TagKey<Fluid> EARTH_WATERS =
        TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "earth_waters"));

    public enum Mode { NONE, HEAT, COOL }

    public enum Status { IDLE, SLOW, NO_SOURCE, OUTPUT_FULL, WAITING, HEATING, BLOCKED, COOLING }

    /** 1, or {@link Tiered#FACTOR} for the Compressed twin: tanks and output. */
    private final int scale = Tiered.scale(getBlockState());
    /** Tank multiplier: 1, 8 or 32 (Supercompressed). */
    private final int tanks = Tiered.tanks(getBlockState());
    private final FluidTank source = new FluidTank(CAPACITY * tanks, stack -> modeOf(stack.getFluid()) != Mode.NONE) {
        @Override
        protected void onContentsChanged() {
            tanksDirty = true;
            setChanged();
        }
    };
    private final FluidTank sink = new FluidTank(CAPACITY * tanks, stack -> stack.getFluid() == Fluids3.CHILLED_WATER.source().get()) {
        @Override
        protected void onContentsChanged() {
            tanksDirty = true;
            setChanged();
        }
    };
    private final IFluidHandler handler = new Handler();
    private boolean tanksDirty;
    private int workTicks;
    private int checkCooldown;
    private int coolCooldown;
    private double pending;
    private HeatCondition demand = HeatCondition.NONE;
    private Status status = Status.IDLE;

    public HeatPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Which job a source fluid belongs to. */
    public static Mode modeOf(Fluid fluid) {
        Fluid f = fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid;
        if (f == Fluids3.WARM_WATER.source().get() || f == Fluids3.HOT_SPRING_WATER.source().get() || f == Fluids3.CONDENSATE.source().get())
            return Mode.HEAT;
        if (f == Fluids3.CHILLED_WATER.source().get() || f == Fluids3.HARD_WATER.source().get())
            return Mode.NONE;
        return f.is(FluidTags.WATER) || f.is(EARTH_WATERS) ? Mode.COOL : Mode.NONE;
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

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (tanksDirty && server.getGameTime() % 10 == 0) {
            tanksDirty = false;
            sendData();
        }
        float rpm = Math.abs(getSpeed());
        boolean spinning = rpm >= MIN_RPM;
        Mode mode = source.isEmpty() ? Mode.NONE : modeOf(source.getFluid().getFluid());
        Status next = Status.IDLE;
        HeatLevel heat = HeatLevel.NONE;

        if (!spinning) {
            next = rpm == 0 ? Status.IDLE : Status.SLOW;
            workTicks = 0;
            pending = 0;
        } else if (mode == Mode.HEAT) {
            int drain = HEAT_DRAIN * scale;
            if (source.getFluidAmount() < drain) {
                next = Status.NO_SOURCE;
            } else if (sink.getSpace() < drain) {
                next = Status.OUTPUT_FULL;
            } else {
                heat = HeatLevel.KINDLED;
                if (checkCooldown-- <= 0) {
                    checkCooldown = CHECK_INTERVAL - 1;
                    demand = findDemand();
                }
                if (demand == HeatCondition.NONE) {
                    next = Status.WAITING;
                    workTicks = 0;
                } else if (!HeatDemand.satisfied(demand, HeatLevel.KINDLED)) {
                    next = Status.BLOCKED;
                    workTicks = 0;
                } else {
                    next = Status.HEATING;
                    if (++workTicks >= HEAT_INTERVAL) {
                        workTicks = 0;
                        source.drain(drain, IFluidHandler.FluidAction.EXECUTE);
                        sink.fill(new FluidStack(Fluids3.CHILLED_WATER.source().get(), drain), IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
        } else if (mode == Mode.COOL) {
            if (sink.getSpace() <= 0) {
                next = Status.OUTPUT_FULL;
            } else if (source.getFluidAmount() < 2 * scale) {
                next = Status.NO_SOURCE;
            } else {
                next = Status.COOLING;
                if (++coolCooldown >= COOL_INTERVAL) {
                    coolCooldown = 0;
                    pending += COOL_BASE * scale * rpm / COOL_RPM_DIV;
                    int made = (int) Math.min(Math.min(pending, sink.getSpace()), source.getFluidAmount() / 2);
                    pending -= made;
                    if (made > 0) {
                        source.drain(made * 2, IFluidHandler.FluidAction.EXECUTE);
                        sink.fill(new FluidStack(Fluids3.CHILLED_WATER.source().get(), made), IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
        } else if (!source.isEmpty()) {
            next = Status.NO_SOURCE;
        }

        if (next != status) {
            status = next;
            setChanged();
            sendData();
        }
        setHeat(heat);
    }

    /** What the Basin or machine above (at the end of any Heat Pipes) waits for. */
    private HeatCondition findDemand() {
        BlockPos end = worldPosition;
        for (int i = 0; i < HeatPipeBlock.MAX_CHAIN; i++) {
            BlockPos nextPipe = HeatPipeBlock.next(level, end);
            if (nextPipe == null)
                break;
            end = nextPipe;
        }
        BlockEntity above = level.getBlockEntity(end.above());
        if (above instanceof HeatDemander machine)
            return machine.heatDemand();
        return HeatDemand.required(level, end);
    }

    private void setHeat(HeatLevel heat) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof HeatPumpBlock) || HeatPumpBlock.heatOf(state) == heat)
            return;
        level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), 3);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, handler);
        ChatFormatting colour = switch (status) {
            case HEATING, COOLING -> ChatFormatting.GREEN;
            case SLOW, OUTPUT_FULL, BLOCKED -> ChatFormatting.RED;
            case NO_SOURCE -> ChatFormatting.GOLD;
            default -> ChatFormatting.GRAY;
        };
        Component line = status == Status.SLOW
            ? Component.translatable(KEY + "status.slow", (int) MIN_RPM)
            : Component.translatable(KEY + "status." + status.name().toLowerCase(Locale.ROOT));
        tooltip.add(Component.literal("    ").append(line.copy().withStyle(colour)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        compressionTier().addGoggleLine(tooltip);
        return true;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("SourceTank", source.writeToNBT(registries, new CompoundTag()));
        compound.put("SinkTank", sink.writeToNBT(registries, new CompoundTag()));
        compound.putInt("WorkTicks", workTicks);
        compound.putInt("CoolCooldown", coolCooldown);
        compound.putDouble("Pending", pending);
        compound.putInt("Status", status.ordinal());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        source.readFromNBT(registries, compound.getCompound("SourceTank"));
        sink.readFromNBT(registries, compound.getCompound("SinkTank"));
        workTicks = compound.getInt("WorkTicks");
        coolCooldown = compound.getInt("CoolCooldown");
        pending = compound.getDouble("Pending");
        status = Status.values()[Math.max(0, Math.min(compound.getInt("Status"), Status.values().length - 1))];
        super.read(compound, registries, clientPacket);
    }

    /** Tank 0 is the source (fill only), tank 1 the Chilled Water (drain only). */
    private class Handler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? source.getFluid() : sink.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return CAPACITY * tanks;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && source.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!source.isEmpty() && !source.getFluid().is(resource.getFluid()))
                return 0;
            return source.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return sink.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return sink.drain(maxDrain, action);
        }
    }
}
