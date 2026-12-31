package com.more_recipes.even_more_recipes.culinary2.world;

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
 * Culinary II chat 4, world cuisines: the Tortilla Press ({@code tortilla_pressing}), the Tandoor Oven ({@code tandoor}), the Sushi Counter
 * ({@code sushi_rolling}: {@code rolling} is Ironworks'), the Sandwich Station ({@code stacking}) and the Steamer ({@code steaming}), their
 * foods ({@link WorldFoods}) and the Plating Station dishes of chats 3 and 4 (recipes only). Workshop machines with a shaft from below; the
 * Tandoor Oven and the Steamer read heat like the Brick Oven. Guide: {@code guide/systems/culinary-2.md}.
 */
public final class World {

    public static final WorkshopRecipeType TORTILLA_PRESSING = WorkshopRecipeType.create("tortilla_pressing", WorldRecipes.TortillaPressing::new);
    public static final WorkshopRecipeType TANDOOR = WorkshopRecipeType.create("tandoor", WorldRecipes.Tandoor::new);
    public static final WorkshopRecipeType SUSHI_ROLLING = WorkshopRecipeType.create("sushi_rolling", WorldRecipes.SushiRolling::new);
    public static final WorkshopRecipeType STACKING = WorkshopRecipeType.create("stacking", WorldRecipes.Stacking::new);
    public static final WorkshopRecipeType STEAMING = WorkshopRecipeType.create("steaming", WorldRecipes.Steaming::new);

    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> TORTILLA_PRESS = plain(Station.TORTILLA_PRESS);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> TANDOOR_OVEN = heated(Station.TANDOOR_OVEN);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> SUSHI_COUNTER = plain(Station.SUSHI_COUNTER);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> SANDWICH_STATION = plain(Station.SANDWICH_STATION);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> STEAMER = heated(Station.STEAMER);

    private World() {}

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
        return List.of(TORTILLA_PRESS, TANDOOR_OVEN, SUSHI_COUNTER, SANDWICH_STATION, STEAMER);
    }

    /** Called from {@code Culinary2.init()}: loading the classes registers the machines and the foods. */
    public static void init() {
        WorldFoods.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress per RPM and a Display Link source for each machine. */
    public static void commonSetup() {
        WorkshopMachines.stress(TORTILLA_PRESS.block(), Station.TORTILLA_PRESS.stress, false);
        WorkshopMachines.stress(TANDOOR_OVEN.block(), Station.TANDOOR_OVEN.stress, false);
        WorkshopMachines.stress(SUSHI_COUNTER.block(), Station.SUSHI_COUNTER.stress, false);
        WorkshopMachines.stress(SANDWICH_STATION.block(), Station.SANDWICH_STATION.stress, false);
        WorkshopMachines.stress(STEAMER.block(), Station.STEAMER.stress, false);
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
