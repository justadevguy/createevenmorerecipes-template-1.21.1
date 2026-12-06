package com.more_recipes.even_more_recipes.foundry.blast_furnace;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Create's processing recipe parameters plus the Blast Furnace's one extra field (same pattern as
 * {@code DistillingParams}): {@code "min_temperature"}, required, in degrees C.
 */
public class BlastSmeltingParams extends ProcessingRecipeParams {

    /** Create's fields (its own codec ignores keys it doesn't know) and the required {@code min_temperature}. */
    public static final MapCodec<BlastSmeltingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(BlastSmeltingParams::new), Codec.INT.fieldOf("min_temperature"))
        .xmap(pair -> {
            BlastSmeltingParams params = pair.getFirst();
            params.minTemperature = pair.getSecond();
            return params;
        }, params -> Pair.of(params, params.minTemperature));

    public static final StreamCodec<RegistryFriendlyByteBuf, BlastSmeltingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(BlastSmeltingParams::new);

    /** The temperature in degrees C the furnace must have before the recipe makes progress. */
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
