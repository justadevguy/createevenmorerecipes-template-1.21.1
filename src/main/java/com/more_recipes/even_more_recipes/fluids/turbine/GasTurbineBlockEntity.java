package com.more_recipes.even_more_recipes.fluids.turbine;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import com.more_recipes.even_more_recipes.industry5.RotorHost;
import com.more_recipes.even_more_recipes.industry5.RotorSlot;

/**
 * Gas Turbine (and Compressed Gas Turbine): burns fuel gases (and, since Oil Works, Natural Gas, LPG, Kerosene and Jet Fuel) to generate {@value #RPM} RPM at {@value #CAPACITY} SU/RPM
 * (8192 SU base, 8x when compressed). Supplying Oxygen to the secondary tank grants x{@value #OXYGEN_BOOST} capacity.
 */
public class GasTurbineBlockEntity extends GeneratingKineticBlockEntity implements CompressedMachine, RotorHost {

    public static final int RPM = 64;
    public static final double CAPACITY = 128;
    public static final int TANK_CAPACITY = 4000;
    public static final int OXYGEN_CAPACITY = 2000;
    public static final int COMPRESSED_TANK_CAPACITY = 32000;
    public static final int COMPRESSED_OXYGEN_CAPACITY = 16000;
    public static final int COMPRESSED_BURN_RATE = 6;
    public static final int FLUID_UNIT = 50;
    public static final int OXYGEN_USE = 1;
    public static final int OXYGEN_INTERVAL = 10;
    public static final float OXYGEN_BOOST = 1.5f;

    /** Oil Works S3: burn ticks per mB of the fuels added there (liquids work too since then). */
    public static final int NATURAL_GAS_TICKS = 8;
    public static final int JET_FUEL_TICKS = 14;
    public static final int KEROSENE_TICKS = 11;
    public static final int LPG_TICKS = 10;

    private static final ResourceLocation FUEL_GAS = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fuel_gas");

    private final boolean compressed;
    private final FluidTank fuelTank;
    private final FluidTank oxygenTank;
    private final IFluidHandler fluidHandler = new FillOnlyHandler();

    private int burnTime;
    private boolean powered;
    private boolean boosted;
    private int oxygenTimer;
    private boolean dirty;
    private final RotorSlot rotor = new RotorSlot();

    public GasTurbineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        fuelTank = new FluidTank(compressed ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY, GasTurbineBlockEntity::isFuelGas) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        oxygenTank = new FluidTank(compressed ? COMPRESSED_OXYGEN_CAPACITY : OXYGEN_CAPACITY, GasTurbineBlockEntity::isOxygen) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    public static int ticksPerMb(FluidStack stack) {
        if (stack.isEmpty())
            return 0;
        var f = stack.getFluid();
        if (f == ExpansionFluids.DRY_HYDROGEN.source().get() || f == ExpansionFluids.DRY_HYDROGEN.flowing().get())
            return 12;
        if (f == ExpansionFluids.PETROLEUM_GAS.source().get() || f == ExpansionFluids.PETROLEUM_GAS.flowing().get())
            return 10;
        if (BuiltInRegistries.FLUID.getKey(f).equals(FUEL_GAS))
            return 9;
        if (f == ExpansionFluids.CRUDE_HYDROGEN.source().get() || f == ExpansionFluids.CRUDE_HYDROGEN.flowing().get())
            return 8;
        if (f == ExpansionFluids.COAL_GAS.source().get() || f == ExpansionFluids.COAL_GAS.flowing().get())
            return 6;
        if (f == ExpansionFluids.WOOD_GAS.source().get() || f == ExpansionFluids.WOOD_GAS.flowing().get())
            return 5;
        // Oil Works S3: Natural Gas and the liquid fuels.
        if (f == ExpansionFluids.JET_FUEL.source().get() || f == ExpansionFluids.JET_FUEL.flowing().get())
            return JET_FUEL_TICKS;
        if (f == IndustryFluids.KEROSENE.source().get() || f == IndustryFluids.KEROSENE.flowing().get())
            return KEROSENE_TICKS;
        if (f == ExpansionFluids.LPG.source().get() || f == ExpansionFluids.LPG.flowing().get())
            return LPG_TICKS;
        if (f == ExpansionFluids.NATURAL_GAS.source().get() || f == ExpansionFluids.NATURAL_GAS.flowing().get())
            return NATURAL_GAS_TICKS;
        int light = com.more_recipes.even_more_recipes.gasworks.GasFuels.turbineTicks(f);
        if (light > 0)
            return light;
        int agro = com.more_recipes.even_more_recipes.fluids2.agro.AgroFuels.turbineTicks(f); // X4: Biogas, Butanol, Bio Jet Fuel
        if (agro > 0)
            return agro;
        int fe2 = com.more_recipes.even_more_recipes.fluids2.fuels.Fe2Fuels.turbineTicks(f); // X7
        return fe2 > 0 ? fe2 : com.more_recipes.even_more_recipes.fluids3.chem.ChemFuels.turbineTicks(f); // FE3: Syngas, CO
    }

