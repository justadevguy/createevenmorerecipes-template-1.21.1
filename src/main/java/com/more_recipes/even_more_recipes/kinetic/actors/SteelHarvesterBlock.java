package com.more_recipes.even_more_recipes.kinetic.actors;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlock;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlockEntity;

import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Mechanical Harvester with its own block entity type, so it draws a steel blade. */
public class SteelHarvesterBlock extends HarvesterBlock {

    public static final MapCodec<SteelHarvesterBlock> STEEL_CODEC = simpleCodec(SteelHarvesterBlock::new);

    public SteelHarvesterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return STEEL_CODEC;
    }

    @Override
    public BlockEntityType<? extends HarvesterBlockEntity> getBlockEntityType() {
        return SteelActors.STEEL_HARVESTER_BE.get();
    }
}
