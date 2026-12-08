package com.more_recipes.even_more_recipes.millworks.mills;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Millworks stage M4 (Mills), the holder: Edge Runner Mill, Pug Mill, Tumbler (all on the Workshop machine base) and the
 * Printing Press (its own kinetic block entity), plus the {@code pug_milling} recipe type. Named {@code MillMachines}, not
 * {@code MillWorks}, because that name differs from {@code Millworks} only by case (same file on macOS).
 * See {@code guide/systems/millworks.md}.
 */
public final class MillMachines {

    public static final WorkshopRecipeType PUG_MILLING = WorkshopRecipeType.create("pug_milling", PugMillingRecipe::new);

    public static final Machine<MillBlock<EdgeRunnerMillBlockEntity>, EdgeRunnerMillBlockEntity> EDGE_RUNNER =
        WorkshopMachines.register("edge_runner_mill",
            props -> new MillBlock<>(props, EdgeRunnerMillBlockEntity.class, () -> MillMachines.EDGE_RUNNER.type().get()),
            (type, pos, state) -> new EdgeRunnerMillBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final Machine<MillBlock<PugMillBlockEntity>, PugMillBlockEntity> PUG_MILL =
        WorkshopMachines.register("pug_mill",
            props -> new MillBlock<>(props, PugMillBlockEntity.class, () -> MillMachines.PUG_MILL.type().get()),
            (type, pos, state) -> new PugMillBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final Machine<MillBlock<TumblerBlockEntity>, TumblerBlockEntity> TUMBLER =
        WorkshopMachines.register("tumbler",
            props -> new MillBlock<>(props, TumblerBlockEntity.class, () -> MillMachines.TUMBLER.type().get()),
            (type, pos, state) -> new TumblerBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final DeferredBlock<PrintingPressBlock> PRINTING_PRESS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "printing_press", PrintingPressBlock::new, WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> PRINTING_PRESS_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PRINTING_PRESS);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PrintingPressBlockEntity>> PRINTING_PRESS_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("printing_press", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PrintingPressBlockEntity(MillMachines.PRINTING_PRESS_BE.get(), pos, state),
            PRINTING_PRESS.get()).build(null));

    static {
        WorkshopMachines.armPoint("edge_runner_mill", EDGE_RUNNER.block());
        WorkshopMachines.armPoint("pug_mill", PUG_MILL.block());
        WorkshopMachines.armPoint("tumbler", TUMBLER.block());
    }

    private MillMachines() {}

    /** Called from {@code Millworks.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Inside {@code enqueueWork}: stress per RPM (12, 4, 6, 8) and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(EDGE_RUNNER.block(), EdgeRunnerMillBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(PUG_MILL.block(), PugMillBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(TUMBLER.block(), TumblerBlockEntity.STRESS_IMPACT, false);
        BlockStressValues.IMPACTS.register(PRINTING_PRESS.get(), () -> PrintingPressBlockEntity.STRESS_IMPACT);
        for (Machine<?, ?> machine : List.of(EDGE_RUNNER, PUG_MILL, TUMBLER))
            DisplaySource.BY_BLOCK.add(machine.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, EDGE_RUNNER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, PUG_MILL.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, TUMBLER.type().get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PRINTING_PRESS_BE.get(),
            (be, side) -> be.itemHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(EDGE_RUNNER.stack(), PUG_MILL.stack(), TUMBLER.stack(), PRINTING_PRESS_ITEM.toStack());
    }
}
