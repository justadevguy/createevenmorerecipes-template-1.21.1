package com.more_recipes.even_more_recipes.transport.depot;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.depot.DepotBlock;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** A Create Depot in a metal tier: a bigger output buffer for what processing leaves behind. */
public class TierDepotBlock extends DepotBlock {

    public final TransportTier tier;
    private final Supplier<? extends BlockEntityType<? extends DepotBlockEntity>> type;

    public TierDepotBlock(Properties properties, TransportTier tier, Supplier<? extends BlockEntityType<? extends DepotBlockEntity>> type) {
        super(properties);
        this.tier = tier;
        this.type = type;
    }

    @Override
    public BlockEntityType<? extends DepotBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
