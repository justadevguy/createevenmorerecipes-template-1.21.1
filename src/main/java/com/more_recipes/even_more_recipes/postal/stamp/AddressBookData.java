package com.more_recipes.even_more_recipes.postal.stamp;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The addresses of an Address Book (at most {@link #MAX}) and which one is selected. */
public record AddressBookData(List<String> addresses, int selected) {

    public static final int MAX = 16;
    public static final AddressBookData EMPTY = new AddressBookData(List.of(), 0);

    public static final Codec<AddressBookData> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.STRING.listOf().fieldOf("addresses").forGetter(AddressBookData::addresses),
        Codec.INT.optionalFieldOf("selected", 0).forGetter(AddressBookData::selected)
    ).apply(i, AddressBookData::new));

    public static final StreamCodec<ByteBuf, AddressBookData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), AddressBookData::addresses,
        ByteBufCodecs.VAR_INT, AddressBookData::selected,
        AddressBookData::new);

    /** The selected address, or "" for an empty book. */
    public String current() {
        return addresses.isEmpty() ? "" : addresses.get(Math.floorMod(selected, addresses.size()));
    }

    /** Adds (and selects) an address; the same book back when it is already there or the book is full. */
    public AddressBookData with(String address) {
        int at = addresses.indexOf(address);
        if (at >= 0)
            return new AddressBookData(addresses, at);
        if (addresses.size() >= MAX)
            return this;
        List<String> list = new ArrayList<>(addresses);
        list.add(address);
        return new AddressBookData(List.copyOf(list), list.size() - 1);
    }

    public AddressBookData cycled(int delta) {
        return addresses.isEmpty() ? this : new AddressBookData(addresses, Math.floorMod(selected + delta, addresses.size()));
    }

    /** Without the selected address. */
    public AddressBookData withoutCurrent() {
        if (addresses.isEmpty())
            return this;
        List<String> list = new ArrayList<>(addresses);
        list.remove(Math.floorMod(selected, list.size()));
        return new AddressBookData(List.copyOf(list), Math.max(0, Math.min(selected, list.size() - 1)));
    }
}
