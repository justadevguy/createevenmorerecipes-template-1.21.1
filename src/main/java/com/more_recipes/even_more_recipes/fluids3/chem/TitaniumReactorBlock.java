package com.more_recipes.even_more_recipes.fluids3.chem;

import com.more_recipes.even_more_recipes.fluids.reactor.ReactorBlock;
import com.more_recipes.even_more_recipes.fluids.reactor.ReactorBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The (Compressed) Titanium Chemical Reactor: a Chemical Reactor whose block entity also runs the Titanium-only recipes. */
public class TitaniumReactorBlock extends ReactorBlock {

    public TitaniumReactorBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public BlockEntityType<? extends ReactorBlockEntity> getBlockEntityType() {
        return isCompressed() ? Chem.COMPRESSED_TITANIUM_REACTOR_BE.get() : Chem.TITANIUM_REACTOR_BE.get();
    }
}
