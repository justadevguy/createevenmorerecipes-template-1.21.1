package com.more_recipes.even_more_recipes.indlog.freight;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.indlog.twins.TieredLogistics;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** A Cargo Packager that packs Freight Containers (81 stacks); also the Compressed and Supercompressed twins. */
public class ContainerPackagerBlock extends CargoPackagerBlock implements TieredLogistics {

    private final CompressionTier tier;
    private final Supplier<? extends BlockEntityType<? extends PackagerBlockEntity>> type;

    public ContainerPackagerBlock(Properties properties) {
        this(properties, CompressionTier.NONE, () -> IndLog.CONTAINER_PACKAGER_BE.get());
    }

    public ContainerPackagerBlock(Properties properties, CompressionTier tier, Supplier<? extends BlockEntityType<? extends PackagerBlockEntity>> type) {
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
