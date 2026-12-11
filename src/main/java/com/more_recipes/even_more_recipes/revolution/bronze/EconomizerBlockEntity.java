package com.more_recipes.even_more_recipes.revolution.bronze;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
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
 * Economizer BE: converts incoming Water into Distilled Water when adjacent to/above a Smokestack or Heat Exchanger.
 */
public class EconomizerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int TANK_CAPACITY = 2000;

    private final SmartFluidTank inputTank = new SmartFluidTank(TANK_CAPACITY, f -> {
        setChanged();
        sendData();
    }) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return stack.getFluid().isSame(Fluids.WATER);
        }
    };
    private final SmartFluidTank outputTank = new SmartFluidTank(TANK_CAPACITY, f -> {
        setChanged();
        sendData();
    });
    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? inputTank.getFluid() : outputTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return TANK_CAPACITY;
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
            return outputTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return outputTank.drain(maxDrain, action);
        }
    };

    private boolean hasWasteHeat;
    private boolean scanRequested = true;
    private int scanTimer;

    public EconomizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public void requestHeatScan() {
        scanRequested = true;
    }

    public IFluidHandler getFluidHandler(Direction side) {
        return fluidHandler;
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
            hasWasteHeat = checkWasteHeat();
        }
        if (hasWasteHeat && inputTank.getFluidAmount() >= 20 && outputTank.getSpace() >= 20) {
            inputTank.drain(20, IFluidHandler.FluidAction.EXECUTE);
            outputTank.fill(new FluidStack(IndustryFluids.DISTILLED_WATER.source().get(), 20),
                IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private boolean checkWasteHeat() {
        if (level == null) {
            return false;
        }
        for (Direction dir : Direction.values()) {
            String path = BuiltInRegistries.BLOCK.getKey(level.getBlockState(worldPosition.relative(dir)).getBlock()).getPath();
            if (path.contains("smokestack") || path.contains("heat_exchanger") || path.contains("blaze_burner")
                || path.contains("firebox") || path.contains("blast_furnace")) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Input", inputTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Output", outputTank.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("HasHeat", hasWasteHeat);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Input")) {
            inputTank.readFromNBT(registries, tag.getCompound("Input"));
        }
        if (tag.contains("Output")) {
            outputTank.readFromNBT(registries, tag.getCompound("Output"));
        }
        hasWasteHeat = tag.getBoolean("HasHeat");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("  Economizer: " + (hasWasteHeat ? "Preheating" : "No waste heat"))
            .withStyle(hasWasteHeat ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        tooltip.add(Component.literal("  Distilled Water: " + outputTank.getFluidAmount() + " mB")
            .withStyle(ChatFormatting.AQUA));
        return true;
    }
}
