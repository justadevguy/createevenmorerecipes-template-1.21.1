package com.more_recipes.even_more_recipes.parallel.routing;

import com.more_recipes.even_more_recipes.logistics_node.AddressFilter;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.logistics.box.PackageItem;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * One lane's routing on a Routed machine: which packages the lane opens and processes ({@link #filter}, the same
 * allow/block list a Logistics Node uses), and where the repacked result is sent ({@link #output}; blank keeps each
 * package's own address).
 * <p>
 * An empty filter accepts no packages, so a lane nobody configured treats packages like any other item (as the
 * Parallel machines do). Block mode with an empty list accepts every package.
 */
public record LaneRoute(AddressFilter filter, String output) {

    public static final LaneRoute EMPTY = new LaneRoute(AddressFilter.EMPTY, "");

    public static final Codec<LaneRoute> CODEC = RecordCodecBuilder.create(i -> i.group(
        AddressFilter.CODEC.optionalFieldOf("filter", AddressFilter.EMPTY).forGetter(LaneRoute::filter),
        Codec.STRING.optionalFieldOf("output", "").forGetter(LaneRoute::output)
    ).apply(i, LaneRoute::of));

    public static final StreamCodec<ByteBuf, LaneRoute> STREAM_CODEC = StreamCodec.composite(
        AddressFilter.STREAM_CODEC, LaneRoute::filter,
        ByteBufCodecs.stringUtf8(AddressFilter.MAX_ADDRESS_LENGTH * 4), LaneRoute::output,
        LaneRoute::of);

    /** Trims and limits the output address, so anything decoded or typed ends up valid. */
    public static LaneRoute of(AddressFilter filter, String output) {
        String trimmed = output.trim();
        if (trimmed.length() > AddressFilter.MAX_ADDRESS_LENGTH)
            trimmed = trimmed.substring(0, AddressFilter.MAX_ADDRESS_LENGTH);
        return new LaneRoute(filter, trimmed);
    }

    public boolean isEmpty() {
        return filter.isEmpty() && output.isEmpty();
    }

    /** Whether this lane opens and processes the package (false for anything that isn't a package). */
    public boolean accepts(ItemStack stack) {
        return PackageItem.isPackage(stack) && !filter.isEmpty() && filter.allows(PackageItem.getAddress(stack));
    }

    /** The address a result repacked from a package with {@code packageAddress} is sent to. */
    public String outputFor(String packageAddress) {
        return output.isEmpty() ? packageAddress : output;
    }
}
