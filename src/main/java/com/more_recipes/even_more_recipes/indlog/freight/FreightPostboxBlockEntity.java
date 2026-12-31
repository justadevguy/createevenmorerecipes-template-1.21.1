package com.more_recipes.even_more_recipes.indlog.freight;

import com.more_recipes.even_more_recipes.network.crate.FreightCarrier;
import com.more_recipes.even_more_recipes.network.postbox.CargoPostboxBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Cargo Postbox whose inventory and station port also take Freight Containers and Pallets. */
public class FreightPostboxBlockEntity extends CargoPostboxBlockEntity implements FreightCarrier {

    public FreightPostboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
