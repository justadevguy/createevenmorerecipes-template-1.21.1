package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlock;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Calloy Pressure Valve: a rotation-controlled fluid valve sitting between Copper and Bronze pipes.
 */
public class CalloyPressureValveBlock extends FluidValveBlock {

    public CalloyPressureValveBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends FluidValveBlockEntity> getBlockEntityType() {
        return CalloyMachines.PRESSURE_VALVE_BE.get();
    }
}
