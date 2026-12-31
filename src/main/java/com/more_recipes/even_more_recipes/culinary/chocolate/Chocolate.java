package com.more_recipes.even_more_recipes.culinary.chocolate;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.kitchen.HeatedStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Bean to bar (Dessert Expansion chat 1): the Cocoa Conche ({@code conching}), the heated Tempering Table ({@code chocolate_tempering}, four
 * tempered chocolate fluids) and the Chocolate Moulder ({@code chocolate_moulding}, a mould that is never used up plus 250 mB of
 * chocolate per bar). Foods in {@link ChocolateFoods}, the placeable bars in {@link GiantBars}. Mirrored by
 * {@code tools/culinary/culinary_chocolate_table.py}. Hooked from {@code Culinary}.
 */
public final class Chocolate {

    public static final WorkshopRecipeType CONCHING = WorkshopRecipeType.create("conching", ConchingRecipe::new);
    public static final WorkshopRecipeType TEMPERING = WorkshopRecipeType.create("chocolate_tempering", ChocolateTemperingRecipe::new);
    public static final WorkshopRecipeType MOULDING = WorkshopRecipeType.create("chocolate_moulding", MouldingRecipe::new);

    public static final WorkshopRecipeType ENROBING = WorkshopRecipeType.create("enrobing", EnrobingRecipe::new);

    public static final ExpansionFluid TEMPERED_DARK = ExpansionFluids.def("tempered_dark_chocolate:OILY:3D2012:V3");
    public static final ExpansionFluid TEMPERED_MILK = ExpansionFluids.def("tempered_milk_chocolate:OILY:7A4A2A:V3");
    public static final ExpansionFluid TEMPERED_WHITE = ExpansionFluids.def("tempered_white_chocolate:OILY:F0E2BC:V3");
    public static final ExpansionFluid TEMPERED_RUBY = ExpansionFluids.def("tempered_ruby_chocolate:OILY:C8617A:V3");

    /** The moulds: the Moulder uses them without using them up. */
    public static final TagKey<Item> MOULDS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "chocolate_moulds"));

    public static final DeferredItem<Item> BAR_MOULD =
        CreateEvenMoreRecipes.ITEMS.registerItem("chocolate_bar_mould", Item::new, new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> GIANT_BAR_MOULD =
        CreateEvenMoreRecipes.ITEMS.registerItem("giant_bar_mould", Item::new, new Item.Properties().stacksTo(16));

    public static final DeferredItem<Item> PRALINE_MOULD =
        CreateEvenMoreRecipes.ITEMS.registerItem("praline_mould", Item::new, new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> EGG_MOULD =
        CreateEvenMoreRecipes.ITEMS.registerItem("egg_mould", Item::new, new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> SCULPTURE_MOULD =
        CreateEvenMoreRecipes.ITEMS.registerItem("sculpture_mould", Item::new, new Item.Properties().stacksTo(16));

    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> ENROBER =
        machine(Station.ENROBER, StationBlockEntity.class, StationBlockEntity::new);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> CONCHE =
        machine(Station.COCOA_CONCHE, StationBlockEntity.class, StationBlockEntity::new);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> TEMPERING_TABLE =
        machine(Station.TEMPERING_TABLE, HeatedStationBlockEntity.class, HeatedStationBlockEntity::new);
    public static final Machine<KitchenMachineBlock<MoulderBlockEntity>, MoulderBlockEntity> MOULDER =
        machine(Station.CHOCOLATE_MOULDER, MoulderBlockEntity.class, MoulderBlockEntity::new);

    private Chocolate() {}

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
        return List.of(CONCHE, TEMPERING_TABLE, MOULDER, ENROBER);
    }

    /** Loading the classes registers everything. */
    public static void init() {
        ChocolateFoods.init();
        GiantBars.init();
        Chocolatier.init();
    }

    public static void commonSetup() {
        WorkshopMachines.stress(CONCHE.block(), Station.COCOA_CONCHE.stress, false);
        WorkshopMachines.stress(TEMPERING_TABLE.block(), Station.TEMPERING_TABLE.stress, false);
        WorkshopMachines.stress(MOULDER.block(), Station.CHOCOLATE_MOULDER.stress, false);
        WorkshopMachines.stress(ENROBER.block(), Station.ENROBER.stress, false);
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
        items.add(BAR_MOULD.toStack());
        items.add(GIANT_BAR_MOULD.toStack());
        items.add(PRALINE_MOULD.toStack());
        items.add(EGG_MOULD.toStack());
        items.add(SCULPTURE_MOULD.toStack());
        items.addAll(ChocolateFoods.tabItems());
        items.addAll(GiantBars.tabItems());
        items.addAll(Chocolatier.tabItems());
        return items;
    }
}
