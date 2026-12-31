package com.more_recipes.even_more_recipes.culinary.worldsweets;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.kitchen.HeatedStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;

/**
 * World desserts (Dessert Expansion chat 7): the heated Waffle Iron and Crepe Griddle and the Mochi Mortar. All their dishes are
 * plain foods ({@code FoodTable}). Hooked from {@code Culinary}.
 */
public final class WorldSweets {

    public static final WorkshopRecipeType WAFFLE = WorkshopRecipeType.create("waffle_ironing", WaffleIroningRecipe::new);
    public static final WorkshopRecipeType CREPE = WorkshopRecipeType.create("crepe_griddling", CrepeGriddlingRecipe::new);
    public static final WorkshopRecipeType MOCHI = WorkshopRecipeType.create("mochi_pounding", MochiPoundingRecipe::new);

    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> WAFFLE_IRON =
        heated(Station.WAFFLE_IRON);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> CREPE_GRIDDLE =
        heated(Station.CREPE_GRIDDLE);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> MOCHI_MORTAR = mortar();

    /** Mirrored by {@code tools/culinary/culinary_worldsweets_table.py} ({@code check_food.py}). */
    public static final DeferredItem<Item> KULFI = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("kulfi",
        new Item.Properties().food(dish("kulfi", 7, 0.5f).food()));

    private WorldSweets() {}

    private record Dish(String id, FoodProperties food) {}

    private static Dish dish(String id, int nutrition, float saturation) {
        return new Dish(id, new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build());
    }

    @SuppressWarnings("unchecked")
    private static Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> heated(Station station) {
        Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, HeatedStationBlockEntity.class, () -> self[0].type().get()),
            (type, pos, state) -> new HeatedStationBlockEntity(type, pos, state, station),
            WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    @SuppressWarnings("unchecked")
    private static Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> mortar() {
        Station station = Station.MOCHI_MORTAR;
        Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, StationBlockEntity.class, () -> self[0].type().get()),
            (type, pos, state) -> new StationBlockEntity(type, pos, state, station),
            WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    /** Loading the class registers everything. */
    public static void init() {}

    public static void commonSetup() {
        for (Machine<?, ?> machine : List.of(WAFFLE_IRON, CREPE_GRIDDLE, MOCHI_MORTAR))
            DisplaySource.BY_BLOCK.add(machine.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        WorkshopMachines.stress(WAFFLE_IRON.block(), Station.WAFFLE_IRON.stress, false);
        WorkshopMachines.stress(CREPE_GRIDDLE.block(), Station.CREPE_GRIDDLE.stress, false);
        WorkshopMachines.stress(MOCHI_MORTAR.block(), Station.MOCHI_MORTAR.stress, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, WAFFLE_IRON.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, CREPE_GRIDDLE.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, MOCHI_MORTAR.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(WAFFLE_IRON.stack(), CREPE_GRIDDLE.stack(), MOCHI_MORTAR.stack(), KULFI.toStack());
    }
}
