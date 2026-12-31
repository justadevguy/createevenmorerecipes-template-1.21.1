package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Bakery chat 4, Chocolatier: the Cooling Rack ({@code bakery_cooling}, Frontier) and the Chocolate Fountain ({@code chocolate_dipping}, Brass), two
 * machines on the kitchen's {@link Station} table (no heat, a frosting in the tank), the Gingerbread House ({@link GingerbreadHouseBlock})
 * and the Pinata ({@link PinataBlock}). The foods are generated in {@link BakeryChocolatierFoods}; the baker decor blocks are part of the
 * dining decor ({@code culinary/decor}). Guide: {@code guide/systems/bakery.md}. Hooked from {@link Bakery}.
 */
public final class BakeryChocolatier {

    public static final WorkshopRecipeType COOLING = WorkshopRecipeType.create("bakery_cooling", BakeryRecipes.Cooling::new);
    public static final WorkshopRecipeType DIPPING = WorkshopRecipeType.create("chocolate_dipping", BakeryRecipes.Dipping::new);

    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> COOLING_RACK = plain(Station.COOLING_RACK);
    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> CHOCOLATE_FOUNTAIN = plain(Station.CHOCOLATE_FOUNTAIN);

    public static final DeferredBlock<GingerbreadHouseBlock> GINGERBREAD_HOUSE = CreateEvenMoreRecipes.BLOCKS.registerBlock("gingerbread_house",
        props -> new GingerbreadHouseBlock(props, () -> BakeryChocolatierFoods.GINGERBREAD_HOUSE_PIECE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).forceSolidOn().noOcclusion().strength(0.5f).sound(SoundType.WOOL)
            .pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<BlockItem> GINGERBREAD_HOUSE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(
        GINGERBREAD_HOUSE, new net.minecraft.world.item.Item.Properties().stacksTo(1));

    public static final DeferredBlock<PinataBlock> PINATA = CreateEvenMoreRecipes.BLOCKS.registerBlock("pinata", PinataBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).noOcclusion().strength(0.3f).sound(SoundType.WOOL)
            .pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<BlockItem> PINATA_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PINATA);

    private BakeryChocolatier() {}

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

    /** The two machines' records. */
    public static List<Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity>> machines() {
        return List.of(COOLING_RACK, CHOCOLATE_FOUNTAIN);
    }

    /** Called from {@link Bakery#init()}: loading the classes registers the items, blocks and machines. */
    public static void init() {
        BakeryChocolatierFoods.init();
    }

    /** Stress per RPM of each machine (called from {@link Bakery#commonSetup()}). */
    public static void commonSetup() {
        WorkshopMachines.stress(COOLING_RACK.block(), Station.COOLING_RACK.stress, false);
        WorkshopMachines.stress(CHOCOLATE_FOUNTAIN.block(), Station.CHOCOLATE_FOUNTAIN.stress, false);
    }

    /** The house and the pinata (the machines and foods are listed by {@link Bakery#tabItems()}). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(GINGERBREAD_HOUSE_ITEM.toStack());
        items.add(PINATA_ITEM.toStack());
        return items;
    }
}
