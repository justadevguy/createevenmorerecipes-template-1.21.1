package com.more_recipes.even_more_recipes.culinary.candy;

import java.util.ArrayList;
import java.util.List;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.neoforged.neoforge.registries.DeferredItem;
import com.more_recipes.even_more_recipes.culinary.kitchen.HeatedStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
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

/**
 * The candy works (Dessert Expansion chat 5): the heated Cotton Candy Spinner, the Taffy Puller (taffy and candy canes), the Rock
 * Candy Crystallizer (Water) and the Jawbreaker Drum, plus the gummy and jelly moulds of the Chocolate Moulder. Hooked from
 * {@code Culinary}.
 */
public final class Candy {

    public static final WorkshopRecipeType SPINNING = WorkshopRecipeType.create("cotton_spinning", CottonSpinningRecipe::new);
    public static final WorkshopRecipeType PULLING = WorkshopRecipeType.create("taffy_pulling", TaffyPullingRecipe::new);
    public static final WorkshopRecipeType CRYSTALLIZING = WorkshopRecipeType.create("sugar_crystallizing", SugarCrystallizingRecipe::new);
    public static final WorkshopRecipeType COATING = WorkshopRecipeType.create("candy_coating", CandyCoatingRecipe::new);

    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> COTTON_CANDY_SPINNER =
        machine(Station.COTTON_CANDY_SPINNER, HeatedStationBlockEntity.class, HeatedStationBlockEntity::new);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> TAFFY_PULLER =
        machine(Station.TAFFY_PULLER, StationBlockEntity.class, StationBlockEntity::new);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> ROCK_CANDY_CRYSTALLIZER =
        machine(Station.ROCK_CANDY_CRYSTALLIZER, StationBlockEntity.class, StationBlockEntity::new);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> JAWBREAKER_DRUM =
        machine(Station.JAWBREAKER_DRUM, StationBlockEntity.class, StationBlockEntity::new);
    public static final DeferredItem<Item> GUMMY_WORM_MOULD =
        CreateEvenMoreRecipes.ITEMS.registerItem("gummy_worm_mould", Item::new, new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> JELLY_MOULD =
        CreateEvenMoreRecipes.ITEMS.registerItem("jelly_mould", Item::new, new Item.Properties().stacksTo(16));

    private Candy() {}

    private interface Factory<T> {
        T create(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station);
    }

    @SuppressWarnings("unchecked")
    private static <BE extends WorkshopMachineBlockEntity<?>> Machine<KitchenMachineBlock<BE>, BE> machine(Station station,
            Class<BE> beClass, Factory<BE> factory) {
        Machine<KitchenMachineBlock<BE>, BE>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, beClass, () -> self[0].type().get()),
            (type, pos, state) -> factory.create(type, pos, state, station), WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    public static List<Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> machines() {
        return List.of(COTTON_CANDY_SPINNER, TAFFY_PULLER, ROCK_CANDY_CRYSTALLIZER, JAWBREAKER_DRUM);
    }

    /** Loading the classes registers everything. */
    public static void init() {
        CandyFoods.init();
    }

    public static void commonSetup() {
        WorkshopMachines.stress(COTTON_CANDY_SPINNER.block(), Station.COTTON_CANDY_SPINNER.stress, false);
        WorkshopMachines.stress(TAFFY_PULLER.block(), Station.TAFFY_PULLER.stress, false);
        WorkshopMachines.stress(ROCK_CANDY_CRYSTALLIZER.block(), Station.ROCK_CANDY_CRYSTALLIZER.stress, false);
        WorkshopMachines.stress(JAWBREAKER_DRUM.block(), Station.JAWBREAKER_DRUM.stress, false);
        for (var machine : machines())
            DisplaySource.BY_BLOCK.add(machine.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var machine : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, machine.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (var machine : machines())
            items.add(machine.stack());
        items.add(GUMMY_WORM_MOULD.toStack());
        items.add(JELLY_MOULD.toStack());
        items.addAll(CandyFoods.tabItems());
        return items;
    }
}
