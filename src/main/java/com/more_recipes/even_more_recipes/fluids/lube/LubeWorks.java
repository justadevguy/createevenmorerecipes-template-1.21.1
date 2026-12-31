package com.more_recipes.even_more_recipes.fluids.lube;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Oil Expansion chat 6, lube, wax and road: the Dewaxing Unit, slack wax and petroleum jelly, waxed paper and crayons,
 * the Asphalt Batch Plant and its graded aggregate, and detergent. Motor Oil and Bunker Fuel are in
 * {@code ExpansionFluids}. See {@code guide/systems/oil-expansion.md}.
 */
public final class LubeWorks {

    public static final WorkshopRecipeType ASPHALT_BATCHING = WorkshopRecipeType.create("asphalt_batching", AsphaltBatching::new);

    private static DeferredItem<Item> simple(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
    }

    public static final DeferredItem<Item> SLACK_WAX = simple("slack_wax");
    public static final DeferredItem<Item> PETROLEUM_JELLY = simple("petroleum_jelly");
    public static final DeferredItem<Item> WAXED_PAPER = simple("waxed_paper");
    public static final DeferredItem<Item> GRADED_AGGREGATE = simple("graded_aggregate");
    public static final DeferredItem<Item> DETERGENT = simple("detergent");
    public static final List<DeferredItem<CrayonItem>> CRAYONS = crayons();

    private static List<DeferredItem<CrayonItem>> crayons() {
        List<DeferredItem<CrayonItem>> list = new ArrayList<>();
        for (DyeColor color : DyeColor.values())
            list.add(CreateEvenMoreRecipes.ITEMS.registerItem(color.getName() + "_crayon", p -> new CrayonItem(p, color)));
        return list;
    }

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return WorkshopMachines.properties(colour).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops();
    }

    public static final Machine<ChemKineticBlock<DewaxingBlockEntity>, DewaxingBlockEntity> DEWAXER = WorkshopMachines.register("dewaxing_unit",
        p -> new ChemKineticBlock<>(p, DewaxingBlockEntity.class, () -> LubeWorks.DEWAXER.type().get()),
        (t, pos, s) -> new DewaxingBlockEntity(t, pos, s, false), properties(MapColor.COLOR_LIGHT_BLUE));

    public static final Machine<ChemKineticBlock<DewaxingBlockEntity>, DewaxingBlockEntity> COMPRESSED_DEWAXER = WorkshopMachines.register("compressed_dewaxing_unit",
        p -> new ChemKineticBlock<>(p, DewaxingBlockEntity.class, () -> LubeWorks.COMPRESSED_DEWAXER.type().get()),
        (t, pos, s) -> new DewaxingBlockEntity(t, pos, s, true), properties(MapColor.COLOR_LIGHT_BLUE));

    public static final Machine<BatchPlantBlock, BatchPlantBlockEntity> BATCH_PLANT = WorkshopMachines.register("asphalt_batch_plant",
        p -> new BatchPlantBlock(p, false, () -> LubeWorks.BATCH_PLANT.type().get()),
        (t, pos, s) -> new BatchPlantBlockEntity(t, pos, s, false), properties(MapColor.COLOR_GRAY));

    public static final Machine<BatchPlantBlock, BatchPlantBlockEntity> COMPRESSED_BATCH_PLANT = WorkshopMachines.register("compressed_asphalt_batch_plant",
        p -> new BatchPlantBlock(p, true, () -> LubeWorks.COMPRESSED_BATCH_PLANT.type().get()),
        (t, pos, s) -> new BatchPlantBlockEntity(t, pos, s, true), properties(MapColor.COLOR_GRAY));

    static {
        WorkshopMachines.armPoint("asphalt_batch_plant", BATCH_PLANT.block());
        WorkshopMachines.armPoint("compressed_asphalt_batch_plant", COMPRESSED_BATCH_PLANT.block());
    }

    private LubeWorks() {}

    /** Loading the class adds everything to our registers. */
    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(DEWAXER.block(), DewaxingBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_DEWAXER.block(), DewaxingBlockEntity.STRESS, true);
        WorkshopMachines.stress(BATCH_PLANT.block(), BatchPlantBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_BATCH_PLANT.block(), BatchPlantBlockEntity.STRESS, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var machine : List.of(DEWAXER, COMPRESSED_DEWAXER)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, machine.type().get(), (be, side) -> be.core().fluidHandler);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.type().get(), (be, side) -> be.core().itemHandler);
        }
        for (var machine : List.of(BATCH_PLANT, COMPRESSED_BATCH_PLANT))
            WorkshopMachineBlockEntity.registerCapabilities(event, machine.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(List.of(DEWAXER.stack(), COMPRESSED_DEWAXER.stack(), BATCH_PLANT.stack(),
            COMPRESSED_BATCH_PLANT.stack(), SLACK_WAX.toStack(), PETROLEUM_JELLY.toStack(), WAXED_PAPER.toStack(),
            GRADED_AGGREGATE.toStack(), DETERGENT.toStack()));
        CRAYONS.forEach(crayon -> items.add(crayon.toStack()));
        return items;
    }
}
