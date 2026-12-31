package com.more_recipes.even_more_recipes.indlog.freight;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.network.crate.CargoCrateItem;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** A packager of freight_table.py: a Container Packager that packs its own package. */
public class KitPackagerBlock extends ContainerPackagerBlock {

    private final Supplier<? extends CargoCrateItem> box;
    private final boolean singleType;

    public KitPackagerBlock(Properties properties, CompressionTier tier, Supplier<? extends CargoCrateItem> box, boolean singleType,
            Supplier<? extends BlockEntityType<? extends PackagerBlockEntity>> type) {
        super(properties, tier, type);
        this.box = box;
        this.singleType = singleType;
    }

    public CargoCrateItem box() {
        return box.get();
    }

    /** One item type per package, like the Pallet Wrapper. */
    public boolean singleType() {
        return singleType;
    }
}
