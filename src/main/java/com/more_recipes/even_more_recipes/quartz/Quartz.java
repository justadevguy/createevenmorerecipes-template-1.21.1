package com.more_recipes.even_more_recipes.quartz;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.blazesteel.Blazesteel;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.quartz.growth.CrystalGrowing;
import com.simibubi.create.AllItems;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Quartz update's registrations (see {@link QuartzType} for the ladder and {@code guide/systems/quartz.md}):
 * every new infused, polished, tube, grown and flawless item, Cinder Quartz, the 11 budding blocks and their 44
 * buds and clusters (with block items), the Quartz Solution and Molten Quartz fluids, and the {@code crystal_growing}
 * recipe type. Loading the class (from {@link #init()}) registers everything; recipes are generated JSON.
 * <p>
 * Rose's and Ember's existing items are looked up through {@link #infused(QuartzType)} and friends rather than
 * registered again.
 */
public final class Quartz {
    private static final Map<QuartzType, DeferredItem<Item>> INFUSED = new EnumMap<>(QuartzType.class);
    private static final Map<QuartzType, DeferredItem<Item>> POLISHED = new EnumMap<>(QuartzType.class);
    private static final Map<QuartzType, DeferredItem<Item>> TUBES = new EnumMap<>(QuartzType.class);
    private static final Map<QuartzType, DeferredItem<Item>> GROWN = new EnumMap<>(QuartzType.class);
    private static final Map<QuartzType, DeferredItem<Item>> FLAWLESS = new EnumMap<>(QuartzType.class);
    private static final Map<QuartzType, DeferredBlock<BuddingQuartzBlock>> BUDDING = new EnumMap<>(QuartzType.class);
    private static final Map<QuartzType, DeferredItem<BlockItem>> BUDDING_ITEMS = new EnumMap<>(QuartzType.class);
    private static final Map<QuartzType, Map<BudStage, DeferredBlock<AmethystClusterBlock>>> BUDS =
        new EnumMap<>(QuartzType.class);
    private static final Map<QuartzType, Map<BudStage, DeferredItem<BlockItem>>> BUD_ITEMS =
        new EnumMap<>(QuartzType.class);

    /** The early Ember step: Ember Quartz is made from two of these and Molten Blaze. */
    public static final DeferredItem<Item> CINDER_QUARTZ = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(
        "cinder_quartz", new Item.Properties().fireResistant());

    /** The Growth Chamber's feed (not hot; a soft white-lilac tint). */
    public static final OreProcessing.Slurry QUARTZ_SOLUTION =
        OreProcessing.slurry("quartz_solution", 0xFFE9E4F0, false);
    /** Molten Quartz for Fused Quartz (Q15); the client draws it with the molten textures. */
    public static final OreProcessing.Slurry MOLTEN_QUARTZ = OreProcessing.molten("molten_quartz", 0xFFFFF4E0);

    static {
        for (QuartzType t : QuartzType.values()) {
            if (t.hasLadder()) {
                if (t.registersInfused())
                    INFUSED.put(t, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(t.infusedId().getPath()));
                if (t.registersPolished())
                    POLISHED.put(t, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(t.polishedId().getPath()));
                if (t.registersTube())
                    TUBES.put(t, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(t.tubeId().getPath()));
                GROWN.put(t, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(t.grownId().getPath()));
                FLAWLESS.put(t, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(t.flawlessId().getPath()));
            }
            DeferredBlock<BuddingQuartzBlock> budding = CreateEvenMoreRecipes.BLOCKS.registerBlock(
                t.buddingId().getPath(), props -> new BuddingQuartzBlock(props, t), buddingProperties(t));
            BUDDING.put(t, budding);
            BUDDING_ITEMS.put(t, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(budding));

            Map<BudStage, DeferredBlock<AmethystClusterBlock>> buds = new EnumMap<>(BudStage.class);
            Map<BudStage, DeferredItem<BlockItem>> budItems = new EnumMap<>(BudStage.class);
            for (BudStage stage : BudStage.values()) {
                DeferredBlock<AmethystClusterBlock> bud = CreateEvenMoreRecipes.BLOCKS.registerBlock(
                    stage.blockId(t), props -> new AmethystClusterBlock(stage.height, stage.offset, props),
                    budProperties(t, stage));
                buds.put(stage, bud);
                budItems.put(stage, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(bud));
            }
            BUDS.put(t, buds);
            BUD_ITEMS.put(t, budItems);
        }
    }

    private Quartz() {}

    /** Called from the mod constructor: loading the class adds everything above to our registers. */
    public static void init() {
        CrystalGrowing.init();
    }

    /** Vanilla Budding Amethyst's properties, but pushing is blocked (vanilla destroys); it drops itself. */
    private static BlockBehaviour.Properties buddingProperties(QuartzType t) {
        return BlockBehaviour.Properties.of()
            .mapColor(t.mapColor())
            .randomTicks()
            .strength(1.5F)
            .sound(SoundType.AMETHYST)
            .requiresCorrectToolForDrops()
            .pushReaction(PushReaction.BLOCK);
    }

    /** Vanilla amethyst bud / cluster properties with the type's map colour. */
    private static BlockBehaviour.Properties budProperties(QuartzType t, BudStage stage) {
        SoundType sound = switch (stage) {
            case SMALL -> SoundType.SMALL_AMETHYST_BUD;
            case MEDIUM -> SoundType.MEDIUM_AMETHYST_BUD;
            case LARGE -> SoundType.LARGE_AMETHYST_BUD;
            case CLUSTER -> SoundType.AMETHYST_CLUSTER;
        };
        return BlockBehaviour.Properties.of()
            .mapColor(t.mapColor())
            .forceSolidOn()
            .noOcclusion()
            .sound(sound)
            .strength(1.5F)
            .lightLevel(state -> stage.light)
            .pushReaction(PushReaction.DESTROY);
    }

    /** The infused quartz item (Create's Rose Quartz and our Ember Quartz included; Nether: {@code minecraft:quartz}). */
    public static Item infused(QuartzType t) {
        return switch (t) {
            case ROSE -> AllItems.ROSE_QUARTZ.get();
            case EMBER -> Blazesteel.EMBER_QUARTZ.get();
            case NETHER -> net.minecraft.world.item.Items.QUARTZ;
            default -> INFUSED.get(t).get();
        };
    }

    /** The polished quartz item (Create's Polished Rose Quartz for Rose; Nether: {@code minecraft:quartz}). */
    public static Item polished(QuartzType t) {
        return switch (t) {
            case ROSE -> AllItems.POLISHED_ROSE_QUARTZ.get();
            case NETHER -> net.minecraft.world.item.Items.QUARTZ;
            default -> POLISHED.get(t).get();
        };
    }

    /** The tube (Create's Electron Tube for Rose; null for Nether). */
    public static Item tube(QuartzType t) {
        return switch (t) {
            case ROSE -> AllItems.ELECTRON_TUBE.get();
            case NETHER -> null;
            default -> TUBES.get(t).get();
        };
    }

    /** Grown quartz (not Nether). */
    public static DeferredItem<Item> grown(QuartzType t) {
        return GROWN.get(t);
    }

    /** Flawless quartz (not Nether). */
    public static DeferredItem<Item> flawless(QuartzType t) {
        return FLAWLESS.get(t);
    }

    public static DeferredBlock<BuddingQuartzBlock> budding(QuartzType t) {
        return BUDDING.get(t);
    }

    public static DeferredItem<BlockItem> buddingItem(QuartzType t) {
        return BUDDING_ITEMS.get(t);
    }

    /** A bud or cluster block of a type. */
    public static DeferredBlock<AmethystClusterBlock> bud(QuartzType t, BudStage stage) {
        return BUDS.get(t).get(stage);
    }

    public static DeferredItem<BlockItem> budItem(QuartzType t, BudStage stage) {
        return BUD_ITEMS.get(t).get(stage);
    }

    /** Every budding, bud and cluster block this class registers (55). */
    public static List<DeferredBlock<? extends Block>> allBlocks() {
        List<DeferredBlock<? extends Block>> all = new ArrayList<>();
        for (QuartzType t : QuartzType.values()) {
            all.add(budding(t));
            for (BudStage stage : BudStage.values())
                all.add(bud(t, stage));
        }
        return all;
    }

    /** Creative tab contents: Cinder Quartz, then per type its ladder items, then the budding blocks and buds. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(CINDER_QUARTZ.toStack());
        for (QuartzType t : QuartzType.values()) {
            if (!t.hasLadder())
                continue;
            if (t.registersInfused())
                items.add(INFUSED.get(t).toStack());
            if (t.registersPolished())
                items.add(POLISHED.get(t).toStack());
            if (t.registersTube())
                items.add(TUBES.get(t).toStack());
            items.add(GROWN.get(t).toStack());
            items.add(FLAWLESS.get(t).toStack());
        }
        for (QuartzType t : QuartzType.values()) {
            items.add(BUDDING_ITEMS.get(t).toStack());
            for (BudStage stage : BudStage.values())
                items.add(BUD_ITEMS.get(t).get(stage).toStack());
        }
        return items;
    }
}
