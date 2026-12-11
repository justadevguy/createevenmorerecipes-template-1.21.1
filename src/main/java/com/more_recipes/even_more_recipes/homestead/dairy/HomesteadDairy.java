package com.more_recipes.even_more_recipes.homestead.dairy;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * H6 Dairy & Solar Salt: Butter & Cheese Churn (+ Compressed), Cheese Wheel, Solar Evaporation Pan (+ Compressed).
 */
public final class HomesteadDairy {

    public static final WorkshopRecipeType CHURNING =
        WorkshopRecipeType.create("churning", ChurningRecipe::new);
    public static final WorkshopRecipeType SOLAR_EVAPORATING =
        WorkshopRecipeType.create("solar_evaporating", SolarEvaporatingRecipe::new);

    public static final Machine<DairyChurnBlock, DairyChurnBlockEntity> DAIRY_CHURN =
        WorkshopMachines.register("dairy_churn",
            props -> new DairyChurnBlock(props, false),
            (type, pos, state) -> new DairyChurnBlockEntity(type, pos, state, false),
            WorkshopMachines.properties(MapColor.WOOD));

    public static final Machine<DairyChurnBlock, DairyChurnBlockEntity> COMPRESSED_DAIRY_CHURN =
        WorkshopMachines.register("compressed_dairy_churn",
            props -> new DairyChurnBlock(props, true),
            (type, pos, state) -> new DairyChurnBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.COLOR_BROWN));

    public static final DeferredBlock<CheeseWheelBlock> CHEESE_WHEEL =
        CreateEvenMoreRecipes.BLOCKS.register("cheese_wheel",
            () -> new CheeseWheelBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_YELLOW).strength(0.5f).sound(SoundType.WOOL).noOcclusion()));
    public static final DeferredItem<BlockItem> CHEESE_WHEEL_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("cheese_wheel",
            () -> new BlockItem(CHEESE_WHEEL.get(), new Item.Properties()));

    public static final DeferredBlock<SolarPanBlock> SOLAR_PAN =
        CreateEvenMoreRecipes.BLOCKS.register("solar_pan",
            () -> new SolarPanBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_ORANGE).strength(1.5f).sound(SoundType.COPPER).noOcclusion(), false));
    public static final DeferredItem<BlockItem> SOLAR_PAN_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("solar_pan",
            () -> new BlockItem(SOLAR_PAN.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarPanBlockEntity>> SOLAR_PAN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("solar_pan",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SolarPanBlockEntity(HomesteadDairy.SOLAR_PAN_BE.get(), pos, state, false),
                SOLAR_PAN.get()).build(null));

    public static final DeferredBlock<SolarPanBlock> COMPRESSED_SOLAR_PAN =
        CreateEvenMoreRecipes.BLOCKS.register("compressed_solar_pan",
            () -> new SolarPanBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN).strength(2.5f).sound(SoundType.COPPER).noOcclusion(), true));
    public static final DeferredItem<BlockItem> COMPRESSED_SOLAR_PAN_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("compressed_solar_pan",
            () -> new BlockItem(COMPRESSED_SOLAR_PAN.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarPanBlockEntity>> COMPRESSED_SOLAR_PAN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_solar_pan",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SolarPanBlockEntity(HomesteadDairy.COMPRESSED_SOLAR_PAN_BE.get(), pos, state, true),
                COMPRESSED_SOLAR_PAN.get()).build(null));

    static {
        WorkshopMachines.armPoint("dairy_churn", DAIRY_CHURN.block());
        WorkshopMachines.armPoint("compressed_dairy_churn", COMPRESSED_DAIRY_CHURN.block());
    }

    private HomesteadDairy() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(DAIRY_CHURN.block(), DairyChurnBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_DAIRY_CHURN.block(), DairyChurnBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.register(DAIRY_CHURN.block().get(), List.of(Workshop.MACHINE_DISPLAY_SOURCE.get()));
        DisplaySource.BY_BLOCK.register(COMPRESSED_DAIRY_CHURN.block().get(), List.of(Workshop.MACHINE_DISPLAY_SOURCE.get()));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, DAIRY_CHURN.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_DAIRY_CHURN.type().get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SOLAR_PAN_BE.get(), (be, s) -> be.outputInv());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SOLAR_PAN_BE.get(), (be, s) -> be.inputTank());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_SOLAR_PAN_BE.get(), (be, s) -> be.outputInv());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_SOLAR_PAN_BE.get(), (be, s) -> be.inputTank());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(DAIRY_CHURN.stack());
        items.add(COMPRESSED_DAIRY_CHURN.stack());
        items.add(CHEESE_WHEEL_ITEM.toStack());
        items.add(SOLAR_PAN_ITEM.toStack());
        items.add(COMPRESSED_SOLAR_PAN_ITEM.toStack());
    }
}
