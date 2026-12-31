package com.more_recipes.even_more_recipes.postal.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** What a Receipt says: the shop's owner, what was bought, what was paid, the buyer and the game day. */
public record ReceiptData(String shop, ItemStack goods, ItemStack price, String buyer, long day) {

    public static final Codec<ReceiptData> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.STRING.fieldOf("shop").forGetter(ReceiptData::shop),
        ItemStack.CODEC.fieldOf("goods").forGetter(ReceiptData::goods),
        ItemStack.CODEC.fieldOf("price").forGetter(ReceiptData::price),
        Codec.STRING.fieldOf("buyer").forGetter(ReceiptData::buyer),
        Codec.LONG.fieldOf("day").forGetter(ReceiptData::day)
    ).apply(i, ReceiptData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ReceiptData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, ReceiptData::shop,
        ItemStack.STREAM_CODEC, ReceiptData::goods,
        ItemStack.STREAM_CODEC, ReceiptData::price,
        ByteBufCodecs.STRING_UTF8, ReceiptData::buyer,
        ByteBufCodecs.VAR_LONG, ReceiptData::day,
        ReceiptData::new);
}
