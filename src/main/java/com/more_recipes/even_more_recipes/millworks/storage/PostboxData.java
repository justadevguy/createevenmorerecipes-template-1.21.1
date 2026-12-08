package com.more_recipes.even_more_recipes.millworks.storage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Per dimension: the names of the named postboxes (name to position) and the mail in transit (target name, stack,
 * game time of delivery). Mail waits here until the target postbox is loaded and has room.
 */
public class PostboxData extends SavedData {

    private static final String ID = "createevenmorerecipes_postboxes";

    public record Mail(String target, ItemStack stack, long deliverAt) {}

    private final Map<String, BlockPos> names = new HashMap<>();
    private final List<Mail> pending = new ArrayList<>();

    public static PostboxData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(PostboxData::new, PostboxData::load, null), ID);
    }

    /** True when {@code name} is now (or already was) this postbox's. A name whose old holder is gone is taken over. */
    public boolean claim(ServerLevel level, String name, BlockPos pos) {
        BlockPos holder = names.get(name);
        if (holder != null && !holder.equals(pos)) {
            boolean stale = level.isLoaded(holder)
                && !(level.getBlockEntity(holder) instanceof PostboxBlockEntity other && name.equals(other.name()));
            if (!stale)
                return false;
        }
        if (!pos.equals(holder)) {
            names.put(name, pos.immutable());
            setDirty();
        }
        return true;
    }

    public void release(String name, BlockPos pos) {
        if (pos.equals(names.get(name))) {
            names.remove(name);
            setDirty();
        }
    }

    @Nullable
    public BlockPos find(String name) {
        return names.get(name);
    }

    public void addMail(String target, ItemStack stack, long deliverAt) {
        pending.add(new Mail(target, stack, deliverAt));
        setDirty();
    }

    /** Removes and returns the mail for {@code target} that is due. */
    public List<Mail> takeDue(String target, long now) {
        List<Mail> due = null;
        for (Iterator<Mail> it = pending.iterator(); it.hasNext();) {
            Mail mail = it.next();
            if (mail.deliverAt <= now && mail.target.equals(target)) {
                if (due == null)
                    due = new ArrayList<>();
                due.add(mail);
                it.remove();
            }
        }
        if (due != null)
            setDirty();
        return due == null ? List.of() : due;
    }

    public boolean hasMailFor(String target) {
        for (Mail mail : pending)
            if (mail.target.equals(target))
                return true;
        return false;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag nameList = new ListTag();
        names.forEach((name, pos) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("Name", name);
            entry.put("Pos", NbtUtils.writeBlockPos(pos));
            nameList.add(entry);
        });
        tag.put("Names", nameList);
        ListTag mailList = new ListTag();
        for (Mail mail : pending) {
            CompoundTag entry = new CompoundTag();
            entry.putString("Target", mail.target);
            entry.putLong("At", mail.deliverAt);
            entry.put("Stack", mail.stack.save(registries));
            mailList.add(entry);
        }
        tag.put("Mail", mailList);
        return tag;
    }

    private static PostboxData load(CompoundTag tag, HolderLookup.Provider registries) {
        PostboxData data = new PostboxData();
        for (Tag t : tag.getList("Names", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) t;
            NbtUtils.readBlockPos(entry, "Pos").ifPresent(pos -> data.names.put(entry.getString("Name"), pos));
        }
        for (Tag t : tag.getList("Mail", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) t;
            ItemStack.parse(registries, entry.getCompound("Stack")).ifPresent(
                stack -> data.pending.add(new Mail(entry.getString("Target"), stack, entry.getLong("At"))));
        }
        return data;
    }
}
