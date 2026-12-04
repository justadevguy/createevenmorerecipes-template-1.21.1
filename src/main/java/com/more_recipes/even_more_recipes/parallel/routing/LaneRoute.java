package com.more_recipes.even_more_recipes.parallel.routing;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.logistics_node.AddressFilter;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * One lane's routing on a Routed machine: which packages the lane opens and processes ({@link #filter}, the same
 * allow/block list a Logistics Node uses), and where the repacked result is sent ({@link #output}; blank keeps each
 * package's own address). On the Assembly Station a lane also has a {@link #result}: the item it assembles (air
 * falls back to the filter on top).
 * <p>
 * An empty filter accepts no packages, so a lane nobody configured treats packages like any other item (as the
 * Parallel machines do). Block mode with an empty list accepts every package.
 */
public record LaneRoute(AddressFilter filter, String output, Item result) {

    public static final LaneRoute EMPTY = new LaneRoute(AddressFilter.EMPTY, "", Items.AIR);

    public static final Codec<LaneRoute> CODEC = RecordCodecBuilder.create(i -> i.group(
        AddressFilter.CODEC.optionalFieldOf("filter", AddressFilter.EMPTY).forGetter(LaneRoute::filter),
        Codec.STRING.optionalFieldOf("output", "").forGetter(LaneRoute::output),
        BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("result", Items.AIR).forGetter(LaneRoute::result)
    ).apply(i, LaneRoute::of));

    public static final StreamCodec<RegistryFriendlyByteBuf, LaneRoute> STREAM_CODEC = StreamCodec.composite(
        AddressFilter.STREAM_CODEC, LaneRoute::filter,
        ByteBufCodecs.stringUtf8(AddressFilter.MAX_ADDRESS_LENGTH * 4), LaneRoute::output,
        ByteBufCodecs.idMapper(BuiltInRegistries.ITEM), LaneRoute::result,
        LaneRoute::of);

    public static LaneRoute of(AddressFilter filter, String output) {
        return of(filter, output, Items.AIR);
    }

    /** Trims and limits the output address, so anything decoded or typed ends up valid. */
    public static LaneRoute of(AddressFilter filter, String output, Item result) {
        String trimmed = output.trim();
        if (trimmed.length() > AddressFilter.MAX_ADDRESS_LENGTH)
            trimmed = trimmed.substring(0, AddressFilter.MAX_ADDRESS_LENGTH);
        return new LaneRoute(filter, trimmed, result);
    }

    public boolean isEmpty() {
        return filter.isEmpty() && output.isEmpty() && result == Items.AIR;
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
