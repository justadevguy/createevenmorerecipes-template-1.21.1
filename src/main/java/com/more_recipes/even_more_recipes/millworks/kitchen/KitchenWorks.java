package com.more_recipes.even_more_recipes.millworks.kitchen;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Millworks M3 Kitchen: Tallow and Soap, the Cooking Range, the Pressure Cooker and the Rendering Vat, and the recipe
 * types {@code pressure_cooking} and {@code rendering}. Hooked into {@code Millworks} with one line per method.
 */
public final class KitchenWorks {

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CreateEvenMoreRecipes.MODID);

    public static final WorkshopRecipeType PRESSURE_COOKING = WorkshopRecipeType.create("pressure_cooking", PressureCookingRecipe::new);
    public static final WorkshopRecipeType RENDERING = WorkshopRecipeType.create("rendering", RenderingRecipe::new);

    /** Furnace fuel, 800 ticks (the data map is written by {@code tools/workshop/gen_coke_oven.py}). */
    public static final DeferredItem<Item> TALLOW = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("tallow");
    public static final DeferredItem<Item> SOAP = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("soap");

    public static final DeferredBlock<CookingRangeBlock> COOKING_RANGE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cooking_range", CookingRangeBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 6f).sound(SoundType.METAL)
            .lightLevel(state -> state.getValue(CookingRangeBlock.LIT) ? 13 : 0));
    public static final DeferredItem<BlockItem> COOKING_RANGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COOKING_RANGE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CookingRangeBlockEntity>> COOKING_RANGE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cooking_range", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CookingRangeBlockEntity(KitchenWorks.COOKING_RANGE_BE.get(), pos, state), COOKING_RANGE.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<CookingRangeMenu>> COOKING_RANGE_MENU =
        MENUS.register("cooking_range", () -> IMenuTypeExtension.create(CookingRangeMenu::fromNetwork));

    public static final Machine<KitchenMachineBlock<PressureCookerBlockEntity>, PressureCookerBlockEntity> PRESSURE_COOKER =
        WorkshopMachines.register("pressure_cooker",
            props -> new KitchenMachineBlock<>(props, PressureCookerBlockEntity.class, () -> KitchenWorks.PRESSURE_COOKER.type().get()),
            (type, pos, state) -> new PressureCookerBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final Machine<KitchenMachineBlock<RenderingVatBlockEntity>, RenderingVatBlockEntity> RENDERING_VAT =
        WorkshopMachines.register("rendering_vat",
            props -> new KitchenMachineBlock<>(props, RenderingVatBlockEntity.class, () -> KitchenWorks.RENDERING_VAT.type().get()),
            (type, pos, state) -> new RenderingVatBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    static {
        WorkshopMachines.armPoint("pressure_cooker", PRESSURE_COOKER.block());
        WorkshopMachines.armPoint("rendering_vat", RENDERING_VAT.block());
    }

    private KitchenWorks() {}

    /** Called from {@code Millworks.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Called from {@code Millworks.register}: the menu register. */
    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM for both machines, Display Links on them. */
    public static void commonSetup() {
        WorkshopMachines.stress(PRESSURE_COOKER.block(), PressureCookerBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(RENDERING_VAT.block(), RenderingVatBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(PRESSURE_COOKER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(RENDERING_VAT.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, PRESSURE_COOKER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, RENDERING_VAT.type().get());
        CookingRangeBlockEntity.registerCapabilities(event, COOKING_RANGE_BE.get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(COOKING_RANGE_ITEM.toStack(), PRESSURE_COOKER.stack(), RENDERING_VAT.stack(), TALLOW.toStack(), SOAP.toStack());
    }
}
