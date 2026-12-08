package com.more_recipes.even_more_recipes.quartz.growth;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Create's processing recipe parameters plus the optional {@code "ultra"} flag (the Ultra Growth Chamber's recipes
 * need an Ultra-heated Extreme Blaze Burner, which Create's {@code HeatCondition} can't express). Same as
 * {@code AutoclaveParams}.
 */
public class CrystalGrowingParams extends ProcessingRecipeParams {

    public static final MapCodec<CrystalGrowingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(CrystalGrowingParams::new),
            Codec.BOOL.optionalFieldOf("ultra", false))
        .xmap(pair -> {
            pair.getFirst().ultra = pair.getSecond();
            return pair.getFirst();
        }, params -> com.mojang.datafixers.util.Pair.of(params, params.ultra));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrystalGrowingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(CrystalGrowingParams::new);

    /** True if the recipe needs an Ultra-heated Extreme Blaze Burner. */
    public boolean ultra;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeBoolean(ultra);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        ultra = buffer.readBoolean();
    }
}
