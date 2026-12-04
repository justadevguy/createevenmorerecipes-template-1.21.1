package com.more_recipes.even_more_recipes.parallel.routing;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Stored on a package a Routed machine is working on ({@code createevenmorerecipes:route_mark}): which machine, which
 * of the package's slots already hold processed results ({@link #processed}, one bit per slot), and whether that
 * machine has finished with it. A finished package is never taken up by the same machine again, so a package that
 * keeps its address passes on instead of being processed forever.
 */
public record RouteMark(BlockPos machine, int processed, boolean done) {

    public static final Codec<RouteMark> CODEC = RecordCodecBuilder.create(i -> i.group(
        BlockPos.CODEC.fieldOf("machine").forGetter(RouteMark::machine),
        Codec.INT.optionalFieldOf("processed", 0).forGetter(RouteMark::processed),
        Codec.BOOL.optionalFieldOf("done", false).forGetter(RouteMark::done)
    ).apply(i, RouteMark::new));

    public static final StreamCodec<ByteBuf, RouteMark> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, RouteMark::machine, ByteBufCodecs.VAR_INT, RouteMark::processed,
        ByteBufCodecs.BOOL, RouteMark::done, RouteMark::new);

    public boolean isProcessed(int slot) {
        return (processed & (1 << slot)) != 0;
    }
}
