package com.more_recipes.even_more_recipes.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

/**
 * A new metal tier's blocks from one call: casing, encased shaft and cogwheels, plating set, grating, catwalk, bars, door and lamp
 * ({@link MetalDecorSet}). Written by {@code "blocks": True} on a metal of {@code tools/tables/metals_table.py}.
 */
public final class MetalBlocks {

    /** The sets by metal id, in the order they were made. */
    private static final Map<String, MetalDecorSet<Shaft, Cogwheel>> ALL = new LinkedHashMap<>();

    private MetalBlocks() {}

    public static void set(String id, MapColor colour, float hardness, float resistance) {
        @SuppressWarnings("unchecked")
        MetalDecorSet<Shaft, Cogwheel>[] self = new MetalDecorSet[1];
        self[0] = new MetalDecorSet<>(id, colour, hardness, resistance,
            properties -> new Shaft(properties, () -> self[0]),
            (properties, large) -> new Cogwheel(properties, large, () -> self[0]));
        ALL.put(id, self[0]);
    }

    public static void commonSetup() {
        ALL.values().forEach(MetalDecorSet::commonSetup);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        ALL.values().forEach(set -> items.addAll(set.tabItems()));
        return items;
    }

    public static Map<String, MetalDecorSet<Shaft, Cogwheel>> all() {
        return ALL;
    }

    public static class Shaft extends EncasedShaftBlock {
        private final Supplier<MetalDecorSet<Shaft, Cogwheel>> set;

        Shaft(Properties properties, Supplier<MetalDecorSet<Shaft, Cogwheel>> set) {
            super(properties, () -> set.get().casing.get());
            this.set = set;
        }

        @Override
        public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
            return set.get().shaftBe.get();
        }
    }

    public static class Cogwheel extends EncasedCogwheelBlock {
        private final Supplier<MetalDecorSet<Shaft, Cogwheel>> set;

        Cogwheel(Properties properties, boolean large, Supplier<MetalDecorSet<Shaft, Cogwheel>> set) {
            super(properties, large, () -> set.get().casing.get());
            this.set = set;
        }

        @Override
        public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
            return isLarge ? set.get().largeCogwheelBe.get() : set.get().cogwheelBe.get();
        }
    }
}
