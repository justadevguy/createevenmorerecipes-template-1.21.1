package com.more_recipes.even_more_recipes.redstone.recipe;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Create's processing parameters plus the Charge Infuser's {@code "min_speed"} (RPM, optional, default 128). */
public class ChargeInfusingParams extends ProcessingRecipeParams {

    public static final int DEFAULT_MIN_SPEED = 128;

    public static final MapCodec<ChargeInfusingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(ChargeInfusingParams::new),
            Codec.INT.optionalFieldOf("min_speed", DEFAULT_MIN_SPEED))
        .xmap(pair -> {
            ChargeInfusingParams params = pair.getFirst();
            params.minSpeed = pair.getSecond();
            return params;
        }, params -> Pair.of(params, params.minSpeed));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChargeInfusingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(ChargeInfusingParams::new);

    /** The RPM (absolute) the infuser needs to make progress. */
    public int minSpeed = DEFAULT_MIN_SPEED;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeVarInt(minSpeed);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        minSpeed = buffer.readVarInt();
    }
}
