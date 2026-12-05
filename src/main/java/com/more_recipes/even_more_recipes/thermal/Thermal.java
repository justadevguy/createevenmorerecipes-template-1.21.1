package com.more_recipes.even_more_recipes.thermal;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.thermal.controller.BurnerControllerBlock;
import com.more_recipes.even_more_recipes.thermal.controller.BurnerControllerBlockEntity;
import com.more_recipes.even_more_recipes.thermal.heater.LavaHeaterBlock;
import com.more_recipes.even_more_recipes.thermal.heater.LavaHeaterBlockEntity;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Thermal Mechanism, the heat and fluid sibling of the Logistics Mechanism, and the Forged Bronze Sheet it is
 * built from. Both are made by Create sequenced assembly (recipe/sequenced_assembly/): the Forged Bronze Sheet from a
 * Bronze Sheet (lava, press, water, three loops) and the Thermal Mechanism from a Precision Mechanism plus Forged
 * Bronze Sheets. Later stages make the Thermal Mechanism gate the Bronze and Steel tier items, the Centrifuge, the Fan
 * Extension, steam engines and so on.
 */
public final class Thermal {
    public static final DeferredItem<Item> FORGED_BRONZE_SHEET =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("forged_bronze_sheet");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_FORGED_BRONZE_SHEET =
        CreateEvenMoreRecipes.ITEMS.registerItem("incomplete_forged_bronze_sheet", SequencedAssemblyItem::new,
            new Item.Properties().stacksTo(1));
    public static final DeferredBlock<Block> FORGED_BRONZE_SHEET_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "forged_bronze_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> FORGED_BRONZE_SHEET_BLOCK_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FORGED_BRONZE_SHEET_BLOCK);

    public static final DeferredItem<Item> THERMAL_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("thermal_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_THERMAL_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerItem("incomplete_thermal_mechanism", SequencedAssemblyItem::new,
            new Item.Properties().stacksTo(1));

    // Lava Heater: a basin/boiler heater fed lava by pipe (see heater/LavaHeaterBlockEntity).
    public static final DeferredBlock<LavaHeaterBlock> LAVA_HEATER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "lava_heater", LavaHeaterBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops()
            .lightLevel(state -> LavaHeaterBlock.isLit(state) ? 10 : 0));
    public static final DeferredItem<BlockItem> LAVA_HEATER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(LAVA_HEATER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LavaHeaterBlockEntity>> LAVA_HEATER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("lava_heater",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new LavaHeaterBlockEntity(Thermal.LAVA_HEATER_BE.get(), pos, state),
                LAVA_HEATER.get()).build(null));

    // Burner Controller: feeds the Blaze Burner beside it only while the basin above needs more heat.
    public static final DeferredBlock<BurnerControllerBlock> BURNER_CONTROLLER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "burner_controller", BurnerControllerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredItem<BlockItem> BURNER_CONTROLLER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BURNER_CONTROLLER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BurnerControllerBlockEntity>> BURNER_CONTROLLER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("burner_controller",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new BurnerControllerBlockEntity(Thermal.BURNER_CONTROLLER_BE.get(), pos, state),
                BURNER_CONTROLLER.get()).build(null));

    private Thermal() {}

    /** Common setup, inside {@code enqueueWork}: a lit Lava Heater heats a boiler like a Kindled Blaze Burner. */
    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(LAVA_HEATER.get(),
            (level, pos, state) -> state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.KINDLED ? 1 : BoilerHeater.NO_HEAT);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        LavaHeaterBlockEntity.registerCapabilities(event, LAVA_HEATER_BE.get());
        BurnerControllerBlockEntity.registerCapabilities(event, BURNER_CONTROLLER_BE.get());
    }

    /** Called from the mod constructor: loading the class adds the items and block to our registers. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(FORGED_BRONZE_SHEET.toStack(), FORGED_BRONZE_SHEET_BLOCK_ITEM.toStack(),
            THERMAL_MECHANISM.toStack());
    }
}
