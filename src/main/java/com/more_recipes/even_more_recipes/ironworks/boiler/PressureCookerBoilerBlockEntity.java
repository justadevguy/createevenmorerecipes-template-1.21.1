package com.more_recipes.even_more_recipes.ironworks.boiler;

import java.util.List;

import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public class PressureCookerBoilerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int TANK_CAPACITY = 8000;
    public static final int WATER_PER_CYCLE = 50;
    public static final int STEAM_PER_CYCLE = 100;
    public static final int CYCLE_TICKS = 20;
    public static final int CORROSION_LIMIT = 60;
    private static final ResourceLocation STEAM_ID = ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "steam");

    private final SmartFluidTank inputTank;
    private final SmartFluidTank outputTank;
    private final IFluidHandler fluidHandler;
    private int progress;
    private int corrosionTicks;

    public PressureCookerBoilerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.inputTank = new SmartFluidTank(TANK_CAPACITY, this::onFluidChanged);
        this.outputTank = new SmartFluidTank(TANK_CAPACITY, this::onFluidChanged);
        this.fluidHandler = new CombinedTankWrapper(inputTank, outputTank);
    }

    private void onFluidChanged(FluidStack stack) {
        notifyUpdate();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        BlockPos below = worldPosition.below();
        float heat = BoilerHeater.findHeat(level, below, level.getBlockState(below));
        if (heat <= 0) {
            progress = 0;
            corrosionTicks = 0;
            return;
        }

        FluidStack in = inputTank.getFluid();
        if (in.isEmpty()) {
            progress = 0;
            corrosionTicks = 0;
            return;
        }

        String path = BuiltInRegistries.FLUID.getKey(in.getFluid()).getPath();
        if (path.contains("acid")) {
            corrosionTicks++;
            if (corrosionTicks >= CORROSION_LIMIT) {
                level.explode(null, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    2.5f, Level.ExplosionInteraction.BLOCK);
                return;
            }
            return;
        }
        corrosionTicks = 0;

        if (!in.getFluid().isSame(Fluids.WATER) && !path.contains("feedwater")) {
            return;
        }
        if (in.getAmount() < WATER_PER_CYCLE || outputTank.getSpace() < STEAM_PER_CYCLE) {
            return;
        }

        progress++;
        if (progress >= CYCLE_TICKS) {
            progress = 0;
            Fluid steam = BuiltInRegistries.FLUID.get(STEAM_ID); // perf-ok: once per CYCLE_TICKS, behind the early returns
            if (!steam.isSame(Fluids.EMPTY)) {
                inputTank.drain(WATER_PER_CYCLE, IFluidHandler.FluidAction.EXECUTE);
                outputTank.fill(new FluidStack(steam, STEAM_PER_CYCLE), IFluidHandler.FluidAction.EXECUTE);
                notifyUpdate();
            }
        }
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("InputTank", inputTank.writeToNBT(registries, new CompoundTag()));
        tag.put("OutputTank", outputTank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Progress", progress);
        tag.putInt("Corrosion", corrosionTicks);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inputTank.readFromNBT(registries, tag.getCompound("InputTank"));
        outputTank.readFromNBT(registries, tag.getCompound("OutputTank"));
        progress = tag.getInt("Progress");
        corrosionTicks = tag.getInt("Corrosion");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }
}
