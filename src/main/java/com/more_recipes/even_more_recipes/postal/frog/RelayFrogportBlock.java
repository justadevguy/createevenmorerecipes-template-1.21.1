package com.more_recipes.even_more_recipes.postal.frog;

import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Relay Frogport: a frogport paired with a second one (Frogport Whistle) that hands it the packages it catches. */
public class RelayFrogportBlock extends PostalFrogportBlock {

    public RelayFrogportBlock(Properties properties) {
        super(properties, "relay_frogport", RelayFrogportBlockEntity.REACH);
    }

    @Override
    public BlockEntityType<? extends FrogportBlockEntity> getBlockEntityType() {
        return PostalFrogs.RELAY_FROGPORT_BE.get();
    }
}
