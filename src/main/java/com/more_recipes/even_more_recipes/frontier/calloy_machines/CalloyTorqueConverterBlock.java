package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import com.more_recipes.even_more_recipes.kinetic.transmission.TransmissionBlock;
import com.more_recipes.even_more_recipes.kinetic.transmission.TransmissionBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Calloy Torque Converter: inline 2:1 speed-down / torque-up converter with zero stress loss.
 */
public class CalloyTorqueConverterBlock extends TransmissionBlock {

    public CalloyTorqueConverterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends TransmissionBlockEntity> getBlockEntityType() {
        return CalloyMachines.TORQUE_CONVERTER_BE.get();
    }
}
