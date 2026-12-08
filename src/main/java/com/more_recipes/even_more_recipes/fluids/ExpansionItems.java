package com.more_recipes.even_more_recipes.fluids;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Fluid Expansion's items (F0d): the chemistry materials, fuels, catalysts and consumables. Plain items, the
 * sequenced-assembly Chemical Mechanism's incomplete stage, durability items, food and drinks, and the Salt Crust.
 * See {@code guide/systems/fluid-expansion.md}.
 */
public final class ExpansionItems {

    private ExpansionItems() {}

    // Plain materials (stack 64).
    public static final DeferredItem<Item> SALT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("salt");
    public static final DeferredItem<Item> RUBBER = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("rubber");
    public static final DeferredItem<Item> RUBBER_GASKET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("rubber_gasket");
    public static final DeferredItem<Item> SYNTHETIC_RUBBER_BLEND =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("synthetic_rubber_blend");
    public static final DeferredItem<Item> POLYETHYLENE_PELLETS =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("polyethylene_pellets");
    public static final DeferredItem<Item> PLASTIC_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("plastic_sheet");
    public static final DeferredItem<Item> PVC_RESIN = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("pvc_resin");
    public static final DeferredItem<Item> PVC_PIPE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("pvc_pipe");
    public static final DeferredItem<Item> BAKELITE_RESIN = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("bakelite_resin");
    public static final DeferredItem<Item> BAKELITE_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("bakelite_sheet");
    public static final DeferredItem<Item> SODA_ASH = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("soda_ash");
    public static final DeferredItem<Item> GYPSUM = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("gypsum");
    public static final DeferredItem<Item> CEMENT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cement");
    public static final DeferredItem<Item> SLAG_CEMENT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("slag_cement");
    public static final DeferredItem<Item> WOOD_ASH = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("wood_ash");
    public static final DeferredItem<Item> ROSIN = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("rosin");
    public static final DeferredItem<Item> OIL_SHALE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("oil_shale");
    public static final DeferredItem<Item> SHALE_ASH = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("shale_ash");
    public static final DeferredItem<Item> DRY_ICE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("dry_ice");
    public static final DeferredItem<Item> AMMONIUM_NITRATE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("ammonium_nitrate");
    public static final DeferredItem<Item> NITROCELLULOSE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("nitrocellulose");
    public static final DeferredItem<Item> SMOKELESS_POWDER = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("smokeless_powder");
    public static final DeferredItem<Item> RUBBERISED_CANVAS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("rubberised_canvas");
    public static final DeferredItem<Item> CHEMICAL_MECHANISM = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("chemical_mechanism");

    // Fuels (furnace burn time in ticks, via getBurnTime like BarkItem / SpentGrainItem).
    public static final DeferredItem<Fuel> OIL_SLUDGE = CreateEvenMoreRecipes.ITEMS.registerItem("oil_sludge",
        p -> new Fuel(p, 800), new Item.Properties());
    public static final DeferredItem<Fuel> BIOCHAR = CreateEvenMoreRecipes.ITEMS.registerItem("biochar",
        p -> new Fuel(p, 1600), new Item.Properties());

    // Sequenced assembly: the Chemical Mechanism's incomplete stage.
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_CHEMICAL_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerItem("incomplete_chemical_mechanism", SequencedAssemblyItem::new,
            new Item.Properties().stacksTo(1));

    // Durability items (not stackable).
    public static final DeferredItem<Item> ZEOLITE_CATALYST = CreateEvenMoreRecipes.ITEMS.registerItem("zeolite_catalyst",
        Item::new, new Item.Properties().stacksTo(1).durability(64));
    public static final DeferredItem<Item> COPPER_ELECTRODE = CreateEvenMoreRecipes.ITEMS.registerItem("copper_electrode",
        Item::new, new Item.Properties().stacksTo(1).durability(128));
    public static final DeferredItem<Item> CERAMIC_NOZZLE = CreateEvenMoreRecipes.ITEMS.registerItem("ceramic_nozzle",
        Item::new, new Item.Properties().stacksTo(1).durability(64));

