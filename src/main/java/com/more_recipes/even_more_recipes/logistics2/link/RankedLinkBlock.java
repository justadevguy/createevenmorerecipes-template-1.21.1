package com.more_recipes.even_more_recipes.logistics2.link;

import java.util.function.Supplier;

import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlock;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Create's Stock Link with its own block entity type and a {@link LinkRank}: a Priority Link or a Reserve Link. It
 * behaves like a Stock Link in every other way (Create's widened checks are in PackagerBlockEntityLinkMixin and
 * PackagerBlockMixin).
 */
public class RankedLinkBlock extends PackagerLinkBlock implements LinkRank {

    private final int rank;
    private final Supplier<? extends BlockEntityType<? extends PackagerLinkBlockEntity>> type;

    public RankedLinkBlock(Properties properties, int rank,
                           Supplier<? extends BlockEntityType<? extends PackagerLinkBlockEntity>> type) {
        super(properties);
        this.rank = rank;
        this.type = type;
    }

    @Override
    public int rank() {
        return rank;
    }

    @Override
    public BlockEntityType<? extends PackagerLinkBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
