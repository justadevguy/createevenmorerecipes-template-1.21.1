package com.more_recipes.even_more_recipes.indlog.freight;

import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.network.frogport.CargoFrogportBlock;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** A Cargo Frogport that also holds freight, reaches {@link #REACH} blocks and throws {@link #SPEED_MULTIPLIER} times as fast. */
public class FreightFrogportBlock extends CargoFrogportBlock {

    public static final int REACH = 32;
    public static final float SPEED_MULTIPLIER = 3;

    public FreightFrogportBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends FrogportBlockEntity> getBlockEntityType() {
        return IndLog.FREIGHT_FROGPORT_BE.get();
    }

    @Override
    public int reach() {
        return REACH;
    }
}
