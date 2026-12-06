package com.more_recipes.even_more_recipes.foundry.bessemer;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Create's processing recipe parameters plus the Bessemer Converter's two optional fields (same pattern as
 * {@code DistillingParams}): {@code "min_temperature"} (degrees C, default
 * {@value ConvertingRecipe#DEFAULT_MIN_TEMPERATURE}) and {@code "min_air"} (summed Bellows strength, default
 * {@value ConvertingRecipe#DEFAULT_MIN_AIR}).
 */
public class ConvertingParams extends ProcessingRecipeParams {

    private record Extras(int minTemperature, float minAir) {

        static final MapCodec<Extras> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.optionalFieldOf("min_temperature", ConvertingRecipe.DEFAULT_MIN_TEMPERATURE).forGetter(Extras::minTemperature),
            Codec.FLOAT.optionalFieldOf("min_air", ConvertingRecipe.DEFAULT_MIN_AIR).forGetter(Extras::minAir)
        ).apply(i, Extras::new));
    }

    public static final MapCodec<ConvertingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(ConvertingParams::new), Extras.CODEC)
        .xmap(pair -> {
            ConvertingParams params = pair.getFirst();
            params.minTemperature = pair.getSecond().minTemperature();
            params.minAir = pair.getSecond().minAir();
            return params;
        }, params -> Pair.of(params, new Extras(params.minTemperature, params.minAir)));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConvertingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(ConvertingParams::new);

    /** Degrees C the vessel must have reached for progress to run. */
    public int minTemperature = ConvertingRecipe.DEFAULT_MIN_TEMPERATURE;
    /** Summed strength of the Bellows (1 = one at 256 RPM) the blast must have every tick. */
    public float minAir = ConvertingRecipe.DEFAULT_MIN_AIR;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeVarInt(minTemperature);
        buffer.writeFloat(minAir);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        minTemperature = buffer.readVarInt();
        minAir = buffer.readFloat();
    }
}
