package com.more_recipes.even_more_recipes.nature;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Nature update: farming, soil, timber and plant materials, animals and bees (guide: {@code guide/systems/nature.md}).
 * This holder owns the Foundation stage (fertilizers and Loam); each later sub-system gets its own sub-holder hooked in
 * with ONE line in each method below.
 */
public final class Nature {

    /** Bone Meal applications per item: Rich Compost (Workshop) is 2. */
    public static final int BASIC_STEPS = 3, NITRATE_STEPS = 4, PHOSPHATE_STEPS = 5, GUANO_STEPS = 6;

    public static final DeferredItem<FertilizerItem> BASIC_FERTILIZER = fertilizer("basic_fertilizer", BASIC_STEPS);
    public static final DeferredItem<FertilizerItem> NITRATE_FERTILIZER = fertilizer("nitrate_fertilizer", NITRATE_STEPS);
    public static final DeferredItem<FertilizerItem> PHOSPHATE_FERTILIZER = fertilizer("phosphate_fertilizer", PHOSPHATE_STEPS);
    public static final DeferredItem<FertilizerItem> GUANO = fertilizer("guano", GUANO_STEPS);

    /**
     * Composted Soil's richer cousin: a growth soil like it (tag {@code createevenmorerecipes:growth_soils}), that a hoe
     * turns into ordinary farmland.
     */
    public static final DeferredBlock<Block> LOAM = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "loam", BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.COLOR_BROWN));
    public static final DeferredItem<BlockItem> LOAM_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(LOAM);

    public static final net.neoforged.neoforge.registries.DeferredRegister<com.simibubi.create.api.behaviour.display.DisplaySource> DISPLAY_SOURCES =
        net.neoforged.neoforge.registries.DeferredRegister.create(com.simibubi.create.api.registry.CreateRegistries.DISPLAY_SOURCE,
            CreateEvenMoreRecipes.MODID);
    public static final net.neoforged.neoforge.registries.DeferredHolder<com.simibubi.create.api.behaviour.display.DisplaySource, NatureDisplaySource> NATURE_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("nature_machine", NatureDisplaySource::new);

    private Nature() {}

    private static DeferredItem<FertilizerItem> fertilizer(String id, int steps) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, props -> new FertilizerItem(props, steps), new Item.Properties());
    }

    /** Called from the mod constructor: loading the holders adds their blocks, items and block entities. */
    public static void init() {
        net.neoforged.neoforge.common.NeoForgeMod.enableMilkFluid(); // the Milker's output (Create enables it too)
        com.more_recipes.even_more_recipes.nature.farm.CropMachines.init();
        com.more_recipes.even_more_recipes.nature.bed.GrowingBeds.init();
        com.more_recipes.even_more_recipes.nature.timber.Sawmills.init();
        com.more_recipes.even_more_recipes.nature.genetics.GeneticsMachines.init();
        NatureMaterials.init();
        NatureDecor.init();
    }

    /** Called from the mod constructor: our own registers and event listeners. */
    public static void register(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.nature.genetics.Genetics.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(Nature::onToolModification);
    }

    /** Common setup, inside {@code enqueueWork}: dispenser behaviours, stress values, Display Sources, ... */
    public static void commonSetup() {
        // Liquid Fertilizer is a Fertile grade (x1.5 jobs) for Service Bays, attachments and cans
        var fertilizer = com.more_recipes.even_more_recipes.frontier.FrontierFluids.LIQUID_FERTILIZER;
        com.more_recipes.even_more_recipes.maintenance.BuffGrades.registerFluid(fertilizer.source().get(),
            com.more_recipes.even_more_recipes.maintenance.BuffGrades.LIQUID_FERTILIZER);
        com.more_recipes.even_more_recipes.maintenance.BuffGrades.registerFluid(fertilizer.flowing().get(),
            com.more_recipes.even_more_recipes.maintenance.BuffGrades.LIQUID_FERTILIZER);
        com.more_recipes.even_more_recipes.nature.farm.CropMachines.commonSetup();
        com.more_recipes.even_more_recipes.nature.bed.GrowingBeds.commonSetup();
        com.more_recipes.even_more_recipes.nature.timber.Sawmills.commonSetup();
        com.more_recipes.even_more_recipes.nature.genetics.GeneticsMachines.commonSetup();
        // Display Links: the Sawmill and the beds are Workshop machines, the rest use the Nature source
        var workshop = com.more_recipes.even_more_recipes.workshop.Workshop.MACHINE_DISPLAY_SOURCE.get();
        for (var machine : java.util.List.of(com.more_recipes.even_more_recipes.nature.timber.Sawmills.SAWMILL,
            com.more_recipes.even_more_recipes.nature.timber.Sawmills.COMPRESSED_SAWMILL))
            com.simibubi.create.api.behaviour.display.DisplaySource.BY_BLOCK.add(machine.block().get(), workshop);
        for (var machine : com.more_recipes.even_more_recipes.nature.bed.GrowingBeds.all())
            com.simibubi.create.api.behaviour.display.DisplaySource.BY_BLOCK.add(machine.block().get(), workshop);
        for (String id : com.more_recipes.even_more_recipes.nature.farm.CropMachines.ids())
            com.simibubi.create.api.behaviour.display.DisplaySource.BY_BLOCK.add(
                net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                    CreateEvenMoreRecipes.MODID, id)), NATURE_DISPLAY_SOURCE.get());
        for (var machine : com.more_recipes.even_more_recipes.nature.genetics.GeneticsMachines.all())
            com.simibubi.create.api.behaviour.display.DisplaySource.BY_BLOCK.add(machine.block().get(), NATURE_DISPLAY_SOURCE.get());
        for (DeferredItem<FertilizerItem> item : fertilizers()) {
            int steps = item.get().steps();
            DispenserBlock.registerBehavior(item.get(), new OptionalDispenseItemBehavior() {
                @Override
                protected ItemStack execute(BlockSource source, ItemStack stack) {
                    Level level = source.level();
                    BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                    setSuccess(FertilizerItem.applyAt(level, target, stack, steps, null));
                    return stack;
                }
            });
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        com.more_recipes.even_more_recipes.nature.farm.CropMachines.registerCapabilities(event);
        com.more_recipes.even_more_recipes.nature.bed.GrowingBeds.registerCapabilities(event);
        com.more_recipes.even_more_recipes.nature.timber.Sawmills.registerCapabilities(event);
        com.more_recipes.even_more_recipes.nature.genetics.GeneticsMachines.registerCapabilities(event);
    }

    public static List<DeferredItem<FertilizerItem>> fertilizers() {
        return List.of(BASIC_FERTILIZER, NITRATE_FERTILIZER, PHOSPHATE_FERTILIZER, GUANO);
    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(com.more_recipes.even_more_recipes.nature.farm.CropMachines.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.nature.bed.GrowingBeds.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.nature.timber.Sawmills.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.nature.genetics.GeneticsMachines.tabItems());
        items.addAll(NatureMaterials.tabItems());
        items.addAll(NatureDecor.tabItems());
        items.add(LOAM_ITEM.toStack());
        fertilizers().forEach(item -> items.add(item.toStack()));
        return items;
    }

    /** A hoe turns Loam into farmland. */
    private static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
        if (event.getItemAbility() == ItemAbilities.HOE_TILL && event.getState().is(LOAM.get()))
            event.setFinalState(Blocks.FARMLAND.defaultBlockState());
    }
}
