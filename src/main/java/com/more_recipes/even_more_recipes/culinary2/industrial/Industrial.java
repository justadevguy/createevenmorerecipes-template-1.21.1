package com.more_recipes.even_more_recipes.culinary2.industrial;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.pantry.Pantry;
import com.more_recipes.even_more_recipes.culinary.pantry.PantryCabinetMenu;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Culinary II chat 6, the industrial kitchen: the Dishwasher ({@code dishwashing}: Dirty Plate + Water -> Dinner Plate), the Dirty Plate
 * (a plated meal gives one back when it is eaten, so the cycle is plates only and never makes food), the Refrigerator (a 27-slot Pantry
 * variant that needs a Cold Plate) and the kitchen decor II ({@link IndustrialDecor}). The Dairy &amp; Cannery Plant is a Grand
 * Multiblock ({@code MultiblockDef.DAIRY_CANNERY_PLANT}). Guide: {@code guide/systems/culinary-2.md}.
 */
public final class Industrial {

    /** The meals made in the Plating Station (and the Feast portions): eating one hands the plate back dirty. Written by gen_culinary2_kitchen.py. */
    public static final TagKey<Item> PLATED_MEALS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "plated_meals"));

    public static final WorkshopRecipeType DISHWASHING = WorkshopRecipeType.create("dishwashing", IndustrialRecipes.Dishwashing::new);

    public static final Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> DISHWASHER = dishwasher();

    public static final DeferredItem<Item> DIRTY_PLATE = CreateEvenMoreRecipes.ITEMS.registerItem("dirty_plate", Item::new,
        new Item.Properties().stacksTo(16));

    public static final DeferredBlock<RefrigeratorBlock> REFRIGERATOR = CreateEvenMoreRecipes.BLOCKS.registerBlock("refrigerator",
        RefrigeratorBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(2.5f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> REFRIGERATOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(REFRIGERATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RefrigeratorBlockEntity>> REFRIGERATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("refrigerator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RefrigeratorBlockEntity(Industrial.REFRIGERATOR_BE.get(), pos, state), REFRIGERATOR.get()).build(null));
    /** Registered with the Pantry's menu register (already on the mod bus). */
    public static final DeferredHolder<MenuType<?>, MenuType<PantryCabinetMenu>> REFRIGERATOR_MENU = Pantry.MENUS.register("refrigerator",
        () -> new MenuType<>((id, inv) -> new PantryCabinetMenu(Industrial.REFRIGERATOR_MENU.get(), id, inv,
            new Pantry.FoodHandler(RefrigeratorBlockEntity.SLOTS, 64, () -> {}), null, RefrigeratorBlockEntity.ROWS), FeatureFlags.DEFAULT_FLAGS));

    private Industrial() {}

    @SuppressWarnings("unchecked")
    private static Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity> dishwasher() {
        Station station = Station.DISHWASHER;
        Machine<KitchenMachineBlock<StationBlockEntity>, StationBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, StationBlockEntity.class, () -> self[0].type().get()),
            (type, pos, state) -> new StationBlockEntity(type, pos, state, station),
            WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    /** Called from {@code Culinary2.init()}: loading the classes registers everything. */
    public static void init() {
        IndustrialDecor.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        WorkshopMachines.stress(DISHWASHER.block(), Station.DISHWASHER.stress, false);
        DisplaySource.BY_BLOCK.add(DISHWASHER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(REFRIGERATOR.get(), Pantry.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, DISHWASHER.type().get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, REFRIGERATOR_BE.get(), (be, side) -> be.handler());
    }

    /** A plated meal was eaten: the plate comes back, dirty (into the inventory, or on the floor). Not for creative players. */
    public static void onEaten(ServerPlayer player, ItemStack eaten) {
        if (eaten.is(PLATED_MEALS) && !player.hasInfiniteMaterials())
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(DIRTY_PLATE.get()));
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(DISHWASHER.stack());
        items.add(DIRTY_PLATE.toStack());
        items.add(REFRIGERATOR_ITEM.toStack());
        items.addAll(IndustrialDecor.tabItems());
        return items;
    }
}
