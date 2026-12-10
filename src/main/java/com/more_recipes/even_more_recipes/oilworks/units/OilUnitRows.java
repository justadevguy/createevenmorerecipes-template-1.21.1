package com.more_recipes.even_more_recipes.oilworks.units;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registers the Parallel and Routed rows of a kinetic Oil Works machine (ids {@code parallel_<id>}, {@code routed_<id>}
 * and their {@code _lane} blocks, which have no item and no loot). No Compressed Parallel tier.
 */
public final class OilUnitRows {

    /** A tier's row: master block, its item, the master's and the lane's block entity types and the lane block. */
    public record Row(DeferredBlock<ChemRowBlock> master, DeferredItem<BlockItem> item,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<ChemRowBlockEntity>> masterType,
                      DeferredBlock<ChemRowLaneBlock> lane,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<ChemRowBlockEntity>> laneType) {

        public List<BlockEntityType<ChemRowBlockEntity>> types() {
            return List.of(masterType.get(), laneType.get());
        }
    }

    private OilUnitRows() {}

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    /** Registers one row: {@code id} is the master's registry name (e.g. {@code parallel_fluid_catalytic_cracker}). */
    @SuppressWarnings("unchecked")
    public static Row row(String id, ParallelTier tier, MapColor colour, ChemRecipe.Kind kind, ChemCore.Layout layout) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ChemRowBlockEntity>>[] masterType = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ChemRowBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<ChemRowLaneBlock>[] lane = new DeferredBlock[1];
        String laneId = id + "_lane";
        DeferredBlock<ChemRowBlock> master = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ChemRowBlock(props, tier, () -> masterType[0].get(), () -> lane[0].get()), properties(colour));
        lane[0] = CreateEvenMoreRecipes.BLOCKS.registerBlock(laneId,
            props -> new ChemRowLaneBlock(props, () -> laneType[0].get()), properties(colour).noLootTable());
        masterType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ChemRowBlockEntity(masterType[0].get(), pos, state, tier, kind, layout), master.get()).build(null));
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(laneId, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ChemRowBlockEntity(laneType[0].get(), pos, state, tier, kind, layout), lane[0].get()).build(null));
        return new Row(master, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(master), masterType[0], lane[0], laneType[0]);
    }

    /** Stress of the master: three machines' worth, Routed x1.5. */
    public static void registerStress(Row row, ParallelTier tier, double single) {
        double impact = single * 3 * tier.stressMultiplier;
        BlockStressValues.IMPACTS.register(row.master().get(), () -> impact);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, Row row) {
        for (BlockEntityType<ChemRowBlockEntity> type : row.types()) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.core().fluidHandler);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems(Row... rows) {
        return java.util.Arrays.stream(rows).map(r -> r.item().toStack()).toList();
    }
}
