package com.more_recipes.even_more_recipes.kinetic.stats;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.kinetic.storage.FlywheelAccumulatorBlockEntity;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * A server-side summary of the kinetic network one block belongs to: capacity, stress, size, sources, the member's
 * RPM, the accumulators' total charge and the biggest consumers. It walks the network's members once, so callers
 * should take one at most every 20 ticks (the Kinetic Monitor does; the Kinetic Goggles will).
 */
public final class KineticNetworkStats {

    public static final int TOP_CONSUMERS = 5;

    /** One consumer line: a block type and the stress (SU) all members of that type put on the network. */
    public record Consumer(Block block, float stress) {}

    public record Snapshot(float capacity, float stress, int size, int sources, float rpm, boolean overstressed,
                           long stored, long storage, int accumulators, List<Consumer> topConsumers) {

        public static final Snapshot EMPTY = new Snapshot(0, 0, 0, 0, 0, false, 0, 0, 0, List.of());

        /** Stress over capacity: 0 when idle, infinite with load and no capacity. */
        public float usage() {
            return KineticNetworkStats.usage(capacity, stress);
        }

        public float storedFraction() {
            return storage == 0 ? 0 : stored / (float) storage;
        }

        public CompoundTag write() {
            CompoundTag tag = new CompoundTag();
            tag.putFloat("Capacity", capacity);
            tag.putFloat("Stress", stress);
            tag.putInt("Size", size);
            tag.putInt("Sources", sources);
            tag.putFloat("Rpm", rpm);
            tag.putBoolean("Overstressed", overstressed);
            tag.putLong("Stored", stored);
            tag.putLong("Storage", storage);
            tag.putInt("Accumulators", accumulators);
            ListTag consumers = new ListTag();
            for (Consumer consumer : topConsumers) {
                CompoundTag entry = new CompoundTag();
                entry.putString("Block", BuiltInRegistries.BLOCK.getKey(consumer.block()).toString());
                entry.putFloat("Stress", consumer.stress());
                consumers.add(entry);
            }
            tag.put("Consumers", consumers);
            return tag;
        }

        public static Snapshot read(CompoundTag tag) {
            List<Consumer> consumers = new ArrayList<>();
            for (Tag t : tag.getList("Consumers", Tag.TAG_COMPOUND)) {
                CompoundTag entry = (CompoundTag) t;
                ResourceLocation id = ResourceLocation.tryParse(entry.getString("Block"));
                Block block = id == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(id);
                consumers.add(new Consumer(block, entry.getFloat("Stress")));
            }
            return new Snapshot(tag.getFloat("Capacity"), tag.getFloat("Stress"), tag.getInt("Size"), tag.getInt("Sources"),
                tag.getFloat("Rpm"), tag.getBoolean("Overstressed"), tag.getLong("Stored"), tag.getLong("Storage"),
                tag.getInt("Accumulators"), List.copyOf(consumers));
        }
    }

    private KineticNetworkStats() {}

    public static float usage(float capacity, float stress) {
        if (capacity > 0)
            return stress / capacity;
        return stress > 0 ? Float.POSITIVE_INFINITY : 0;
    }

    /** The network {@code member} is part of (server side; {@link Snapshot#EMPTY} when it has none). */
    public static Snapshot snapshot(KineticBlockEntity member) {
        if (member.getLevel() == null || member.getLevel().isClientSide || !member.hasNetwork())
            return Snapshot.EMPTY;
        KineticNetwork network = member.getOrCreateNetwork();
        float capacity = network.calculateCapacity();
        float stress = network.calculateStress();

        Map<Block, float[]> byBlock = new IdentityHashMap<>();
        long stored = 0, storage = 0;
        int accumulators = 0;
        for (KineticBlockEntity be : network.members.keySet()) {
            if (be instanceof FlywheelAccumulatorBlockEntity accumulator) {
                stored += accumulator.stored();
                storage += accumulator.storageCapacity();
                accumulators++;
            }
            float su = network.getActualStressOf(be);
            if (su > 0)
                byBlock.computeIfAbsent(be.getBlockState().getBlock(), b -> new float[1])[0] += su;
        }
        List<Consumer> top = byBlock.entrySet().stream()
            .map(e -> new Consumer(e.getKey(), e.getValue()[0]))
            .sorted(Comparator.comparingDouble(Consumer::stress).reversed())
            .limit(TOP_CONSUMERS)
            .toList();
        boolean overstressed = StressImpact.isEnabled() && capacity < stress;
        return new Snapshot(capacity, stress, network.getSize(), network.sources.size(), member.getSpeed(), overstressed,
            stored, storage, accumulators, top);
    }
}
