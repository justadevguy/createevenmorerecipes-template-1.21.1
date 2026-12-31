package com.more_recipes.even_more_recipes.fluids.heavy;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemBlock;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.more_recipes.even_more_recipes.oilworks.units.OilUnitRows;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Oil Expansion chat 4, heavy crude: the Hydrocracker (with Parallel / Routed rows), Visbreaker, Propane Deasphalter and
 * Bitumen Oxidiser (all with Compressed tiers), Deasphalted Oil, Blown Bitumen and the Asphaltene item. See
 * {@code guide/systems/oil-expansion.md}.
 */
public final class HeavyCrudeWorks {

    public static final ExpansionFluid DEASPHALTED_OIL = ExpansionFluids.def("deasphalted_oil:OILY:4A3418:F,V2");
    public static final ExpansionFluid BLOWN_BITUMEN = ExpansionFluids.def("blown_bitumen:OILY:0E0A08:V8");
    public static final DeferredItem<Item> ASPHALTENE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("asphaltene");

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return WorkshopMachines.properties(colour).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops();
    }

    public static final Machine<ChemKineticBlock<HydrocrackerBlockEntity>, HydrocrackerBlockEntity> HYDROCRACKER = WorkshopMachines.register("hydrocracker",
        p -> new ChemKineticBlock<>(p, HydrocrackerBlockEntity.class, () -> HeavyCrudeWorks.HYDROCRACKER.type().get()),
        (t, pos, s) -> new HydrocrackerBlockEntity(t, pos, s, false), properties(MapColor.COLOR_ORANGE));

    public static final Machine<ChemKineticBlock<HydrocrackerBlockEntity>, HydrocrackerBlockEntity> COMPRESSED_HYDROCRACKER = WorkshopMachines.register("compressed_hydrocracker",
        p -> new ChemKineticBlock<>(p, HydrocrackerBlockEntity.class, () -> HeavyCrudeWorks.COMPRESSED_HYDROCRACKER.type().get()),
        (t, pos, s) -> new HydrocrackerBlockEntity(t, pos, s, true), properties(MapColor.COLOR_ORANGE));

    public static final Machine<ChemBlock<VisbreakerBlockEntity>, VisbreakerBlockEntity> VISBREAKER = WorkshopMachines.register("visbreaker",
        p -> new ChemBlock<>(p, VisbreakerBlockEntity.class, () -> HeavyCrudeWorks.VISBREAKER.type().get()),
        (t, pos, s) -> new VisbreakerBlockEntity(t, pos, s, false), properties(MapColor.COLOR_BLACK));

    public static final Machine<ChemBlock<VisbreakerBlockEntity>, VisbreakerBlockEntity> COMPRESSED_VISBREAKER = WorkshopMachines.register("compressed_visbreaker",
        p -> new ChemBlock<>(p, VisbreakerBlockEntity.class, () -> HeavyCrudeWorks.COMPRESSED_VISBREAKER.type().get()),
        (t, pos, s) -> new VisbreakerBlockEntity(t, pos, s, true), properties(MapColor.COLOR_BLACK));

    public static final Machine<ChemKineticBlock<PropaneDeasphalterBlockEntity>, PropaneDeasphalterBlockEntity> DEASPHALTER = WorkshopMachines.register("propane_deasphalter",
        p -> new ChemKineticBlock<>(p, PropaneDeasphalterBlockEntity.class, () -> HeavyCrudeWorks.DEASPHALTER.type().get()),
        (t, pos, s) -> new PropaneDeasphalterBlockEntity(t, pos, s, false), properties(MapColor.COLOR_LIGHT_BLUE));

    public static final Machine<ChemKineticBlock<PropaneDeasphalterBlockEntity>, PropaneDeasphalterBlockEntity> COMPRESSED_DEASPHALTER = WorkshopMachines.register("compressed_propane_deasphalter",
        p -> new ChemKineticBlock<>(p, PropaneDeasphalterBlockEntity.class, () -> HeavyCrudeWorks.COMPRESSED_DEASPHALTER.type().get()),
        (t, pos, s) -> new PropaneDeasphalterBlockEntity(t, pos, s, true), properties(MapColor.COLOR_LIGHT_BLUE));

    public static final Machine<ChemKineticBlock<BitumenOxidiserBlockEntity>, BitumenOxidiserBlockEntity> OXIDISER = WorkshopMachines.register("bitumen_oxidiser",
        p -> new ChemKineticBlock<>(p, BitumenOxidiserBlockEntity.class, () -> HeavyCrudeWorks.OXIDISER.type().get()),
        (t, pos, s) -> new BitumenOxidiserBlockEntity(t, pos, s, false), properties(MapColor.COLOR_GRAY));

    public static final Machine<ChemKineticBlock<BitumenOxidiserBlockEntity>, BitumenOxidiserBlockEntity> COMPRESSED_OXIDISER = WorkshopMachines.register("compressed_bitumen_oxidiser",
        p -> new ChemKineticBlock<>(p, BitumenOxidiserBlockEntity.class, () -> HeavyCrudeWorks.COMPRESSED_OXIDISER.type().get()),
        (t, pos, s) -> new BitumenOxidiserBlockEntity(t, pos, s, true), properties(MapColor.COLOR_GRAY));

    /** Parallel and Routed rows of three Hydrocrackers (lanes have no item and no loot). */
    public static final OilUnitRows.Row PARALLEL = OilUnitRows.row("parallel_hydrocracker", ParallelTier.PARALLEL,
        MapColor.COLOR_RED, ChemRecipe.Kind.HYDROCRACKING, HydrocrackerBlockEntity.LAYOUT);
    public static final OilUnitRows.Row ROUTED = OilUnitRows.row("routed_hydrocracker", ParallelTier.ROUTED,
        MapColor.COLOR_MAGENTA, ChemRecipe.Kind.HYDROCRACKING, HydrocrackerBlockEntity.LAYOUT);

    private HeavyCrudeWorks() {}

    /** Loading the class adds the blocks, items, fluids and block entity types to our registers. */
    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(HYDROCRACKER.block(), HydrocrackerBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_HYDROCRACKER.block(), HydrocrackerBlockEntity.STRESS, true);
        WorkshopMachines.stress(DEASPHALTER.block(), PropaneDeasphalterBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_DEASPHALTER.block(), PropaneDeasphalterBlockEntity.STRESS, true);
        WorkshopMachines.stress(OXIDISER.block(), BitumenOxidiserBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_OXIDISER.block(), BitumenOxidiserBlockEntity.STRESS, true);
        OilUnitRows.registerStress(PARALLEL, ParallelTier.PARALLEL, HydrocrackerBlockEntity.STRESS);
        OilUnitRows.registerStress(ROUTED, ParallelTier.ROUTED, HydrocrackerBlockEntity.STRESS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var machine : List.of(HYDROCRACKER, COMPRESSED_HYDROCRACKER)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, machine.type().get(), (be, side) -> be.core().fluidHandler);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.type().get(), (be, side) -> be.core().itemHandler);
        }
        for (var machine : List.of(VISBREAKER, COMPRESSED_VISBREAKER)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, machine.type().get(), (be, side) -> be.core().fluidHandler);
        }
        for (var machine : List.of(DEASPHALTER, COMPRESSED_DEASPHALTER)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, machine.type().get(), (be, side) -> be.core().fluidHandler);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.type().get(), (be, side) -> be.core().itemHandler);
        }
        for (var machine : List.of(OXIDISER, COMPRESSED_OXIDISER)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, machine.type().get(), (be, side) -> be.core().fluidHandler);
        }
        OilUnitRows.registerCapabilities(event, PARALLEL);
        OilUnitRows.registerCapabilities(event, ROUTED);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(HYDROCRACKER.stack());
        items.add(COMPRESSED_HYDROCRACKER.stack());
        items.add(VISBREAKER.stack());
        items.add(COMPRESSED_VISBREAKER.stack());
        items.add(DEASPHALTER.stack());
        items.add(COMPRESSED_DEASPHALTER.stack());
        items.add(OXIDISER.stack());
        items.add(COMPRESSED_OXIDISER.stack());
        items.addAll(OilUnitRows.tabItems(PARALLEL, ROUTED));
        items.add(ASPHALTENE.toStack());
        return items;
    }
}
