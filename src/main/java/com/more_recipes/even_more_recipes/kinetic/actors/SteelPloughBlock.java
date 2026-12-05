package com.more_recipes.even_more_recipes.kinetic.actors;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.contraptions.actors.plough.PloughBlock;

import net.minecraft.world.level.block.HorizontalDirectionalBlock;

/** Create's Mechanical Plough; the steel behaviour is {@link SteelPloughMovementBehaviour}. */
public class SteelPloughBlock extends PloughBlock {

    public static final MapCodec<SteelPloughBlock> STEEL_CODEC = simpleCodec(SteelPloughBlock::new);

    public SteelPloughBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return STEEL_CODEC;
    }
}
