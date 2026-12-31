package com.more_recipes.even_more_recipes.culinary.larder;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.HeatedStationBlockEntity;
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
 * Culinary chat 3, Sweets, dairy and preserves: the Confectionery Kettle and Canning Line (heated like the Brick Oven), the Ice Cream
 * Churn (needs a Cold Plate, {@link ChilledStationBlockEntity}), the Cheese Cave and the Pickling Crock, their recipe types
 * {@code confectionery}, {@code ice_cream_churning}, {@code cheese_aging}, {@code pickling} and {@code canning}, and the foods
 * ({@link LarderFoods}). The machines reuse the kitchen's {@link Station} table. Guide: {@code guide/systems/culinary.md}. Hooked from
 * {@code Culinary} with one line per method.
 */
public final class Larder {

    public static final WorkshopRecipeType CONFECTIONERY = WorkshopRecipeType.create("confectionery", LarderRecipes.Confectionery::new);
    public static final WorkshopRecipeType ICE_CREAM_CHURNING = WorkshopRecipeType.create("ice_cream_churning", LarderRecipes.IceCreamChurning::new);
    public static final WorkshopRecipeType CHEESE_AGING = WorkshopRecipeType.create("cheese_aging", LarderRecipes.CheeseAging::new);
    public static final WorkshopRecipeType PICKLING = WorkshopRecipeType.create("pickling", LarderRecipes.Pickling::new);
    public static final WorkshopRecipeType CANNING = WorkshopRecipeType.create("canning", LarderRecipes.Canning::new);

    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> CONFECTIONERY_KETTLE = heated(Station.CONFECTIONERY_KETTLE);
    public static final Machine<KitchenMachineBlock<ChilledStationBlockEntity>, ChilledStationBlockEntity> ICE_CREAM_CHURN = chilled(Station.ICE_CREAM_CHURN);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> CHEESE_CAVE = plain(Station.CHEESE_CAVE);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> PICKLING_CROCK = plain(Station.PICKLING_CROCK);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> CANNING_LINE = heated(Station.CANNING_LINE);

    private Larder() {}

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

    @SuppressWarnings("unchecked")
    private static Machine<KitchenMachineBlock<ChilledStationBlockEntity>, ChilledStationBlockEntity> chilled(Station station) {
        Machine<KitchenMachineBlock<ChilledStationBlockEntity>, ChilledStationBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, ChilledStationBlockEntity.class, () -> self[0].type().get()),
            (type, pos, state) -> new ChilledStationBlockEntity(type, pos, state, station),
            WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    /** Every larder machine's record, in {@link Station} order after the kitchen's five. */
    public static List<Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> machines() {
        return List.of(CONFECTIONERY_KETTLE, ICE_CREAM_CHURN, CHEESE_CAVE, PICKLING_CROCK, CANNING_LINE);
    }

    /** Called from {@code Culinary.init()}: loading the class registers everything above and the foods. */
    public static void init() {
        LarderFoods.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress per RPM and a Display Link source for each machine. */
    public static void commonSetup() {
        WorkshopMachines.stress(CONFECTIONERY_KETTLE.block(), Station.CONFECTIONERY_KETTLE.stress, false);
        WorkshopMachines.stress(ICE_CREAM_CHURN.block(), Station.ICE_CREAM_CHURN.stress, false);
        WorkshopMachines.stress(CHEESE_CAVE.block(), Station.CHEESE_CAVE.stress, false);
        WorkshopMachines.stress(PICKLING_CROCK.block(), Station.PICKLING_CROCK.stress, false);
        WorkshopMachines.stress(CANNING_LINE.block(), Station.CANNING_LINE.stress, false);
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
        items.addAll(LarderFoods.tabItems());
        return items;
    }
}
