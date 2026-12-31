package com.more_recipes.even_more_recipes.supply.contracts;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class CompressedDockBlock extends DeliveryDockBlock {
    public static final MapCodec<CompressedDockBlock> COMPRESSED_CODEC = simpleCodec(CompressedDockBlock::new);

    public CompressedDockBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return COMPRESSED_CODEC;
    }

    @Override
    public BlockEntityType<? extends DeliveryDockBlockEntity> getBlockEntityType() {
        return Contracts.COMPRESSED_DOCK.type();
    }
}
