package com.more_recipes.even_more_recipes.travel.station;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** The named Waypoint Signposts of one dimension, so reading a post never scans the world. */
public class SignpostData extends SavedData {

    private final Map<BlockPos, String> posts = new HashMap<>();

    static SignpostData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(SignpostData::new, SignpostData::load), "createevenmorerecipes_signposts");
    }

    Map<BlockPos, String> posts() {
        return posts;
    }

    void put(BlockPos pos, String name) {
        if (!name.equals(posts.put(pos.immutable(), name)))
            setDirty();
    }

    void remove(BlockPos pos) {
        if (posts.remove(pos) != null)
            setDirty();
    }

    private static SignpostData load(CompoundTag tag, HolderLookup.Provider registries) {
        SignpostData data = new SignpostData();
        for (Tag entry : tag.getList("Posts", Tag.TAG_COMPOUND)) {
            CompoundTag post = (CompoundTag) entry;
            data.posts.put(BlockPos.of(post.getLong("Pos")), post.getString("Name"));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        posts.forEach((pos, name) -> {
            CompoundTag post = new CompoundTag();
            post.putLong("Pos", pos.asLong());
            post.putString("Name", name);
            list.add(post);
        });
        tag.put("Posts", list);
        return tag;
    }
}
