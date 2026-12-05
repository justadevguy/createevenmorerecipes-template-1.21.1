package com.more_recipes.even_more_recipes.ore_processing.autoclave;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Create's processing recipe parameters plus the Autoclave's {@code "ultra"} flag. Create's {@code HeatCondition}
 * enum stops at superheated and can't be extended, so a recipe asks for Ultra heat through this extra boolean field.
 */
public class AutoclaveParams extends ProcessingRecipeParams {

    /** Create's fields (read by its own codec, which ignores keys it doesn't know) and the optional {@code ultra}. */
    public static final MapCodec<AutoclaveParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(AutoclaveParams::new),
            Codec.BOOL.optionalFieldOf("ultra", false))
        .xmap(pair -> {
            pair.getFirst().ultra = pair.getSecond();
            return pair.getFirst();
        }, params -> com.mojang.datafixers.util.Pair.of(params, params.ultra));

    public static final StreamCodec<RegistryFriendlyByteBuf, AutoclaveParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(AutoclaveParams::new);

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
