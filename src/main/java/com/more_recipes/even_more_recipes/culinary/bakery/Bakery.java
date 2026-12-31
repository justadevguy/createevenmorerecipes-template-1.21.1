package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.ArrayList;
import java.util.List;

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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Bakery chat 1, Cakes: the Decorating Station (recipe type {@code cake_decorating}: sponge layers, toppings and one frosting fluid
 * make a cake or a topping), seven frosting fluids ({@link BakeryFluids}, generated), the flavour cakes and the Cake Knife
 * ({@link BakeryCakes}), and the batters, sponge layers, toppings and slices ({@link BakeryFoods}). The machine reuses the kitchen's
 * {@link Station} table. Guide: {@code guide/systems/bakery.md}. Hooked from {@code Culinary} with one line per method.
 */
public final class Bakery {

    public static final WorkshopRecipeType CAKE_DECORATING = WorkshopRecipeType.create("cake_decorating", BakeryRecipes.CakeDecorating::new);

    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> DECORATING_STATION = decorating();

    private Bakery() {}

    @SuppressWarnings("unchecked")
    private static Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> decorating() {
        Station station = Station.DECORATING_STATION;
        Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, StationBlockEntity.class, () -> self[0].type().get()),
            (type, pos, state) -> new StationBlockEntity(type, pos, state, station),
            WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    /** Every Bakery machine's record. */
    public static List<Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> machines() {
        List<Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> all = new ArrayList<>();
        all.add(DECORATING_STATION);
        all.addAll(BakeryPastry.machines());
        all.addAll(BakeryChocolatier.machines());
        return all;
    }

    /** Called from {@code Culinary.init()}: loading the classes registers the fluids, items and blocks. */
    public static void init() {
        BakeryFluids.init();
        BakeryFoods.init();
        BakeryCakes.init();
        BakeryPastry.init();
        BakeryShowpieces.init();
        BakeryShowpieceFoods.init();
        BakeryChocolatier.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress per RPM and a Display Link source for each machine. */
    public static void commonSetup() {
        WorkshopMachines.stress(DECORATING_STATION.block(), Station.DECORATING_STATION.stress, false);
        BakeryPastry.commonSetup();
        BakeryChocolatier.commonSetup();
        for (Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> machine : machines())
            DisplaySource.BY_BLOCK.add(machine.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    /** On the mod event bus: the Sugar Rush effect. */
    public static void register(IEventBus modEventBus) {
        SugarRush.register(modEventBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BakeryShowpieces.registerCapabilities(event);
        for (Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> machine : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, machine.type().get());
    }

    /** The machines, the knife, the cakes and the foods (the frosting buckets reach the tab through the fluid expansion). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> machine : machines())
            items.add(machine.stack());
        items.addAll(BakeryCakes.tabItems());
        items.addAll(BakeryFoods.tabItems());
        items.addAll(BakeryPastryFoods.tabItems());
        items.addAll(BakeryShowpieces.tabItems());
        items.addAll(BakeryShowpieceFoods.tabItems());
        items.addAll(BakeryChocolatier.tabItems());
        items.addAll(BakeryChocolatierFoods.tabItems());
        return items;
    }
}
