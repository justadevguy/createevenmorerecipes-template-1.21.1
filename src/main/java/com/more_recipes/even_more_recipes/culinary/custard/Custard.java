package com.more_recipes.even_more_recipes.culinary.custard;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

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

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Custards and meringue (Dessert Expansion chat 6): the heated Custard Pot, three placeable wobbling desserts, the Kitchen Torch and
 * the torched Creme Brulee. The other dishes are plain foods ({@code FoodTable}). Hooked from {@code Culinary}.
 */
public final class Custard {

    public static final WorkshopRecipeType COOKING = WorkshopRecipeType.create("custard_cooking", CustardCookingRecipe::new);

    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> CUSTARD_POT = pot();

    private static final List<DeferredItem<? extends Item>> ITEMS = new ArrayList<>();

    public static final DeferredItem<BlockItem> FLAN = wobbling(MapColor.COLOR_ORANGE, dish("flan", 6, 0.5f));
    public static final DeferredItem<BlockItem> CHOCOLATE_PUDDING = wobbling(MapColor.COLOR_BROWN, dish("chocolate_pudding", 6, 0.5f));
    public static final DeferredItem<BlockItem> PANNA_COTTA = wobbling(MapColor.SNOW, dish("panna_cotta", 7, 0.5f));
    public static final DeferredItem<Item> CREME_BRULEE = item("creme_brulee", () -> CreateEvenMoreRecipes.ITEMS
        .registerSimpleItem("creme_brulee", new Item.Properties().food(dish("creme_brulee", 8, 0.6f).food())));
    public static final DeferredItem<KitchenTorchItem> KITCHEN_TORCH = item("kitchen_torch", () -> CreateEvenMoreRecipes.ITEMS
        .registerItem("kitchen_torch", KitchenTorchItem::new, new Item.Properties().durability(64)));

    private Custard() {}

    private record Dish(String id, FoodProperties food) {}

    /** Mirrored by {@code tools/culinary/culinary_custard_table.py} ({@code check_food.py}). */
    private static Dish dish(String id, int nutrition, float saturation) {
        return new Dish(id, new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build());
    }

    private static <T extends Item> DeferredItem<T> item(String id, Supplier<DeferredItem<T>> register) {
        DeferredItem<T> item = register.get();
        ITEMS.add(item);
        return item;
    }

    private static DeferredItem<BlockItem> wobbling(MapColor colour, Dish dish) {
        String id = dish.id();
        DeferredBlock<WobbleDessertBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, WobbleDessertBlock::new,
            BlockBehaviour.Properties.of().mapColor(colour).forceSolidOn().instabreak().sound(SoundType.SLIME_BLOCK)
                .pushReaction(PushReaction.DESTROY));
        return item(id, () -> CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block,
            new Item.Properties().food(dish.food())));
    }

    @SuppressWarnings("unchecked")
    private static Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> pot() {
        Station station = Station.CUSTARD_POT;
        Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, HeatedStationBlockEntity.class, () -> self[0].type().get()),
            (type, pos, state) -> new HeatedStationBlockEntity(type, pos, state, station),
            WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    /** Loading the class registers everything. */
    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(CUSTARD_POT.block(), Station.CUSTARD_POT.stress, false);
        DisplaySource.BY_BLOCK.add(CUSTARD_POT.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, CUSTARD_POT.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(CUSTARD_POT.stack());
        for (DeferredItem<? extends Item> item : ITEMS)
            items.add(item.toStack());
        return items;
    }
}