    // Food, eaten normally.
    public static final DeferredItem<Item> BUTTER = CreateEvenMoreRecipes.ITEMS.registerItem("butter", Item::new,
        new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2f).build()));

    // Drinks: used like a potion, leave a glass bottle behind.
    public static final DeferredItem<DrinkItem> MAPLE_SYRUP_BOTTLE = CreateEvenMoreRecipes.ITEMS.registerItem(
        "maple_syrup_bottle", DrinkItem::new, drink(6, 0.6f,
            new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 10 * 20, 0)));
    public static final DeferredItem<DrinkItem> CIDER_BOTTLE = CreateEvenMoreRecipes.ITEMS.registerItem(
        "cider_bottle", DrinkItem::new, drink(2, 0.3f));
    public static final DeferredItem<DrinkItem> MEAD_BOTTLE = CreateEvenMoreRecipes.ITEMS.registerItem(
        "mead_bottle", DrinkItem::new, drink(3, 0.4f,
            new MobEffectInstance(MobEffects.REGENERATION, 5 * 20, 0)));
    public static final DeferredItem<DrinkItem> APPLE_BRANDY = CreateEvenMoreRecipes.ITEMS.registerItem(
        "apple_brandy", DrinkItem::new, drink(2, 0.2f,
            new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30 * 20, 0),
            new MobEffectInstance(MobEffects.CONFUSION, 6 * 20, 0)));

    // Salt Crust: a sand-like block that does not fall.
    public static final DeferredBlock<Block> SALT_CRUST = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock("salt_crust",
        BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.5f).sound(SoundType.SAND));
    public static final DeferredItem<BlockItem> SALT_CRUST_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SALT_CRUST);

    /** Forces class loading, so the registrations above run during the mod constructor. */
    public static void init() {}

    /** The items for the creative tab, in tab order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<?> item : List.of(SALT, RUBBER, RUBBER_GASKET, SYNTHETIC_RUBBER_BLEND, POLYETHYLENE_PELLETS,
            PLASTIC_SHEET, PVC_RESIN, PVC_PIPE, BAKELITE_RESIN, BAKELITE_SHEET, SODA_ASH, GYPSUM, CEMENT, SLAG_CEMENT,
            WOOD_ASH, ROSIN, OIL_SHALE, SHALE_ASH, DRY_ICE, AMMONIUM_NITRATE, NITROCELLULOSE, SMOKELESS_POWDER,
            RUBBERISED_CANVAS, CHEMICAL_MECHANISM, OIL_SLUDGE, BIOCHAR, INCOMPLETE_CHEMICAL_MECHANISM,
            ZEOLITE_CATALYST, COPPER_ELECTRODE, CERAMIC_NOZZLE, BUTTER, MAPLE_SYRUP_BOTTLE, CIDER_BOTTLE,
            MEAD_BOTTLE, APPLE_BRANDY)) {
            items.add(item.toStack());
        }
        items.add(SALT_CRUST_ITEM.toStack());
        return items;
    }

    /** Builds the properties of a drink: stack 16, always drinkable, with the given effects. */
    private static Item.Properties drink(int nutrition, float saturation, MobEffectInstance... effects) {
        FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation)
            .alwaysEdible();
        for (MobEffectInstance effect : effects) food.effect(effect, 1.0f);
        return new Item.Properties().stacksTo(16).food(food.build());
    }

    /** A fuel with a fixed furnace burn time, the BarkItem pattern. */
    public static final class Fuel extends Item {
        private final int burnTime;

        public Fuel(Properties properties, int burnTime) {
            super(properties);
            this.burnTime = burnTime;
        }

        @Override
        public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
            return burnTime;
        }
    }
}
