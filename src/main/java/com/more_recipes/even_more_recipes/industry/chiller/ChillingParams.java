package com.more_recipes.even_more_recipes.industry.chiller;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Create's processing recipe parameters plus the Cryo Chiller's optional {@code "cold"}: {@code chilled},
 * {@code frozen} or {@code cryogenic} asks for a Cold Plate of that level beside the chiller (default none: every
 * recipe without the field behaves as before).
 */
public class ChillingParams extends ProcessingRecipeParams {

    /** Create's fields (read by its own codec, which ignores keys it doesn't know) and the optional {@code cold}. */
    public static final MapCodec<ChillingParams> CODEC = com.mojang.serialization.Codec.mapPair(
            ProcessingRecipeParams.codec(ChillingParams::new),
            ColdLevel.CODEC.optionalFieldOf("cold", ColdLevel.NONE))
        .xmap(pair -> {
            pair.getFirst().cold = pair.getSecond();
            return pair.getFirst();
        }, params -> Pair.of(params, params.cold));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChillingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(ChillingParams::new);

    /** The cold the recipe needs from a Cold Plate beside the chiller. */
    public ColdLevel cold = ColdLevel.NONE;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeVarInt(cold.ordinal());
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        cold = ColdLevel.byOrdinal(buffer.readVarInt());
    }
}
