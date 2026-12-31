package com.more_recipes.even_more_recipes.supply.contracts;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class IntermodalTerminalBlock extends DeliveryDockBlock {
    public static final MapCodec<IntermodalTerminalBlock> TERMINAL_CODEC = simpleCodec(IntermodalTerminalBlock::new);

    public IntermodalTerminalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return TERMINAL_CODEC;
    }

    @Override
    public BlockEntityType<? extends DeliveryDockBlockEntity> getBlockEntityType() {
        return Contracts.TERMINAL.type();
    }
}
