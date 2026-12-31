package com.more_recipes.even_more_recipes.indlog.feeder;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.indlog.twins.TieredLogistics;
import com.more_recipes.even_more_recipes.network.port.ProductionPortBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Line Feeder (see {@link LineFeederBlockEntity}): a Production Port that also reads framework machines; also the Compressed and Supercompressed twins. */
public class LineFeederBlock extends ProductionPortBlock implements TieredLogistics {

    private final CompressionTier tier;
    private final Supplier<? extends BlockEntityType<? extends PackagerBlockEntity>> type;

    public LineFeederBlock(Properties properties) {
        this(properties, CompressionTier.NONE, () -> IndLog.LINE_FEEDER_BE.get());
    }

    public LineFeederBlock(Properties properties, CompressionTier tier, Supplier<? extends BlockEntityType<? extends PackagerBlockEntity>> type) {
        super(properties);
        this.tier = tier;
        this.type = type;
    }

    @Override
    public CompressionTier logisticsTier() {
        return tier;
    }

    @Override
    public BlockEntityType<? extends PackagerBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
