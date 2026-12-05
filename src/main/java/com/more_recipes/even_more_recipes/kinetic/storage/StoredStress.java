package com.more_recipes.even_more_recipes.kinetic.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The {@code createevenmorerecipes:stored_stress} item component: the charge (SU·ticks) of a broken accumulator or
 * spring, and the last speed it turned at (a spring released with nothing else driving it turns that way).
 */
public record StoredStress(long stored, float speed) {

    public static final Codec<StoredStress> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.LONG.fieldOf("stored").forGetter(StoredStress::stored),
        Codec.FLOAT.optionalFieldOf("speed", 0f).forGetter(StoredStress::speed)
    ).apply(i, StoredStress::new));

    public static final StreamCodec<ByteBuf, StoredStress> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_LONG, StoredStress::stored,
        ByteBufCodecs.FLOAT, StoredStress::speed,
        StoredStress::new);
}
