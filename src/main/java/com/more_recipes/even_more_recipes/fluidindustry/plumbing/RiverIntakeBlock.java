package com.more_recipes.even_more_recipes.fluidindustry.plumbing;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The River Intake (and its Compressed twin): a grated crib that collects Silt Water from a river or swamp. */
public class RiverIntakeBlock extends Block implements IBE<RiverIntakeBlockEntity> {

    private final boolean compressed;

    public RiverIntakeBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    @Override
    public Class<RiverIntakeBlockEntity> getBlockEntityClass() {
        return RiverIntakeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RiverIntakeBlockEntity> getBlockEntityType() {
        return (compressed ? BronzePlumbing.COMPRESSED_RIVER_INTAKE : BronzePlumbing.RIVER_INTAKE).type().get();
    }
}
