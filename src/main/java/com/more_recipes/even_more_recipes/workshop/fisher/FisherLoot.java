package com.more_recipes.even_more_recipes.workshop.fisher;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * What a Mechanical Fisher catches. Water fishing rolls one of vanilla's three fishing sub-tables (fish, junk,
 * treasure; the main table needs a real fishing hook entity for treasure) by weights: vanilla's own at Luck 0 (85 / 10
 * / 5) unless the bait in the Fisher changes them. Lava fishing rolls {@link #NETHER_FISHING}, which has no metal.
 * <p>
 * Bait is an item-tag driven table ({@link Bait}); the numbers in the lang text and the CLAUDE.md are copied by hand.
 */
public final class FisherLoot {

    public static final ResourceKey<LootTable> NETHER_FISHING = ResourceKey.create(Registries.LOOT_TABLE,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gameplay/nether_fishing"));

    /** A category of vanilla's fishing loot. */
    public enum Category {
        FISH(BuiltInLootTables.FISHING_FISH), JUNK(BuiltInLootTables.FISHING_JUNK), TREASURE(BuiltInLootTables.FISHING_TREASURE);

        public final ResourceKey<LootTable> table;

        Category(ResourceKey<LootTable> table) {
            this.table = table;
        }
    }

    /** Category weights: fish, junk, treasure (vanilla's at Luck 0). */
    public record Odds(int fish, int junk, int treasure) {
        public static final Odds BASE = new Odds(85, 10, 5);

        public int total() {
            return fish + junk + treasure;
        }

        public Category roll(RandomSource random) {
            int r = random.nextInt(total());
            if (r < fish)
                return Category.FISH;
            return r < fish + junk ? Category.JUNK : Category.TREASURE;
        }

        /** Percent of one category, for display. */
        public int percent(Category category) {
            int value = switch (category) {
                case FISH -> fish;
                case JUNK -> junk;
                case TREASURE -> treasure;
            };
            return Math.round(value * 100f / total());
        }
    }

    /**
     * Bait kinds, each an item tag {@code createevenmorerecipes:fishing_bait/<id>} (a data pack can add items).
     * One bait item is used up per catch (a Compressed Fisher's 3 rolls share it). The first kind whose tag holds the
     * item wins. {@code speed} multiplies the progress per tick while the bait is in the slot.
     */
    public enum Bait {
        /** Earthworms and grubs: nearly all fish, and the quickest catch of the good baits. */
        WORMS("worms", new Odds(94, 3, 3), 1.75f),
        /** Seeds, bread, wheat, small fish: more fish and a quicker catch. */
        FISH("fish", new Odds(92, 6, 2), 1.25f),
        /** Glow berries, amethyst, prismarine: a real chance at treasure. */
        TREASURE("treasure", new Odds(70, 10, 20), 1f),
        /** Rotten flesh, spider eyes, poisonous potatoes: very quick, very junky. */
        CHUM("chum", new Odds(78, 20, 2), 1.5f);

        public final String id;
        public final TagKey<net.minecraft.world.item.Item> tag;
        public final Odds odds;
        public final float speed;

        Bait(String id, Odds odds, float speed) {
            this.id = id;
            this.tag = TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fishing_bait/" + id));
            this.odds = odds;
            this.speed = speed;
        }
    }

    private static final ItemStack ROD = new ItemStack(Items.FISHING_ROD);

    private FisherLoot() {}

    /** The bait kind of an item, or null when it is no bait. */
    public static @Nullable Bait baitFor(ItemStack stack) {
        if (stack.isEmpty())
            return null;
        for (Bait bait : Bait.values())
            if (stack.is(bait.tag))
                return bait;
        return null;
    }

    /** Odds with the given bait (null = none). */
    public static Odds oddsFor(@Nullable Bait bait) {
        return bait == null ? Odds.BASE : bait.odds;
    }

    private static LootParams params(ServerLevel level, Vec3 origin) {
        return new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, origin)
            .withParameter(LootContextParams.TOOL, ROD)
            .create(LootContextParamSets.FISHING);
    }

    /** One roll of vanilla's loot in the given category, as if a hook sat at {@code origin} (biome checks use it). */
    public static List<ItemStack> roll(ServerLevel level, Vec3 origin, Category category) {
        return rollTable(level, origin, category.table);
    }

    /** One roll of the lava table. */
    public static List<ItemStack> rollNether(ServerLevel level, Vec3 origin) {
        return rollTable(level, origin, NETHER_FISHING);
    }

    private static List<ItemStack> rollTable(ServerLevel level, Vec3 origin, ResourceKey<LootTable> key) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(key);
        return new ArrayList<>(table.getRandomItems(params(level, origin)));
    }
}
