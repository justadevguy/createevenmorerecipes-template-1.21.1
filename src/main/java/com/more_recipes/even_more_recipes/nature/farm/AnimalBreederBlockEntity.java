package com.more_recipes.even_more_recipes.nature.farm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Animal Breeder: puts pairs of adult animals in love with the food in its nine-slot store, per species, so they
 * breed by themselves. It stops feeding a species once {@value #BASE_CAP} animals of it (adults and babies, Compressed
 * {@value #COMPRESSED_CAP}) are in reach, which keeps farms from running away. One animal fed is one job; a pair needs two
 * fed animals and two food items. Insert-only item handler; any item may be stored, only real feed is used.
 */
public class AnimalBreederBlockEntity extends CropAreaBlockEntity {

    @Override
    public boolean isAnimalMachine() {
        return true;
    }

    public static final int BASE_CAP = 12, COMPRESSED_CAP = 24;

    private final IItemHandler outside = restricted(inventory, true, false);

    public AnimalBreederBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    public int populationCap() {
        return compressed ? COMPRESSED_CAP : BASE_CAP;
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        return true;
    }

    @Override
    public IItemHandler handler() {
        return outside;
    }

    @Override
    protected void pass(ServerLevel server, int radius, int actions) {
        Map<EntityType<?>, List<Animal>> bySpecies = new HashMap<>();
        for (Animal animal : entitiesInReach(server, radius, Animal.class))
            bySpecies.computeIfAbsent(animal.getType(), t -> new ArrayList<>()).add(animal);
        int fed = 0;
        for (List<Animal> herd : bySpecies.values()) {
            if (herd.size() >= populationCap())
                continue;
            List<Animal> adults = herd.stream().filter(a -> a.getAge() == 0 && a.canFallInLove()).toList();
            for (int i = 0; i + 1 < adults.size() && fed + 2 <= actions; i += 2) {
                Animal first = adults.get(i), second = adults.get(i + 1);
                int slot = feedSlot(first, 2);
                if (slot < 0 || !second.isFood(inventory.getStackInSlot(slot)))
                    continue;
                inventory.extractItem(slot, 2, false);
                first.setInLove(null);
                second.setInLove(null);
                fed += 2;
            }
        }
        if (fed > 0)
            server.playSound(null, worldPosition, SoundEvents.CHICKEN_AMBIENT, SoundSource.BLOCKS, 0.4f, 1.2f);
    }

    /** A slot holding at least {@code count} items this animal eats, or -1. */
    private int feedSlot(Animal animal, int count) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.getCount() >= count && animal.isFood(stack))
                return i;
        }
        return -1;
    }
}
