package com.more_recipes.even_more_recipes.revolution.bronze;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Bronze-tier Steam Condenser: recovers Distilled Water from steam/condensate when cooled.
 */
public class SteamCondenserBlock extends Block implements IBE<SteamCondenserBlockEntity>, IWrenchable {

    public SteamCondenserBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<SteamCondenserBlockEntity> getBlockEntityClass() {
        return SteamCondenserBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SteamCondenserBlockEntity> getBlockEntityType() {
        return BronzeMachines.STEAM_CONDENSER.type().get();
    }
}
