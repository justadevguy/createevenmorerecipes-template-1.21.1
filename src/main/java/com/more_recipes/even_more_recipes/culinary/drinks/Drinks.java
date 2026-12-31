package com.more_recipes.even_more_recipes.culinary.drinks;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.kitchen.HeatedStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.larder.ChilledStationBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.drinks.Fluids2Drinks;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Culinary chat 4, Drinks: 36 new drink fluids ({@link CulinaryFluids}, generated) and their bottles and mugs
 * ({@link CulinaryDrinkTable}, generated, registered through {@code Fluids2Drinks.register} so the Beverage Tap and the
 * {@code drinks} tag treat them like the Fluid Expansion II drinks), the Tea Press, Withering Rack, Coffee Roaster, Espresso Machine,
 * Cocktail Shaker and Soda Fountain with their recipe types {@code tea_pressing}, {@code withering}, {@code roasting},
 * {@code espresso}, {@code shaking} and {@code soda_dispensing}, and seven ingredients. The machines reuse the kitchen's
 * {@link Station} table. Guide: {@code guide/systems/culinary.md}. Hooked from {@code Culinary} with one line per method.
 */
public final class Drinks {

    private static final List<DeferredItem<Item>> INGREDIENT_ITEMS = new ArrayList<>();
    private static List<Fluids2Drinks.Drink> drinks = List.of();

    public static final WorkshopRecipeType TEA_PRESSING = WorkshopRecipeType.create("tea_pressing", DrinkRecipes.TeaPressing::new);
    public static final WorkshopRecipeType WITHERING = WorkshopRecipeType.create("withering", DrinkRecipes.Withering::new);
    public static final WorkshopRecipeType ROASTING = WorkshopRecipeType.create("roasting", DrinkRecipes.Roasting::new);
    public static final WorkshopRecipeType ESPRESSO = WorkshopRecipeType.create("espresso", DrinkRecipes.Espresso::new);
    public static final WorkshopRecipeType SHAKING = WorkshopRecipeType.create("shaking", DrinkRecipes.Shaking::new);
    public static final WorkshopRecipeType SODA_DISPENSING = WorkshopRecipeType.create("soda_dispensing", DrinkRecipes.SodaDispensing::new);

    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> TEA_PRESS = heated(Station.TEA_PRESS);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> WITHERING_RACK = plain(Station.WITHERING_RACK);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> COFFEE_ROASTER = heated(Station.COFFEE_ROASTER);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> ESPRESSO_MACHINE = heated(Station.ESPRESSO_MACHINE);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> COCKTAIL_SHAKER = plain(Station.COCKTAIL_SHAKER);
    public static final Machine<KitchenMachineBlock<ChilledStationBlockEntity>, ChilledStationBlockEntity> SODA_FOUNTAIN = chilled(Station.SODA_FOUNTAIN);

    // Ingredients: tea (Withering Rack), coffee and cocoa (Coffee Roaster)
    public static final DeferredItem<Item> WITHERED_TEA_LEAVES = ingredient("withered_tea_leaves");
    public static final DeferredItem<Item> BLACK_TEA_LEAVES = ingredient("black_tea_leaves");
    public static final DeferredItem<Item> DRIED_HERBS = ingredient("dried_herbs");
    public static final DeferredItem<Item> MATCHA_POWDER = ingredient("matcha_powder");
    public static final DeferredItem<Item> LIGHT_ROAST_BEANS = ingredient("light_roast_beans");
    public static final DeferredItem<Item> DARK_ROAST_BEANS = ingredient("dark_roast_beans");
    public static final DeferredItem<Item> COCOA_NIBS = ingredient("cocoa_nibs");

    private Drinks() {}

    private static DeferredItem<Item> ingredient(String id) {
        DeferredItem<Item> item = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
        INGREDIENT_ITEMS.add(item);
        return item;
    }

    /** Builds a drink machine: a Workshop machine (shaft from below, Mechanical Arm point) around one of the kitchen's block entities. */
    @SuppressWarnings("unchecked")
    private static <T extends WorkshopMachineBlockEntity<?>> Machine<KitchenMachineBlock<T>, T> machine(Station station, Class<T> beClass,
            Factory<T> factory) {
        Machine<KitchenMachineBlock<T>, T>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, beClass, () -> self[0].type().get()),
            (type, pos, state) -> factory.create(type, pos, state, station),
            WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    private interface Factory<T> {
        T create(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station);
    }

    private static Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> plain(Station station) {
        return machine(station, StationBlockEntity.class, StationBlockEntity::new);
    }

    private static Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> heated(Station station) {
        return machine(station, HeatedStationBlockEntity.class, HeatedStationBlockEntity::new);
    }

    private static Machine<KitchenMachineBlock<ChilledStationBlockEntity>, ChilledStationBlockEntity> chilled(Station station) {
        return machine(station, ChilledStationBlockEntity.class, ChilledStationBlockEntity::new);
    }

    /** Every drink machine's record, in {@link Station} order after the larder's five. */
    public static List<Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> machines() {
        return List.of(TEA_PRESS, WITHERING_RACK, COFFEE_ROASTER, ESPRESSO_MACHINE, COCKTAIL_SHAKER, SODA_FOUNTAIN);
    }

    /** Called from {@code Culinary.init()}: loading the generated classes registers the fluids, their buckets and the drink items. */
    public static void init() {
        CulinaryFluids.init();
        int before = Fluids2Drinks.drinks().size();
        CulinaryDrinkTable.register();
        drinks = Fluids2Drinks.drinks().subList(before, Fluids2Drinks.drinks().size());
    }

    /** The drinks of this update (their items are in {@code Fluids2Drinks.ITEMS}). */
    public static List<Fluids2Drinks.Drink> drinks() {
        return drinks;
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress per RPM and a Display Link source for each machine. */
    public static void commonSetup() {
        WorkshopMachines.stress(TEA_PRESS.block(), Station.TEA_PRESS.stress, false);
        WorkshopMachines.stress(WITHERING_RACK.block(), Station.WITHERING_RACK.stress, false);
        WorkshopMachines.stress(COFFEE_ROASTER.block(), Station.COFFEE_ROASTER.stress, false);
        WorkshopMachines.stress(ESPRESSO_MACHINE.block(), Station.ESPRESSO_MACHINE.stress, false);
        WorkshopMachines.stress(COCKTAIL_SHAKER.block(), Station.COCKTAIL_SHAKER.stress, false);
        WorkshopMachines.stress(SODA_FOUNTAIN.block(), Station.SODA_FOUNTAIN.stress, false);
        for (Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> machine : machines())
            DisplaySource.BY_BLOCK.add(machine.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> machine : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, machine.type().get());
    }

    /** The machines and ingredients (the drinks and buckets reach the creative tab through the Cellar and the fluid expansion). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> machine : machines())
            items.add(machine.stack());
        for (DeferredItem<Item> item : INGREDIENT_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
