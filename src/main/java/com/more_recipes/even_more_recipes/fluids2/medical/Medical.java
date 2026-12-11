package com.more_recipes.even_more_recipes.fluids2.medical;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredItem;

/** The Pharmacy's five medical items (Fluid Expansion II X5, Line 11); all made in the Pharmacy Reactor ({@code compounding}). */
public final class Medical {

    public static final DeferredItem<MedicalItem> BANDAGE = CreateEvenMoreRecipes.ITEMS.registerItem("bandage",
        props -> new MedicalItem(props.stacksTo(16), MedicalItem.Kind.BANDAGE));
    public static final DeferredItem<MedicalItem> ANTIDOTE_VIAL = CreateEvenMoreRecipes.ITEMS.registerItem("antidote_vial",
        props -> new MedicalItem(props.stacksTo(16), MedicalItem.Kind.ANTIDOTE_VIAL));
    public static final DeferredItem<MedicalItem> STIM_SHOT = CreateEvenMoreRecipes.ITEMS.registerItem("stim_shot",
        props -> new MedicalItem(props.stacksTo(8), MedicalItem.Kind.STIM_SHOT));
    public static final DeferredItem<MedicalItem> TONIC_FLASK = CreateEvenMoreRecipes.ITEMS.registerItem("tonic_flask",
        props -> new MedicalItem(props.stacksTo(16), MedicalItem.Kind.TONIC_FLASK));
    public static final DeferredItem<MedicalItem> MEDKIT = CreateEvenMoreRecipes.ITEMS.registerItem("medkit",
        props -> new MedicalItem(props.stacksTo(1).durability(MedicalItem.MEDKIT_USES), MedicalItem.Kind.MEDKIT));

    private Medical() {}

    /** Loading the class registers the items. */
    public static void init() {}

    public static void commonSetup() {
        NeoForge.EVENT_BUS.register(new MedicalEvents());
    }

    public static List<ItemStack> tabItems() {
        return List.of(BANDAGE.toStack(), ANTIDOTE_VIAL.toStack(), STIM_SHOT.toStack(), TONIC_FLASK.toStack(), MEDKIT.toStack());
    }

    public static List<DeferredItem<? extends Item>> items() {
        return List.of(BANDAGE, ANTIDOTE_VIAL, STIM_SHOT, TONIC_FLASK, MEDKIT);
    }
}
