package com.more_recipes.even_more_recipes.millworks.instruments;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Which items are breeding food for some animal. 1.21.1 has no item tags for it (the animals hard-code their food), so the
 * answer is read from the animals themselves: once per server run a throw-away instance of every {@link Animal} entity type
 * (modded ones too) is created and asked {@code isFood}. The result is cached per item and dropped when the server stops.
 */
final class AnimalFood {

    private static List<Animal> samples;
    private static final Map<Item, Boolean> CACHE = new HashMap<>();
    private static boolean hooked;

    static boolean isFood(Level level, ItemStack stack) {
        if (stack.isEmpty())
            return false;
        if (!hooked) {
            hooked = true;
            NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> {
                samples = null;
                CACHE.clear();
            });
        }
        return CACHE.computeIfAbsent(stack.getItem(), item -> {
            for (Animal animal : samples(level))
                if (animal.isFood(new ItemStack(item)))
                    return true;
            return false;
        });
    }

    private static List<Animal> samples(Level level) {
        if (samples == null) {
            List<Animal> found = new ArrayList<>();
            for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
                try {
                    Entity entity = type.create(level);
                    if (entity instanceof Animal animal)
                        found.add(animal);
                } catch (Exception | LinkageError ignored) {
                    // a modded entity that cannot be built without a world position
                }
            }
            samples = found;
        }
        return samples;
    }

    private AnimalFood() {}
}
