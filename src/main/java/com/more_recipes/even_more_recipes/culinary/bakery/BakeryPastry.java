package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.List;

import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

/**
 * Bakery chat 2, Pastry: the Pastry Sheeter ({@code laminating}), the Glazing Rack ({@code glazing}) and the Sourdough Crock
 * ({@code sourdough}), three Frontier machines on the kitchen's {@link Station} table (no heat). The foods are generated in
 * {@link BakeryPastryFoods}. Guide: {@code guide/systems/bakery.md}. Hooked from {@link Bakery}.
 */
public final class BakeryPastry {

    public static final WorkshopRecipeType LAMINATING = WorkshopRecipeType.create("laminating", BakeryRecipes.Laminating::new);
    public static final WorkshopRecipeType GLAZING = WorkshopRecipeType.create("glazing", BakeryRecipes.Glazing::new);
    public static final WorkshopRecipeType SOURDOUGH = WorkshopRecipeType.create("sourdough", BakeryRecipes.Sourdough::new);

    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> PASTRY_SHEETER = plain(Station.PASTRY_SHEETER);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> GLAZING_RACK = plain(Station.GLAZING_RACK);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> SOURDOUGH_CROCK = plain(Station.SOURDOUGH_CROCK);

    private BakeryPastry() {}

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

    /** The three machines' records. */
    public static List<Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity>> machines() {
        return List.of(PASTRY_SHEETER, GLAZING_RACK, SOURDOUGH_CROCK);
    }

    /** Called from {@link Bakery#init()}: loading the classes registers the items and machines. */
    public static void init() {
        BakeryPastryFoods.init();
    }

    /** Stress per RPM of each machine (called from {@link Bakery#commonSetup()}). */
    public static void commonSetup() {
        WorkshopMachines.stress(PASTRY_SHEETER.block(), Station.PASTRY_SHEETER.stress, false);
        WorkshopMachines.stress(GLAZING_RACK.block(), Station.GLAZING_RACK.stress, false);
        WorkshopMachines.stress(SOURDOUGH_CROCK.block(), Station.SOURDOUGH_CROCK.stress, false);
    }
}
