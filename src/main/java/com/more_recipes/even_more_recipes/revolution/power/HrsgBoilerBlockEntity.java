package com.more_recipes.even_more_recipes.revolution.power;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * HRSG Boiler BE: scans adjacent blocks for waste-heat producers (Combustion Engine, Gas Turbine,
 * Blast Furnace, Rotary Kiln) and converts Water into Distilled Water while providing KINDLED heat.
 */
public class HrsgBoilerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private final SmartFluidTank waterTank = new SmartFluidTank(4000, f -> {
        setChanged();
        sendData();
    }) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return stack.getFluid().isSame(Fluids.WATER);
        }
    };
    private final SmartFluidTank steamOutTank = new SmartFluidTank(4000, f -> {
        setChanged();
        sendData();
    });
    private final IFluidHandler handler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? waterTank.getFluid() : steamOutTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return 4000;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && waterTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return waterTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return steamOutTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return steamOutTank.drain(maxDrain, action);
        }
    };

    private boolean recovering;
    private boolean scanRequested = true;
    private int scanTimer;

    public HrsgBoilerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public void requestScan() {
        scanRequested = true;
    }

    public IFluidHandler getFluidHandler(Direction side) {
        return handler;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        if (scanRequested || ++scanTimer >= 20) {
            scanTimer = 0;
            scanRequested = false;
            recovering = hasAdjacentHeatSource();
            HeatLevel desired = recovering ? HeatLevel.KINDLED : HeatLevel.NONE;
            if (getBlockState().getValue(HrsgBoilerBlock.HEAT_LEVEL) != desired) {
                level.setBlock(worldPosition, getBlockState().setValue(HrsgBoilerBlock.HEAT_LEVEL, desired), 3);
            }
        }
        if (recovering && waterTank.getFluidAmount() >= 40 && steamOutTank.getSpace() >= 40) {
            waterTank.drain(40, IFluidHandler.FluidAction.EXECUTE);
            steamOutTank.fill(new FluidStack(IndustryFluids.DISTILLED_WATER.source().get(), 40),
                IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private boolean hasAdjacentHeatSource() {
        if (level == null) {
            return false;
        }
        for (Direction dir : Direction.values()) {
            String path = BuiltInRegistries.BLOCK.getKey(level.getBlockState(worldPosition.relative(dir)).getBlock()).getPath();
            if (path.contains("combustion_engine") || path.contains("gas_turbine")
                || path.contains("blast_furnace") || path.contains("rotary_kiln")
                || path.contains("compound_turbine")) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Water", waterTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Out", steamOutTank.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("Recovering", recovering);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Water")) waterTank.readFromNBT(registries, tag.getCompound("Water"));
        if (tag.contains("Out")) steamOutTank.readFromNBT(registries, tag.getCompound("Out"));
        recovering = tag.getBoolean("Recovering");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("  Waste Heat: " + (recovering ? "Recovering" : "Idle"))
            .withStyle(recovering ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        return true;
    }
}
