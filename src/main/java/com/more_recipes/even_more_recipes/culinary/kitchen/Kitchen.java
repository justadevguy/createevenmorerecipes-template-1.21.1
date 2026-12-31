package com.more_recipes.even_more_recipes.culinary.kitchen;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Culinary chat 2, Bakery and kitchen: the Proofing Cabinet, Brick Oven, Deep Fryer, Noodle Press and Plating Station
 * (Workshop machines with a shaft from below; the Brick Oven and Deep Fryer read heat like the Pressure Cooker), their
 * recipe types {@code proofing}, {@code baking}, {@code frying}, {@code noodle_pressing} and {@code dish_plating} (not {@code plating}: that is the Bits and Bobs type), and the foods
 * ({@link Dishes}). Guide: {@code guide/systems/culinary.md}. Hooked from {@code Culinary} with one line per method.
 */
public final class Kitchen {

    public static final WorkshopRecipeType PROOFING = WorkshopRecipeType.create("proofing", KitchenRecipes.Proofing::new);
    public static final WorkshopRecipeType BAKING = WorkshopRecipeType.create("baking", KitchenRecipes.Baking::new);
    public static final WorkshopRecipeType FRYING = WorkshopRecipeType.create("frying", KitchenRecipes.Frying::new);
    public static final WorkshopRecipeType NOODLE_PRESSING = WorkshopRecipeType.create("noodle_pressing", KitchenRecipes.NoodlePressing::new);
    public static final WorkshopRecipeType PLATING = WorkshopRecipeType.create("dish_plating", KitchenRecipes.Plating::new);

    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> PROOFING_CABINET = plain(Station.PROOFING_CABINET);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> BRICK_OVEN = heated(Station.BRICK_OVEN);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> DEEP_FRYER = heated(Station.DEEP_FRYER);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> NOODLE_PRESS = plain(Station.NOODLE_PRESS);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> PLATING_STATION = plain(Station.PLATING_STATION);

    private Kitchen() {}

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

    /** Every station's machine record in {@link Station} order. */
    public static List<Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> machines() {
        return List.of(PROOFING_CABINET, BRICK_OVEN, DEEP_FRYER, NOODLE_PRESS, PLATING_STATION);
    }

    /** Called from {@code Culinary.init()}: loading the class registers everything above and the foods. */
    public static void init() {
        Dishes.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress per RPM and a Display Link source for each machine. */
    public static void commonSetup() {
        WorkshopMachines.stress(PROOFING_CABINET.block(), Station.PROOFING_CABINET.stress, false);
        WorkshopMachines.stress(BRICK_OVEN.block(), Station.BRICK_OVEN.stress, false);
        WorkshopMachines.stress(DEEP_FRYER.block(), Station.DEEP_FRYER.stress, false);
        WorkshopMachines.stress(NOODLE_PRESS.block(), Station.NOODLE_PRESS.stress, false);
        WorkshopMachines.stress(PLATING_STATION.block(), Station.PLATING_STATION.stress, false);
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
        items.addAll(Dishes.tabItems());
        return items;
    }
}
