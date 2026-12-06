package com.more_recipes.even_more_recipes.frontier.storm;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

/** Create's processing recipe parameters plus the charging recipe's required {@code "charge"} cost (an int, 1 or more). */
public class ChargingParams extends ProcessingRecipeParams {

    public static final MapCodec<ChargingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(ChargingParams::new),
            ExtraCodecs.POSITIVE_INT.fieldOf("charge"))
        .xmap(pair -> {
            ChargingParams params = pair.getFirst();
            params.charge = pair.getSecond();
            return params;
        }, params -> Pair.of(params, params.charge));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChargingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(ChargingParams::new);

    /** Charge one run costs. */
    public int charge = 100;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        ByteBufCodecs.VAR_INT.encode(buffer, charge);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        charge = ByteBufCodecs.VAR_INT.decode(buffer);
    }
}
