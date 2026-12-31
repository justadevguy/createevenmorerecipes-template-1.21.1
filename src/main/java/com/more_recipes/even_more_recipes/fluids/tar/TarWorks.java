package com.more_recipes.even_more_recipes.fluids.tar;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.more_recipes.even_more_recipes.oilworks.units.OilUnitRows;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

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
 * Oil Expansion chat 5, tar: the Tar Still (with Parallel / Routed rows), Naphthalene and Coal Tar Pitch, Mothballs,
 * Oakum, Tar Coating, the Tar Pit and the Pressure Treating Cylinder. See {@code guide/systems/oil-expansion.md}.
 */
public final class TarWorks {

    public static final DeferredItem<Item> NAPHTHALENE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("naphthalene");
    public static final DeferredItem<Item> COAL_TAR_PITCH = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("coal_tar_pitch");
    public static final DeferredItem<MothballItem> MOTHBALLS = CreateEvenMoreRecipes.ITEMS.registerItem("mothballs", MothballItem::new);
    public static final DeferredItem<PipeCareItem> OAKUM = CreateEvenMoreRecipes.ITEMS.registerItem("oakum",
        p -> new PipeCareItem(p, false));
    public static final DeferredItem<PipeCareItem> TAR_COATING = CreateEvenMoreRecipes.ITEMS.registerItem("tar_coating",
        p -> new PipeCareItem(p, true));

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return WorkshopMachines.properties(colour).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops();
    }

    public static final Machine<ChemKineticBlock<TarStillBlockEntity>, TarStillBlockEntity> STILL = WorkshopMachines.register("tar_still",
        p -> new ChemKineticBlock<>(p, TarStillBlockEntity.class, () -> TarWorks.STILL.type().get()),
        (t, pos, s) -> new TarStillBlockEntity(t, pos, s, false), properties(MapColor.COLOR_BROWN));

    public static final Machine<ChemKineticBlock<TarStillBlockEntity>, TarStillBlockEntity> COMPRESSED_STILL = WorkshopMachines.register("compressed_tar_still",
        p -> new ChemKineticBlock<>(p, TarStillBlockEntity.class, () -> TarWorks.COMPRESSED_STILL.type().get()),
        (t, pos, s) -> new TarStillBlockEntity(t, pos, s, true), properties(MapColor.COLOR_BROWN));

    public static final Machine<TreatingCylinderBlock, TreatingCylinderBlockEntity> CYLINDER = WorkshopMachines.register("pressure_treating_cylinder",
        p -> new TreatingCylinderBlock(p, () -> TarWorks.CYLINDER.type().get(), false),
        (t, pos, s) -> new TreatingCylinderBlockEntity(t, pos, s, false), properties(MapColor.TERRACOTTA_BROWN));

    public static final Machine<TreatingCylinderBlock, TreatingCylinderBlockEntity> COMPRESSED_CYLINDER = WorkshopMachines.register("compressed_pressure_treating_cylinder",
        p -> new TreatingCylinderBlock(p, () -> TarWorks.COMPRESSED_CYLINDER.type().get(), true),
        (t, pos, s) -> new TreatingCylinderBlockEntity(t, pos, s, true), properties(MapColor.TERRACOTTA_BROWN));

    public static final DeferredBlock<TarPitBlock> TAR_PIT = CreateEvenMoreRecipes.BLOCKS.registerBlock("tar_pit",
        TarPitBlock::new, properties(MapColor.COLOR_BLACK).noOcclusion());
    public static final DeferredItem<BlockItem> TAR_PIT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TAR_PIT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TarPitBlockEntity>> TAR_PIT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("tar_pit", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TarPitBlockEntity(TarWorks.TAR_PIT_BE.get(), pos, state), TAR_PIT.get()).build(null));

    public static final OilUnitRows.Row PARALLEL = OilUnitRows.row("parallel_tar_still", ParallelTier.PARALLEL,
        MapColor.COLOR_RED, ChemRecipe.Kind.TAR_STILLING, TarStillBlockEntity.LAYOUT);
    public static final OilUnitRows.Row ROUTED = OilUnitRows.row("routed_tar_still", ParallelTier.ROUTED,
        MapColor.COLOR_MAGENTA, ChemRecipe.Kind.TAR_STILLING, TarStillBlockEntity.LAYOUT);

    private TarWorks() {}

    /** Loading the class adds everything to our registers. */
    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(STILL.block(), TarStillBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_STILL.block(), TarStillBlockEntity.STRESS, true);
        OilUnitRows.registerStress(PARALLEL, ParallelTier.PARALLEL, TarStillBlockEntity.STRESS);
        OilUnitRows.registerStress(ROUTED, ParallelTier.ROUTED, TarStillBlockEntity.STRESS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var machine : List.of(STILL, COMPRESSED_STILL)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, machine.type().get(), (be, side) -> be.core().fluidHandler);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.type().get(), (be, side) -> be.core().itemHandler);
        }
        for (var machine : List.of(CYLINDER, COMPRESSED_CYLINDER)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, machine.type().get(), (be, side) -> be.tank);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.type().get(), (be, side) -> be.automation);
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TAR_PIT_BE.get(), (be, side) -> be.tank);
        OilUnitRows.registerCapabilities(event, PARALLEL);
        OilUnitRows.registerCapabilities(event, ROUTED);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(List.of(STILL.stack(), COMPRESSED_STILL.stack()));
        items.addAll(OilUnitRows.tabItems(PARALLEL, ROUTED));
        items.addAll(List.of(CYLINDER.stack(), COMPRESSED_CYLINDER.stack(), TAR_PIT_ITEM.toStack(), NAPHTHALENE.toStack(),
            COAL_TAR_PITCH.toStack(), MOTHBALLS.toStack(), OAKUM.toStack(), TAR_COATING.toStack()));
        return items;
    }
}
