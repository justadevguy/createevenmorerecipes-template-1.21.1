package com.more_recipes.even_more_recipes.water;

import com.more_recipes.even_more_recipes.util.device.KineticDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Squeezes water into High-Pressure Water and pushes it into whatever tank is beside or above it. */
public class IntensifierPumpBlockEntity extends KineticDevice {
    public static final int BATCH = 250;

    private final FluidTank water = parts.input("water", 4000, stack -> stack.getFluid().is(FluidTags.WATER));
    private final FluidTank output = parts.output("pressurised", 4000);

    public IntensifierPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        parts.cycle(20).minRpm(64).perRpm(64)
            .when(() -> water.getFluidAmount() >= BATCH)
            .room(() -> output.fill(pressurised(), IFluidHandler.FluidAction.SIMULATE) == BATCH)
            .then(this::squeeze);
    }

    private static FluidStack pressurised() {
        return new FluidStack(BuiltInRegistries.FLUID.get(WaterPressure5.PRESSURE_WATER), BATCH);
    }

    private void squeeze() {
        water.drain(BATCH, IFluidHandler.FluidAction.EXECUTE);
        output.fill(pressurised(), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % 10 != 0)
            return;
        for (Direction side : Direction.values()) {
            if (output.isEmpty())
                return;
            IFluidHandler next = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(side), side.getOpposite());
            if (next == null || level.getBlockEntity(worldPosition.relative(side)) instanceof IntensifierPumpBlockEntity)
                continue;
            int moved = next.fill(output.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
            if (moved > 0) {
                output.drain(moved, IFluidHandler.FluidAction.EXECUTE);
                parts.changed();
            }
        }
    }
}
