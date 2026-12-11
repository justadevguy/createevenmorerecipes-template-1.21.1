package com.more_recipes.even_more_recipes.homestead.materials;

import java.util.List;
import java.util.function.Consumer;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * H1 Materials & Core: tallow, salt, river silt, paydirt, frontier rations, dairy items,
 * herbal tonics/salves, and the HONED tool data component.
 */
public final class HomesteadMaterials {

    private HomesteadMaterials() {}

    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> HONED_USES =
        COMPONENTS.register("honed_uses", () -> DataComponentType.<Integer>builder()
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
            .build());

    // Fuels & Raw Materials
    public static final DeferredItem<Item> TALLOW = CreateEvenMoreRecipes.ITEMS.register("rendered_tallow",
        () -> new Item(new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack stack, RecipeType<?> recipeType) {
                return 600;
            }
        });

    public static final DeferredItem<Item> SALT = CreateEvenMoreRecipes.ITEMS.register("evaporated_salt",
        () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> RIVER_SILT = CreateEvenMoreRecipes.ITEMS.register("river_silt",
        () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> PAYDIRT = CreateEvenMoreRecipes.ITEMS.register("paydirt",
        () -> new Item(new Item.Properties()));

    // Frontier Rations & Dairy
    public static final DeferredItem<Item> HARDTACK = CreateEvenMoreRecipes.ITEMS.register("hardtack",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
            .nutrition(5).saturationModifier(0.8f).build())));

    public static final DeferredItem<Item> PEMMICAN = CreateEvenMoreRecipes.ITEMS.register("pemmican",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
            .nutrition(8).saturationModifier(1.2f).build())));

    public static final DeferredItem<Item> BONE_BROTH = CreateEvenMoreRecipes.ITEMS.register("bone_broth",
        () -> new HomesteadConsumableItem(new Item.Properties().stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.7f).usingConvertsTo(Items.BOWL).build()),
            UseAnim.DRINK, null));

    public static final DeferredItem<Item> SMOKED_JERKY = CreateEvenMoreRecipes.ITEMS.register("smoked_jerky",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
            .nutrition(7).saturationModifier(0.9f).build())));

    public static final DeferredItem<Item> SMOKED_FISH = CreateEvenMoreRecipes.ITEMS.register("smoked_fish",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
            .nutrition(7).saturationModifier(0.9f).build())));

    public static final DeferredItem<Item> BUTTER = CreateEvenMoreRecipes.ITEMS.register("churned_butter",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
            .nutrition(2).saturationModifier(0.4f).build())));

    public static final DeferredItem<Item> CHEESE_WEDGE = CreateEvenMoreRecipes.ITEMS.register("cheese_wedge",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
            .nutrition(5).saturationModifier(0.7f).build())));

    public static final DeferredItem<Item> WHEY_BOTTLE = CreateEvenMoreRecipes.ITEMS.register("whey_bottle",
        () -> new HomesteadConsumableItem(new Item.Properties().stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).usingConvertsTo(Items.GLASS_BOTTLE).build()),
            UseAnim.DRINK, null));

    // Herbalism & Salves
    public static final DeferredItem<Item> HERBAL_POULTICE = CreateEvenMoreRecipes.ITEMS.register("herbal_poultice",
        () -> new HomesteadConsumableItem(new Item.Properties().stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(0).saturationModifier(0.0f).alwaysEdible().build()),
            UseAnim.EAT, entity -> {
                entity.heal(4.0f);
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
            }));

    public static final DeferredItem<Item> MINERS_SALVE = CreateEvenMoreRecipes.ITEMS.register("miners_salve",
        () -> new HomesteadConsumableItem(new Item.Properties().stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(0).saturationModifier(0.0f).alwaysEdible().build()),
            UseAnim.EAT, entity -> {
                entity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));
            }));

    public static final DeferredItem<Item> ANTIDOTE_TONIC = CreateEvenMoreRecipes.ITEMS.register("antidote_tonic",
        () -> new HomesteadConsumableItem(new Item.Properties().stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(0).saturationModifier(0.0f).alwaysEdible()
                .usingConvertsTo(Items.GLASS_BOTTLE).build()),
            UseAnim.DRINK, entity -> {
                entity.removeEffect(MobEffects.POISON);
                entity.removeEffect(MobEffects.HUNGER);
                entity.removeEffect(MobEffects.WEAKNESS);
            }));

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }

    public static void commonSetup() {
        NeoForge.EVENT_BUS.register(HonedEvents.class);
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(TALLOW.toStack());
        items.add(SALT.toStack());
        items.add(RIVER_SILT.toStack());
        items.add(PAYDIRT.toStack());
        items.add(HARDTACK.toStack());
        items.add(PEMMICAN.toStack());
        items.add(BONE_BROTH.toStack());
        items.add(SMOKED_JERKY.toStack());
        items.add(SMOKED_FISH.toStack());
        items.add(BUTTER.toStack());
        items.add(CHEESE_WEDGE.toStack());
        items.add(WHEY_BOTTLE.toStack());
        items.add(HERBAL_POULTICE.toStack());
        items.add(MINERS_SALVE.toStack());
        items.add(ANTIDOTE_TONIC.toStack());
    }

    public static Consumer<LivingEntity> noop() {
        return e -> {};
    }
}
