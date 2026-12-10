package com.more_recipes.even_more_recipes.fluids.etcher;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.tier.FluidRowBlock;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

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

/** Parallel and Routed rows of the Acid Etching Bath. */
public final class AcidEtcherTiers {

    public record Row(DeferredBlock<FluidRowBlock<AcidEtcherRowBlockEntity>> master, DeferredItem<BlockItem> item,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<AcidEtcherRowBlockEntity>> masterType,
                      DeferredBlock<FluidRowBlock.Lane<AcidEtcherRowBlockEntity>> lane,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<AcidEtcherRowBlockEntity>> laneType) {}

    public static final Row PARALLEL = row("parallel_acid_etcher", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Row ROUTED = row("routed_acid_etcher", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    static {
        WorkshopMachines.armPoint("parallel_acid_etcher", PARALLEL.master());
        WorkshopMachines.armPoint("routed_acid_etcher", ROUTED.master());
    }

    private AcidEtcherTiers() {}

    private static BlockBehaviour.Properties props(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Row row(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<AcidEtcherRowBlockEntity>>[] masterType = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<AcidEtcherRowBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<FluidRowBlock.Lane<AcidEtcherRowBlockEntity>>[] lane = new DeferredBlock[1];
        DeferredBlock<FluidRowBlock<AcidEtcherRowBlockEntity>> master = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            p -> new FluidRowBlock<>(p, tier, AcidEtcherRowBlockEntity.class, () -> masterType[0].get(),
                () -> lane[0].get(), AcidEtcherBlock.SHAPE), props(colour));
        lane[0] = CreateEvenMoreRecipes.BLOCKS.registerBlock(id + "_lane",
            p -> new FluidRowBlock.Lane<>(p, tier, AcidEtcherRowBlockEntity.class, () -> laneType[0].get(),
                AcidEtcherBlock.SHAPE), props(colour).noLootTable());
        masterType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new AcidEtcherRowBlockEntity(masterType[0].get(), pos, state, tier), master.get()).build(null));
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id + "_lane", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AcidEtcherRowBlockEntity(laneType[0].get(), pos, state, tier), lane[0].get()).build(null));
        return new Row(master, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(master), masterType[0], lane[0], laneType[0]);
    }

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<AcidEtcherRowBlockEntity> type : List.of(PARALLEL.masterType().get(),
            PARALLEL.laneType().get(), ROUTED.masterType().get(), ROUTED.laneType().get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(PARALLEL.item().toStack(), ROUTED.item().toStack());
    }
}
