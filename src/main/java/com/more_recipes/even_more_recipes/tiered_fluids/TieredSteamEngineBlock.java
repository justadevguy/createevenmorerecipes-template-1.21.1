package com.more_recipes.even_more_recipes.tiered_fluids;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlock;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;

import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * A tiered Create Steam Engine. It only runs on a tank of its own tier (see SteamEngineBlockEntityMixin).
 * Compressed engines give 5x the stress capacity (their registered capacity, see FluidSet) and their boiler
 * needs 10x the water (see BoilerDataMixin).
 */
public class TieredSteamEngineBlock extends SteamEngineBlock implements TieredFluidBlock {

    public static final MapCodec<TieredSteamEngineBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        propertiesCodec(),
        FluidTier.CODEC.fieldOf("tier").forGetter(TieredSteamEngineBlock::tier)
    ).apply(instance, TieredSteamEngineBlock::new));

    private final FluidTier tier;

    public TieredSteamEngineBlock(Properties properties, FluidTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public FluidTier tier() {
        return tier;
    }

    @Override
    public BlockEntityType<? extends SteamEngineBlockEntity> getBlockEntityType() {
        return FluidSet.of(tier).engineBe.get();
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }
}
