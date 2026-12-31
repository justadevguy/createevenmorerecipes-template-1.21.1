package com.more_recipes.even_more_recipes.culinary2.meat;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.culinary.kitchen.HeatedStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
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
 * Culinary II chat 3, meat and wok: the Butcher's Block (raw meat to cuts, ground meat and Bone Broth), the Sausage Stuffer, and the four
 * heated cooking stations BBQ Smoker, Wok Station, Soup Pot and Griddle, their recipe types {@code butchering}, {@code stuffing},
 * {@code bbq_smoking} (not {@code smoking}: that is vanilla's folder), {@code stir_frying}, {@code simmering} and {@code griddling}, and the
 * foods ({@link MeatFoods}) and the Bone Broth fluid ({@link MeatFluids}). Workshop machines with a shaft from below; the heated ones read
 * heat like the Brick Oven. Guide: {@code guide/systems/culinary-2.md}.
 */
public final class Meat {

    public static final WorkshopRecipeType BUTCHERING = WorkshopRecipeType.create("butchering", MeatRecipes.Butchering::new);
    public static final WorkshopRecipeType STUFFING = WorkshopRecipeType.create("stuffing", MeatRecipes.Stuffing::new);
    public static final WorkshopRecipeType BBQ_SMOKING = WorkshopRecipeType.create("bbq_smoking", MeatRecipes.BbqSmoking::new);
    public static final WorkshopRecipeType STIR_FRYING = WorkshopRecipeType.create("stir_frying", MeatRecipes.StirFrying::new);
    public static final WorkshopRecipeType SIMMERING = WorkshopRecipeType.create("simmering", MeatRecipes.Simmering::new);
    public static final WorkshopRecipeType GRIDDLING = WorkshopRecipeType.create("griddling", MeatRecipes.Griddling::new);

    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> BUTCHERS_BLOCK = plain(Station.BUTCHERS_BLOCK);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> SAUSAGE_STUFFER = plain(Station.SAUSAGE_STUFFER);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> BBQ_SMOKER = heated(Station.BBQ_SMOKER);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> WOK_STATION = heated(Station.WOK_STATION);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> SOUP_POT = heated(Station.SOUP_POT);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> GRIDDLE = heated(Station.GRIDDLE);

    private Meat() {}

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

    public static List<Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> machines() {
        return List.of(BUTCHERS_BLOCK, SAUSAGE_STUFFER, BBQ_SMOKER, WOK_STATION, SOUP_POT, GRIDDLE);
    }

    /** Called from {@code Culinary2.init()}: loading the classes registers the machines, the foods and the Bone Broth. */
    public static void init() {
        MeatFoods.init();
        MeatFluids.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress per RPM and a Display Link source for each machine. */
    public static void commonSetup() {
        WorkshopMachines.stress(BUTCHERS_BLOCK.block(), Station.BUTCHERS_BLOCK.stress, false);
        WorkshopMachines.stress(SAUSAGE_STUFFER.block(), Station.SAUSAGE_STUFFER.stress, false);
        WorkshopMachines.stress(BBQ_SMOKER.block(), Station.BBQ_SMOKER.stress, false);
        WorkshopMachines.stress(WOK_STATION.block(), Station.WOK_STATION.stress, false);
        WorkshopMachines.stress(SOUP_POT.block(), Station.SOUP_POT.stress, false);
        WorkshopMachines.stress(GRIDDLE.block(), Station.GRIDDLE.stress, false);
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
