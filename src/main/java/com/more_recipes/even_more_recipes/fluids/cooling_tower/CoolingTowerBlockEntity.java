package com.more_recipes.even_more_recipes.fluids.cooling_tower;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.steelb.TowerBase;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Cooling Tower base (S7): turns Spent Coolant back into Coolant. Each of the 1 to {@value #MAX_SEGMENTS} Cooling
 * Tower Segments stacked on top converts {@value #MB_PER_SECOND} mB per second (every {@value #INTERVAL} ticks it
 * converts {@value #PER_SEGMENT_STEP} mB per segment), and every 1000 mB converted costs {@value #WATER_PER_1000} mB of
 * Water (make-up for the steam). Tanks: Spent Coolant 8000 mB and Water 4000 mB (fill only), Coolant 8000 mB (drain only).
 * It is not chemistry: no recipe, no power, no heat. A plume rises from the top segment while it works.
 */
public class CoolingTowerBlockEntity extends SmartBlockEntity implements TowerBase, IHaveGoggleInformation {

    public static final int MAX_SEGMENTS = 7;
    public static final int MB_PER_SECOND = 250;
    public static final int INTERVAL = 4;
    /** mB converted per segment per {@link #INTERVAL} ticks. */
    public static final int PER_SEGMENT_STEP = MB_PER_SECOND * INTERVAL / 20;
    public static final int WATER_PER_1000 = 100;
    public static final int SPENT_CAPACITY = 8000;
    public static final int WATER_CAPACITY = 4000;
    public static final int COOLANT_CAPACITY = 8000;

    public final FluidTank spent = new FluidTank(SPENT_CAPACITY, fs -> fs.is(ExpansionFluids.SPENT_COOLANT.source().get())) {
        @Override
        protected void onContentsChanged() {
            markDirty();
        }
    };
    public final FluidTank water = new FluidTank(WATER_CAPACITY, fs -> fs.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            markDirty();
        }
    };
    public final FluidTank coolant = new FluidTank(COOLANT_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            markDirty();
        }
    };
    public final IFluidHandler fluidHandler = new Handler();

    private int segments;
    private boolean working;
    private boolean scanRequested = true;
    private boolean dirty;

    public CoolingTowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(10);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public int segments() {
        return segments;
    }

    public boolean isWorking() {
        return working;
    }

    @Override
    public void requestScan() {
        scanRequested = true;
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        scanRequested = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            if (working && segments > 0 && level.getGameTime() % 2 == 0)
                level.addParticle(level.random.nextInt(3) == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.CLOUD,
                    worldPosition.getX() + 0.3 + level.random.nextDouble() * 0.4, worldPosition.getY() + segments + 1.0,
                    worldPosition.getZ() + 0.3 + level.random.nextDouble() * 0.4, 0, 0.06, 0);
            return;
        }
        if (scanRequested) {
            scanRequested = false;
            int found = 0;
            while (found < MAX_SEGMENTS && level.getBlockState(worldPosition.above(found + 1)).is(CoolingTowers.SEGMENT.get()))
                found++;
            if (found != segments) {
                segments = found;
                markDirty();
            }
        }
        if (level.getGameTime() % INTERVAL == 0)
            convert();
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    /** One step: up to {@value #PER_SEGMENT_STEP} mB per segment, limited by the Spent Coolant, the room, and the Water. */
    private void convert() {
        FluidStack coolantFluid = new FluidStack(IndustryFluids.COOLANT.source().get(), 1);
        int amount = Math.min(PER_SEGMENT_STEP * segments, spent.getFluidAmount());
        amount = Math.min(amount, coolant.fill(coolantFluid.copyWithAmount(amount), IFluidHandler.FluidAction.SIMULATE));
        int needWater = (amount * WATER_PER_1000 + 999) / 1000;
        if (needWater > water.getFluidAmount()) {
            needWater = water.getFluidAmount();
            amount = needWater * 1000 / WATER_PER_1000;
        }
        boolean now = amount > 0;
        if (now) {
            spent.drain(amount, IFluidHandler.FluidAction.EXECUTE);
            water.drain(needWater, IFluidHandler.FluidAction.EXECUTE);
            coolant.fill(coolantFluid.copyWithAmount(amount), IFluidHandler.FluidAction.EXECUTE);
        }
        if (now != working) {
            working = now;
            markDirty();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Segments", segments);
        compound.putBoolean("Working", working);
        compound.put("Spent", spent.writeToNBT(registries, new CompoundTag()));
        compound.put("Water", water.writeToNBT(registries, new CompoundTag()));
        compound.put("Coolant", coolant.writeToNBT(registries, new CompoundTag()));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        segments = compound.getInt("Segments");
        working = compound.getBoolean("Working");
        spent.readFromNBT(registries, compound.getCompound("Spent"));
        water.readFromNBT(registries, compound.getCompound("Water"));
        coolant.readFromNBT(registries, compound.getCompound("Coolant"));
        scanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.cooling_tower.segments",
            segments, MAX_SEGMENTS, segments * MB_PER_SECOND)));
        tooltip.add(Component.literal("    ").append(Component.translatable(working
            ? "createevenmorerecipes.cooling_tower.working" : "createevenmorerecipes.cooling_tower.idle")));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /** Tank 0 (Spent Coolant) and 1 (Water) fill only, tank 2 (Coolant) drains only. */
    private final class Handler implements IFluidHandler {

        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return index == 0 ? spent.getFluid() : index == 1 ? water.getFluid() : coolant.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return index == 0 ? SPENT_CAPACITY : index == 1 ? WATER_CAPACITY : COOLANT_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return index == 0 ? spent.isFluidValid(stack) : index == 1 && water.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (spent.isFluidValid(resource))
                return spent.fill(resource, action);
            return water.isFluidValid(resource) ? water.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return coolant.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return coolant.drain(maxDrain, action);
        }
    }
}
