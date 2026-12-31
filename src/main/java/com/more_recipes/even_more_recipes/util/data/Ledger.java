package com.more_recipes.even_more_recipes.util.data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.function.UnaryOperator;

/**
 * A world-wide record of one kind of thing, saved with the overworld: declare {@code Ledger<E> LEDGER = Ledger.of("name", codec)}
 * and use {@code LEDGER.get(server)}. Keys are free strings (a player's uuid, a network, an address); changes through
 * {@code put}, {@code remove} and {@code edit} are saved.
 */
public final class Ledger<E> {

    private final String name;
    private final Codec<Map<String, E>> codec;

    private Ledger(String name, Codec<E> entry) {
        this.name = name;
        this.codec = Codec.unboundedMap(Codec.STRING, entry);
    }

    public static <E> Ledger<E> of(String name, Codec<E> entry) {
        return new Ledger<>(CreateEvenMoreRecipes.MODID + "_" + name, entry);
    }

    public Book get(MinecraftServer server) {
        return server.overworld().getDataStorage()
            .computeIfAbsent(new SavedData.Factory<>(Book::new, this::load), name);
    }

    private Book load(CompoundTag tag, HolderLookup.Provider registries) {
        Book book = new Book();
        codec.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.getCompound("Entries"))
            .resultOrPartial(error -> LogUtils.getLogger().error("Bad ledger {}: {}", name, error))
            .ifPresent(book.entries::putAll);
        return book;
    }

    public final class Book extends SavedData {

        private final Map<String, E> entries = new LinkedHashMap<>();

        public E get(String key) {
            return entries.get(key);
        }

        public Map<String, E> entries() {
            return Collections.unmodifiableMap(entries);
        }

        public void put(String key, E entry) {
            entries.put(key, entry);
            setDirty();
        }

        public void remove(String key) {
            if (entries.remove(key) != null)
                setDirty();
        }

        /** Replaces the entry with {@code change} of it, starting from {@code start} when there is none. */
        public E edit(String key, E start, UnaryOperator<E> change) {
            E next = change.apply(entries.getOrDefault(key, start));
            put(key, next);
            return next;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            codec.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), entries)
                .resultOrPartial(error -> LogUtils.getLogger().error("Unsaved ledger {}: {}", name, error))
                .ifPresent(encoded -> tag.put("Entries", encoded));
            return tag;
        }
    }
}
