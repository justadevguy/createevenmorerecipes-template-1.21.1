package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * What a table-made farm machine does in one pass over its area. Ids are full ("minecraft:sheep"); a block spec may be a tag
 * ("#minecraft:crops"). Each pass does at most {@code actions} things and nothing when its output would not fit.
 */
public interface FarmWork {

    void pass(FarmWorkBlockEntity machine, ServerLevel level, int radius, int actions);

    /** Whether this item may be put into the machine from outside. */
    default boolean takes(ItemStack stack) {
        return false;
    }

    default boolean animals() {
        return false;
    }

    /**
     * Every adult of these animals in reach gives the products, at most once every {@code cooldown} ticks each; with a feed one is
     * used up for it.
     */
    static FarmWork animals(List<String> kinds, List<String> products, String feed, int cooldown) {
        return gather(kinds, products, null, feed, cooldown);
    }

    /**
     * Like {@link #animals} for illagers: a raid captain gives {@code captain} in place of the products. Products may be written
     * with a count ("4x id"). The mobs are not hurt.
     */
    static FarmWork raiders(List<String> kinds, List<String> products, List<String> captain, int cooldown) {
        return gather(kinds, products, captain, null, cooldown);
    }

    private static FarmWork gather(List<String> kinds, List<String> products, List<String> captain, String feed, int cooldown) {
        Set<ResourceLocation> types = kinds.stream().map(ResourceLocation::parse).collect(java.util.stream.Collectors.toSet());
        return new FarmWork() {
            @Override
            public void pass(FarmWorkBlockEntity machine, ServerLevel level, int radius, int actions) {
                String key = "cemr_farm_" + BuiltInRegistries.BLOCK.getKey(machine.getBlockState().getBlock()).getPath()
                    .replace("supercompressed_", "").replace("compressed_", "");
                List<ItemStack> plain = products.stream().map(FarmWork::stack).toList();
                List<ItemStack> leading = captain == null ? plain : captain.stream().map(FarmWork::stack).toList();
                int done = 0;
                for (LivingEntity animal : machine.entitiesInReach(level, radius, LivingEntity.class)) {
                    if (done >= actions)
                        break;
                    List<ItemStack> made = animal instanceof Raider raider && raider.isCaptain() ? leading : plain;
                    if (!machine.fits(made))
                        continue;
                    if (animal.isBaby() || !types.contains(BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType())))
                        continue;
                    int slot = feed == null ? -1 : machine.slotOf(item(feed));
                    if (feed != null && slot < 0)
                        break;
                    if (!CropAreaBlockEntity.cooldownOver(animal, key, level.getGameTime(), cooldown))
                        continue;
                    if (slot >= 0)
                        machine.inventory().extractItem(slot, 1, false);
                    made.forEach(stack -> machine.store(stack.copy()));
                    done++;
                }
                if (done > 0)
                    level.playSound(null, machine.getBlockPos(), SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, 1.0f);
            }

            @Override
            public boolean takes(ItemStack stack) {
                return feed != null && stack.is(item(feed));
            }

            @Override
            public boolean animals() {
                return true;
            }
        };
    }

    /** Ripe plants (their "age" at its highest) give their drops and start over; a plant without an age is broken. */
    static FarmWork harvest(String blocks) {
        return (machine, level, radius, actions) -> machine.eachBlock(level, radius, actions, -CropAreaBlockEntity.DEPTH, 0, (pos, state) -> {
            if (!matches(state, blocks))
                return false;
            Property<?> property = state.getBlock().getStateDefinition().getProperty("age");
            IntegerProperty age = property instanceof IntegerProperty found ? found : null;
            if (age != null && state.getValue(age) < java.util.Collections.max(age.getPossibleValues()))
                return false;
            return machine.reap(level, pos, state, age == null ? null
                : state.setValue(age, java.util.Collections.min(age.getPossibleValues())));
        });
    }

    /** Stalks that stand on their own kind are cut; the lowest block stays and grows again. */
    static FarmWork stalks(String blocks) {
        return (machine, level, radius, actions) -> machine.eachBlock(level, radius, actions, -CropAreaBlockEntity.DEPTH, 6,
            (pos, state) -> matches(state, blocks) && level.getBlockState(pos.below()).is(state.getBlock())
                && machine.reap(level, pos, state, null));
    }

    /** Plants the seeds it holds (anything that places a block) on free spots above the soil. */
    static FarmWork plant(String soil) {
        return new FarmWork() {
            @Override
            public void pass(FarmWorkBlockEntity machine, ServerLevel level, int radius, int actions) {
                machine.eachBlock(level, radius, actions, -CropAreaBlockEntity.DEPTH, 0, (pos, state) -> {
                    BlockPos above = pos.above();
                    if (!matches(state, soil) || !level.getBlockState(above).isAir())
                        return false;
                    for (int slot = 0; slot < machine.inventory().getSlots(); slot++)
                        if (machine.inventory().getStackInSlot(slot).getItem() instanceof BlockItem seed
                                && seed.getBlock().defaultBlockState().canSurvive(level, above)) {
                            level.setBlock(above, seed.getBlock().defaultBlockState(), Block.UPDATE_ALL);
                            machine.inventory().extractItem(slot, 1, false);
                            return true;
                        }
                    return false;
                });
            }

            @Override
            public boolean takes(ItemStack stack) {
                return stack.getItem() instanceof BlockItem;
            }
        };
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    private static ItemStack stack(String spec) {
        int space = spec.indexOf("x ");
        return space < 0 ? new ItemStack(item(spec))
            : new ItemStack(item(spec.substring(space + 2)), Integer.parseInt(spec.substring(0, space)));
    }

    private static boolean matches(BlockState state, String spec) {
        return spec.startsWith("#")
            ? state.is(TagKey.create(Registries.BLOCK, ResourceLocation.parse(spec.substring(1))))
            : BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(ResourceLocation.parse(spec));
    }
}
