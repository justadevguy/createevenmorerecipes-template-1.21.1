package com.more_recipes.even_more_recipes.fluids2.osmosis;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids2.agro.AgroRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Holder of the Reverse Osmosis Unit (Fluid Expansion II X4, Line 5): blocks, block entity types, the Membrane and the {@code osmosis} type. */
public final class Osmosis {

    /** 1 durability per 8 mB of input fluid: a Membrane filters 8000 mB. */
    public static final int MEMBRANE_DURABILITY = 1000;

    public static final WorkshopRecipeType OSMOSIS =
        WorkshopRecipeType.create("osmosis", params -> new AgroRecipe(Osmosis.OSMOSIS, params, false, true));

    public static final DeferredItem<Item> MEMBRANE = CreateEvenMoreRecipes.ITEMS.registerItem("membrane", Item::new,
        new Item.Properties().durability(MEMBRANE_DURABILITY));

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    public static final DeferredBlock<KettleBlock> UNIT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "reverse_osmosis_unit", props -> new KettleBlock(props, false, () -> Osmosis.UNIT_BE.get()), properties(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredItem<BlockItem> UNIT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(UNIT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OsmosisBlockEntity>> UNIT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("reverse_osmosis_unit", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OsmosisBlockEntity(Osmosis.UNIT_BE.get(), pos, state, false), UNIT.get()).build(null));

    public static final DeferredBlock<KettleBlock> COMPRESSED_UNIT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_reverse_osmosis_unit", props -> new KettleBlock(props, true, () -> Osmosis.COMPRESSED_UNIT_BE.get()),
        properties(MapColor.COLOR_CYAN));
    public static final DeferredItem<BlockItem> COMPRESSED_UNIT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_UNIT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OsmosisBlockEntity>> COMPRESSED_UNIT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_reverse_osmosis_unit", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OsmosisBlockEntity(Osmosis.COMPRESSED_UNIT_BE.get(), pos, state, true), COMPRESSED_UNIT.get()).build(null));

    private Osmosis() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    /** 16 SU per RPM (x8 compressed) and the Display Source. */
    public static void commonSetup() {
        double impact = KettleBlockEntity.STRESS_IMPACT * 2;
        BlockStressValues.IMPACTS.register(UNIT.get(), () -> impact);
        double compressed = impact * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_UNIT.get(), () -> compressed);
        DisplaySource.BY_BLOCK.add(UNIT.get(), Brewing.DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_UNIT.get(), Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<OsmosisBlockEntity> type : List.of(UNIT_BE.get(), COMPRESSED_UNIT_BE.get()))
            Brewing.registerKettle(event, type);
    }

    public static List<BlockEntityType<? extends KettleBlockEntity>> shaftTypes() {
        return List.of(UNIT_BE.get(), COMPRESSED_UNIT_BE.get(), com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.REVERSE_OSMOSIS_UNIT.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(UNIT_ITEM.toStack(), COMPRESSED_UNIT_ITEM.toStack(), MEMBRANE.toStack());
    }
}
