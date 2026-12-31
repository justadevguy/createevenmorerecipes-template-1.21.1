package com.more_recipes.even_more_recipes.cryosteel;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Cryosteel, the metal above Blazesteel (grade 9), the cold mirror of Blazesteel. Its part set (ingot, nugget, sheet,
 * rod, gear, ... and their {@code c:} / {@code gated/<form>/cryosteel} tags) is {@code UtilityMetal.CRYOSTEEL}; this
 * holder registers the Cryo Core line, the Blend, the Cryo Mechanism and Molten Cryosteel. Recipes, textures,
 * advancements and lang come from {@code tools/cryosteel/gen_cryosteel.py}; see {@code guide/systems/cryosteel.md}.
 * <ol>
 *   <li>Crushing Wheels: Blue Ice -> Rime Dust</li>
 *   <li>Cryo Chiller at Absolute cold (a Liquid Helium Cold Plate): Frost Quartz + Rime Dust + Liquid Nitrogen -> Supercooled Frost Quartz</li>
 *   <li>Sequenced Assembly on a Blazesteel Sheet (deploy Supercooled Frost Quartz, fill Liquid Helium, press) -> Cryo Core</li>
 *   <li>Mixer: 4 Blazesteel Ingots + Rime Dust + Frost Quartz + Cryo Core + Liquid Nitrogen -> Cryosteel Blend</li>
 *   <li>Only the Cryo Forge (a Grand Multiblock at Absolute cold) turns a Blend into 4 Cryosteel Ingots: the Blend has no
 *       smelting, blasting, melting, freezing or chilling recipe ({@code tools/check_gates.py} gate-cryosteel).</li>
 * </ol>
 */
public final class Cryosteel {
    /** Molten Cryosteel's tint (pale ice-blue). */
    public static final int MOLTEN_TINT = 0xFF9ED2EC;

    public static final DeferredItem<Item> RIME_DUST = item("rime_dust");
    public static final DeferredItem<Item> SUPERCOOLED_FROST_QUARTZ = item("supercooled_frost_quartz");
    public static final DeferredItem<Item> CRYO_CORE = item("cryo_core");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_CRYO_CORE = incomplete("incomplete_cryo_core");
    /** 4 Blazesteel Ingots' worth; only the Cryo Forge consumes it. */
    public static final DeferredItem<Item> BLEND = item("cryosteel_blend");
    /** The Cryosteel gate item: every Cryosteel-graded block's recipe holds one (or a Cryo Core / gated Cryosteel input). */
    public static final DeferredItem<Item> CRYO_MECHANISM = item("cryo_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_CRYO_MECHANISM = incomplete("incomplete_cryo_mechanism");

    /** Molten Cryosteel (90 mB = 1 ingot): remelts from ingots, casts in the Slag Molds. */
    public static final OreProcessing.Slurry MOLTEN_CRYOSTEEL = OreProcessing.molten("molten_cryosteel", MOLTEN_TINT);

    private Cryosteel() {}

    private static DeferredItem<Item> item(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id, new Item.Properties());
    }

    private static DeferredItem<SequencedAssemblyItem> incomplete(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, SequencedAssemblyItem::new, new Item.Properties().stacksTo(1));
    }

    /** Called from the mod constructor: loading the class adds the items and the fluid to our registers. */
    public static void init() {
        com.more_recipes.even_more_recipes.cryosteel.decor.CryosteelDecor.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: the encased shaft and cogwheels join Create's encasing tool. */
    public static void commonSetup() {
        com.more_recipes.even_more_recipes.cryosteel.decor.CryosteelDecor.commonSetup();
    }

    /** The line's items for the mod's creative tab (the part set is listed by the utility alloys). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new java.util.ArrayList<>(List.of(RIME_DUST.toStack(), SUPERCOOLED_FROST_QUARTZ.toStack(),
            CRYO_CORE.toStack(), BLEND.toStack(), CRYO_MECHANISM.toStack()));
        items.addAll(com.more_recipes.even_more_recipes.cryosteel.decor.CryosteelDecor.tabItems());
        return items;
    }
}
