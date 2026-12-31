package com.more_recipes.even_more_recipes.logistics2.orders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The saved order of an Order Slip: what to order and the address the packages are sent to. */
public record OrderSlipData(PackageOrderWithCrafts order, String address) {

    public static final Codec<OrderSlipData> CODEC = RecordCodecBuilder.create(i -> i.group(
        PackageOrderWithCrafts.CODEC.fieldOf("order").forGetter(OrderSlipData::order),
        Codec.STRING.fieldOf("address").forGetter(OrderSlipData::address)
    ).apply(i, OrderSlipData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, OrderSlipData> STREAM_CODEC = StreamCodec.composite(
        PackageOrderWithCrafts.STREAM_CODEC, OrderSlipData::order,
        ByteBufCodecs.STRING_UTF8, OrderSlipData::address,
        OrderSlipData::new);
}
