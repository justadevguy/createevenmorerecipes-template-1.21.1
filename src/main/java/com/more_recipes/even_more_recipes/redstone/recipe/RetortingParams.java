package com.more_recipes.even_more_recipes.redstone.recipe;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Create's processing parameters plus the Cinnabar Retort's required {@code "min_temperature"} (degrees C). */
public class RetortingParams extends ProcessingRecipeParams {

    public static final MapCodec<RetortingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(RetortingParams::new), Codec.INT.fieldOf("min_temperature"))
        .xmap(pair -> {
            RetortingParams params = pair.getFirst();
            params.minTemperature = pair.getSecond();
            return params;
        }, params -> Pair.of(params, params.minTemperature));

    public static final StreamCodec<RegistryFriendlyByteBuf, RetortingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(RetortingParams::new);

    /** The temperature in degrees C the retort must reach before the recipe makes progress. */
    public int minTemperature;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeVarInt(minTemperature);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        minTemperature = buffer.readVarInt();
    }
}
