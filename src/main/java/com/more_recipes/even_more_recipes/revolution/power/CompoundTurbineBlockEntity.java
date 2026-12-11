package com.more_recipes.even_more_recipes.revolution.power;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.revolution.RevolutionFluids;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Compound Steam Turbine BE: generates 64 RPM and 128 SU/RPM * (1 + stages) while burning steam or fuel gases,
 * condensing 25% of consumed fluid into Distilled Water.
 */
public class CompoundTurbineBlockEntity extends GeneratingKineticBlockEntity {

    public static final double BASE_CAPACITY = 128.0;

    private final SmartFluidTank inputTank = new SmartFluidTank(4000, f -> {
        setChanged();
        sendData();
    }) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            String path = BuiltInRegistries.FLUID.getKey(stack.getFluid()).getPath();
            return path.contains("steam")
                || stack.getFluid().isSame(IndustryFluids.FUEL_GAS.source().get())
                || stack.getFluid().isSame(RevolutionFluids.PRODUCER_GAS.source().get());
        }
    };
    private final SmartFluidTank condensateTank = new SmartFluidTank(2000, f -> {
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
            return tank == 0 ? inputTank.getFluid() : condensateTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? 4000 : 2000;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && inputTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return inputTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return condensateTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return condensateTank.drain(maxDrain, action);
        }
    };

    private int stages;
    private boolean scanRequested = true;
    private int scanTimer;
    private boolean running;

    public CompoundTurbineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void requestScan() {
        scanRequested = true;
    }

    public IFluidHandler getFluidHandler(Direction side) {
        return handler;
    }

    @Override
    public float getGeneratedSpeed() {
        return running ? 64f : 0f;
    }

    @Override
    public float calculateAddedStressCapacity() {
        return running ? (float) (BASE_CAPACITY * (1 + stages)) : 0f;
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
            int prev = stages;
            stages = countStages();
            if (prev != stages && running) {
                updateGeneratedRotation();
            }
        }
        boolean hasFuel = inputTank.getFluidAmount() >= 4;
        if (hasFuel) {
            inputTank.drain(4, IFluidHandler.FluidAction.EXECUTE);
            condensateTank.fill(new FluidStack(IndustryFluids.DISTILLED_WATER.source().get(), 1),
                IFluidHandler.FluidAction.EXECUTE);
        }
        if (hasFuel != running) {
            running = hasFuel;
            updateGeneratedRotation();
        }
    }

    private int countStages() {
        if (level == null) {
            return 0;
        }
        Direction back = getBlockState().getValue(CompoundTurbineBlock.HORIZONTAL_FACING).getOpposite();
        int count = 0;
        for (int i = 1; i <= 4; i++) {
            if (level.getBlockState(worldPosition.relative(back, i)).is(SteelPower.TURBINE_STAGE.get())) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Input", inputTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Condensate", condensateTank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Stages", stages);
        tag.putBoolean("Running", running);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Input")) inputTank.readFromNBT(registries, tag.getCompound("Input"));
        if (tag.contains("Condensate")) condensateTank.readFromNBT(registries, tag.getCompound("Condensate"));
        stages = tag.getInt("Stages");
        running = tag.getBoolean("Running");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("  Turbine Stages: " + stages + " / 4").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  Fuel/Steam: " + inputTank.getFluidAmount() + " mB").withStyle(ChatFormatting.YELLOW));
        return true;
    }
}
