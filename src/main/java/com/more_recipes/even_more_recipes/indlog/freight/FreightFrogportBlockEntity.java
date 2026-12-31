package com.more_recipes.even_more_recipes.indlog.freight;

import com.more_recipes.even_more_recipes.network.crate.FreightCarrier;
import com.more_recipes.even_more_recipes.network.frogport.CargoFrogportBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Cargo Frogport with 27 package slots that takes Freight Containers and Pallets. */
public class FreightFrogportBlockEntity extends CargoFrogportBlockEntity implements FreightCarrier {

    public FreightFrogportBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 27);
    }

    @Override
    public float throwSpeed() {
        return FreightFrogportBlock.SPEED_MULTIPLIER;
    }
}
