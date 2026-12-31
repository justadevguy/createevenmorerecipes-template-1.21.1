package com.more_recipes.even_more_recipes.frontier.kettle;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** FR6: registration of the Copper Kettle, a one-block steam generator. */
public final class CopperKettles {

    public static final DeferredBlock<CopperKettleBlock> COPPER_KETTLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "copper_kettle", props -> new CopperKettleBlock(props, FrontierTier.BASE),
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE).noOcclusion()
            .lightLevel(state -> state.getValue(CopperKettleBlock.LIT) ? 10 : 0));
    public static final DeferredItem<BlockItem> COPPER_KETTLE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COPPER_KETTLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopperKettleBlockEntity>> COPPER_KETTLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("copper_kettle",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CopperKettleBlockEntity(CopperKettles.COPPER_KETTLE_BE.get(), pos, state, FrontierTier.BASE),
                COPPER_KETTLE.get()).build(null));

    public static final DeferredBlock<CopperKettleBlock> CALLOY_COPPER_KETTLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_copper_kettle", props -> new CopperKettleBlock(props, FrontierTier.CALLOY),
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion()
            .lightLevel(state -> state.getValue(CopperKettleBlock.LIT) ? 10 : 0));
    public static final DeferredItem<BlockItem> CALLOY_COPPER_KETTLE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALLOY_COPPER_KETTLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopperKettleBlockEntity>> CALLOY_COPPER_KETTLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("calloy_copper_kettle",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CopperKettleBlockEntity(CopperKettles.CALLOY_COPPER_KETTLE_BE.get(), pos, state, FrontierTier.CALLOY),
                CALLOY_COPPER_KETTLE.get()).build(null));

    public static final DeferredBlock<CopperKettleBlock> COMPRESSED_COPPER_KETTLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_copper_kettle", props -> new CopperKettleBlock(props, FrontierTier.COMPRESSED),
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_BROWN).noOcclusion()
            .lightLevel(state -> state.getValue(CopperKettleBlock.LIT) ? 10 : 0));
    public static final DeferredItem<BlockItem> COMPRESSED_COPPER_KETTLE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_COPPER_KETTLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopperKettleBlockEntity>> COMPRESSED_COPPER_KETTLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_copper_kettle",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CopperKettleBlockEntity(CopperKettles.COMPRESSED_COPPER_KETTLE_BE.get(), pos, state, FrontierTier.COMPRESSED),
                COMPRESSED_COPPER_KETTLE.get()).build(null));

    private CopperKettles() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 256 SU per RPM at 16 RPM (the tooltip's numbers; the real value is dynamic). */
    public static void commonSetup() {
        BlockStressValues.CAPACITIES.register(COPPER_KETTLE.get(), () -> CopperKettleBlockEntity.CAPACITY);
        BlockStressValues.RPM.register(COPPER_KETTLE.get(), new BlockStressValues.GeneratedRpm(CopperKettleBlockEntity.RPM, false));
        BlockStressValues.CAPACITIES.register(CALLOY_COPPER_KETTLE.get(), () -> CopperKettleBlockEntity.CAPACITY * 1.5);
        BlockStressValues.RPM.register(CALLOY_COPPER_KETTLE.get(), new BlockStressValues.GeneratedRpm(24, false));
        BlockStressValues.CAPACITIES.register(COMPRESSED_COPPER_KETTLE.get(), () -> CopperKettleBlockEntity.CAPACITY * 2.0);
        BlockStressValues.RPM.register(COMPRESSED_COPPER_KETTLE.get(), new BlockStressValues.GeneratedRpm(32, false));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<CopperKettleBlockEntity> type : List.of(COPPER_KETTLE_BE.get(), CALLOY_COPPER_KETTLE_BE.get(), COMPRESSED_COPPER_KETTLE_BE.get())) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(COPPER_KETTLE_ITEM.toStack(), CALLOY_COPPER_KETTLE_ITEM.toStack(), COMPRESSED_COPPER_KETTLE_ITEM.toStack());
    }
}
