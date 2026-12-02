package com.more_recipes.even_more_recipes.compressed_engine;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlock;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;

import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Compressed Steam Engine: a Create Steam Engine that gives 5x the stress capacity.
 *
 * It only runs on a Compressed Fluid Tank (see SteamEngineBlockEntityMixin), and that boiler needs
 * 10x the water (see BoilerDataMixin). The 5x output is its registered capacity (see CreateEvenMoreRecipes).
 */
public class CompressedSteamEngineBlock extends SteamEngineBlock {

    public static final MapCodec<CompressedSteamEngineBlock> CODEC = simpleCodec(CompressedSteamEngineBlock::new);

    /** Stress capacity compared to a normal Steam Engine. */
    public static final double CAPACITY_MULTIPLIER = 5;

    public CompressedSteamEngineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends SteamEngineBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_STEAM_ENGINE_BE.get();
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }
}
