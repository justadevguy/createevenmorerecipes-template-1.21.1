package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** What an Order Ticket holds: the logistics network to order from and up to {@link #MAX_LINES} items with amounts. */
public record TrolleyOrder(Optional<UUID> network, List<Line> lines) {

    public static final int MAX_LINES = 9;
    public static final int MAX_COUNT = 999;
    public static final TrolleyOrder EMPTY = new TrolleyOrder(Optional.empty(), List.of());

    /** One item (a stack of count 1) and how many of it. */
    public record Line(ItemStack item, int count) {

        static final Codec<Line> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.CODEC.fieldOf("item").forGetter(Line::item),
            Codec.INT.fieldOf("count").forGetter(Line::count)).apply(i, Line::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Line> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, Line::item, ByteBufCodecs.VAR_INT, Line::count, Line::new);

        @Override
        public boolean equals(Object o) {
            return o instanceof Line l && count == l.count && ItemStack.matches(item, l.item);
        }

        @Override
        public int hashCode() {
            return ItemStack.hashItemAndComponents(item) * 31 + count;
        }
    }

    public static final Codec<TrolleyOrder> CODEC = RecordCodecBuilder.create(i -> i.group(
        UUIDUtil.CODEC.optionalFieldOf("network").forGetter(TrolleyOrder::network),
        Line.CODEC.listOf().optionalFieldOf("lines", List.of()).forGetter(TrolleyOrder::lines)).apply(i, TrolleyOrder::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, TrolleyOrder> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), TrolleyOrder::network,
        Line.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LINES)), TrolleyOrder::lines, TrolleyOrder::new);

    public TrolleyOrder tuned(UUID id) {
        return new TrolleyOrder(Optional.of(id), lines);
    }

    /** Adds {@code count} of the item (to its line, or a new one); null when all lines are used. */
    public TrolleyOrder with(ItemStack stack, int count) {
        List<Line> next = new ArrayList<>(lines);
        for (int i = 0; i < next.size(); i++) {
            Line line = next.get(i);
            if (ItemStack.isSameItemSameComponents(line.item(), stack)) {
                next.set(i, new Line(line.item(), Math.min(MAX_COUNT, line.count() + count)));
                return new TrolleyOrder(network, List.copyOf(next));
            }
        }
        if (next.size() >= MAX_LINES)
            return null;
        next.add(new Line(stack.copyWithCount(1), Math.min(MAX_COUNT, count)));
        return new TrolleyOrder(network, List.copyOf(next));
    }

    public TrolleyOrder cleared() {
        return new TrolleyOrder(network, List.of());
    }

    /** The line an item belongs to, or null. */
    public Line line(ItemStack stack) {
        for (Line line : lines)
            if (ItemStack.isSameItemSameComponents(line.item(), stack))
                return line;
        return null;
    }
}
