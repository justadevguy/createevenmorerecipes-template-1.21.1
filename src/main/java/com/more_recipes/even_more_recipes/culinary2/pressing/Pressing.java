package com.more_recipes.even_more_recipes.culinary2.pressing;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.drinks.Fluids2Drinks;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Culinary II chat 2, pressing and culturing: the Cold Press (3 items and an optional fluid in, a fluid and one item out: olive and
 * sesame oil, citrus juice and zest, soy milk) and the Culturing Crock (3 items and an optional fluid in, 3 items out: tofu, miso, soy
 * sauce, tempeh, rice vinegar, natto), their recipe types {@code cold_pressing} and {@code culturing}, and the pressed fluids
 * ({@link PressFluids}). Both are plain Workshop machines (a shaft from below, no heat, no cold); the {@link Station} rows are shared with
 * the Culinary kitchen. Guide: {@code guide/systems/culinary-2.md}.
 */
public final class Pressing {

    public static final WorkshopRecipeType COLD_PRESSING = WorkshopRecipeType.create("cold_pressing", PressRecipes.ColdPressing::new);
    public static final WorkshopRecipeType CULTURING = WorkshopRecipeType.create("culturing", PressRecipes.Culturing::new);

    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> COLD_PRESS = plain(Station.COLD_PRESS);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> CULTURING_CROCK = plain(Station.CULTURING_CROCK);

    private static List<Fluids2Drinks.Drink> drinks = List.of();

    private Pressing() {}

    @SuppressWarnings("unchecked")
    private static Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> plain(Station station) {
        Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, StationBlockEntity.class, () -> self[0].type().get()),
            (type, pos, state) -> new StationBlockEntity(type, pos, state, station),
            WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    public static List<Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> machines() {
        return List.of(COLD_PRESS, CULTURING_CROCK);
    }

    /** Called from {@code Culinary2.init()}: loading the generated class registers the fluids and buckets, then the juice and milk bottles. */
    public static void init() {
        PressFluids.init();
        int before = Fluids2Drinks.drinks().size();
        PressFluids.registerDrinks();
        drinks = new ArrayList<>(Fluids2Drinks.drinks().subList(before, Fluids2Drinks.drinks().size()));
    }

    /** The bottled drinks of this update (their items are in {@code Fluids2Drinks.ITEMS}). */
    public static List<Fluids2Drinks.Drink> drinks() {
        return drinks;
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress per RPM and a Display Link source for each machine. */
    public static void commonSetup() {
        WorkshopMachines.stress(COLD_PRESS.block(), Station.COLD_PRESS.stress, false);
        WorkshopMachines.stress(CULTURING_CROCK.block(), Station.CULTURING_CROCK.stress, false);
        for (Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> machine : machines())
            DisplaySource.BY_BLOCK.add(machine.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> machine : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, machine.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> machine : machines())
            items.add(machine.stack());
        return items;
    }
}