    public static boolean isFuelGas(FluidStack stack) {
        return ticksPerMb(stack) > 0;
    }

    public static boolean isOxygen(FluidStack stack) {
        var f = stack.getFluid();
        return f == ExpansionFluids.OXYGEN.source().get() || f == ExpansionFluids.OXYGEN.flowing().get();
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    public FluidTank fuelTank() {
        return fuelTank;
    }

    public FluidTank oxygenTank() {
        return oxygenTank;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public boolean isBoosted() {
        return boosted;
    }

    public int currentRpm() {
        return burnTime > 0 && !powered ? RPM : 0;
    }

    @Override
    public float getGeneratedSpeed() {
        if (!(getBlockState().getBlock() instanceof GasTurbineBlock))
            return 0;
        return convertToDirection(currentRpm(), getBlockState().getValue(GasTurbineBlock.FACING));
    }

    @Override
    public float calculateAddedStressCapacity() {
        float capacity = super.calculateAddedStressCapacity();
        float total = rotor.factor() * (boosted ? OXYGEN_BOOST : 1f);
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

        boolean nowPowered = level.hasNeighborSignal(worldPosition);
        boolean changed = nowPowered != powered;
        powered = nowPowered;

        if (!powered) {
            if (burnTime > 0) {
                burnTime -= compressed ? COMPRESSED_BURN_RATE : 1;
                if (burnTime <= 0) {
                    burnTime = 0;
                    changed = true;
                }
            }
            if (burnTime <= 0 && startUnit())
                changed = true;
        }

        boolean running = burnTime > 0 && !powered;
        if (running && !oxygenTank.isEmpty() && ++oxygenTimer >= OXYGEN_INTERVAL) {
            oxygenTimer = 0;
            oxygenTank.drain(OXYGEN_USE * (compressed ? COMPRESSED_BURN_RATE : 1), IFluidHandler.FluidAction.EXECUTE);
        }
        if (running && rotor.wear(level, worldPosition)) {
            dirty = true;
            changed = true;
        }

        boolean nowBoosted = running && !oxygenTank.isEmpty();
        if (nowBoosted != boosted) {
            boosted = nowBoosted;
            dirty = true;
            changed = true;
        }

        BlockState state = getBlockState();
        if (state.getBlock() instanceof GasTurbineBlock && state.getValue(GasTurbineBlock.LIT) != running)
            level.setBlock(worldPosition, state.setValue(GasTurbineBlock.LIT, running), Block.UPDATE_ALL);

        if (changed)
            updateGeneratedRotation();
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    private boolean startUnit() {
        if (fuelTank.isEmpty() || !isFuelGas(fuelTank.getFluid()))
            return false;
        FluidStack fluid = fuelTank.getFluid();
        int mb = Math.min(FLUID_UNIT, fluid.getAmount());
        int ticks = Math.max(1, mb * ticksPerMb(fluid));
        fuelTank.drain(mb, IFluidHandler.FluidAction.EXECUTE);
        burnTime = ticks;
        dirty = true;
        setChanged();
        return true;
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
        compound.put("Fuel", fuelTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Oxygen", oxygenTank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("BurnTime", burnTime);
        compound.putBoolean("Powered", powered);
        compound.putBoolean("Boosted", boosted);
        compound.putInt("OxygenTimer", oxygenTimer);
        rotor.write(compound, registries);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        fuelTank.readFromNBT(registries, compound.getCompound("Fuel"));
        oxygenTank.readFromNBT(registries, compound.getCompound("Oxygen"));
        burnTime = compound.getInt("BurnTime");
        powered = compound.getBoolean("Powered");
        boosted = compound.getBoolean("Boosted");
        oxygenTimer = compound.getInt("OxygenTimer");
        rotor.read(compound, registries);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        String key = "createevenmorerecipes.fluids.gas_turbine.";
        if (powered)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "powered").withStyle(ChatFormatting.RED)));
        else if (burnTime > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "running").withStyle(ChatFormatting.GREEN)));
        else
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "idle").withStyle(ChatFormatting.GRAY)));
        if (boosted)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "oxygen_boost").withStyle(ChatFormatting.AQUA)));
        rotor.addGoggleLine(tooltip);
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    private final class FillOnlyHandler implements IFluidHandler {

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? fuelTank.getFluid() : oxygenTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? fuelTank.getCapacity() : oxygenTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 ? isFuelGas(stack) : isOxygen(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (isOxygen(resource))
                return oxygenTank.fill(resource, action);
            if (isFuelGas(resource))
                return fuelTank.fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
