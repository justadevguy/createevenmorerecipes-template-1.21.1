package com.more_recipes.even_more_recipes.booster;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.more_recipes.even_more_recipes.fluids4.Fluids4;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import net.minecraft.world.level.material.Fluids;
import com.more_recipes.even_more_recipes.lubrication.can.OilCanItem;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.BuffReturns;
import com.more_recipes.even_more_recipes.maintenance.attachment.BuffAttachmentBlock;
import com.more_recipes.even_more_recipes.maintenance.attachment.BuffAttachmentBlockEntity;
import com.more_recipes.even_more_recipes.maintenance.attachment.BuffAttachments;
import com.more_recipes.even_more_recipes.maintenance.attachment.CompressedBuffAttachmentBlock;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Booster Fluids update: a late-game booster tier on top of Lubrication and Maintenance (guide
 * {@code guide/systems/booster-fluids.md}). The Hyper channel and its ceiling live in {@code maintenance/}
 * ({@code MachineBuffs.cap}); this holder adds the pipe-fed Booster Injector (any booster fluid, 2,000 mB) and its
 * Compressed twin (all six faces, 16,000 mB), both the shared {@link BuffAttachmentBlockEntity} with no fixed channel.
 * Every stage hooks into {@code Maintenance} with one line per method.
 */
public final class Boosters {

    public static final DeferredBlock<BuffAttachmentBlock> BOOSTER_INJECTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "booster_injector", props -> new BuffAttachmentBlock(props, Shapes.or(Block.box(3, 0, 3, 13, 2, 13),
            Block.box(4, 2, 4, 12, 8, 12), Block.box(6, 8, 6, 10, 10, 10), Block.box(7, 10, 7, 9, 13, 9)),
            () -> Boosters.BOOSTER_INJECTOR_BE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.METAL).strength(1.5f, 6.0f)
            .noOcclusion());
    public static final DeferredItem<BlockItem> BOOSTER_INJECTOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BOOSTER_INJECTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuffAttachmentBlockEntity>> BOOSTER_INJECTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("booster_injector", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BuffAttachmentBlockEntity(Boosters.BOOSTER_INJECTOR_BE.get(), pos, state, null, false),
            BOOSTER_INJECTOR.get()).build(null));

    public static final DeferredBlock<CompressedBuffAttachmentBlock> COMPRESSED_BOOSTER_INJECTOR =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_booster_injector",
            props -> new CompressedBuffAttachmentBlock(props, () -> Boosters.COMPRESSED_BOOSTER_INJECTOR_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.METAL).strength(3.0f, 6.0f));
    public static final DeferredItem<BlockItem> COMPRESSED_BOOSTER_INJECTOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_BOOSTER_INJECTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuffAttachmentBlockEntity>> COMPRESSED_BOOSTER_INJECTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_booster_injector", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BuffAttachmentBlockEntity(Boosters.COMPRESSED_BOOSTER_INJECTOR_BE.get(), pos, state, null, true),
            COMPRESSED_BOOSTER_INJECTOR.get()).build(null));

    // ---- Chat 3: Afterburner (fluid Overdrive) and the Booster Cell (handheld booster can) --------------------------------

    public static final DeferredBlock<AfterburnerBlock> AFTERBURNER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "afterburner", AfterburnerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.METAL).strength(3.0f, 6.0f).lightLevel(state -> state.getValue(AfterburnerBlock.POWERED) ? 8 : 0));
    public static final DeferredItem<BlockItem> AFTERBURNER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(AFTERBURNER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AfterburnerBlockEntity>> AFTERBURNER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("afterburner", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AfterburnerBlockEntity(Boosters.AFTERBURNER_BE.get(), pos, state), AFTERBURNER.get()).build(null));
    public static final DeferredHolder<DisplaySource, AfterburnerDisplaySource> AFTERBURNER_SOURCE =
        BuffAttachments.DISPLAY_SOURCES.register("afterburner", AfterburnerDisplaySource::new);

    // ---- Chat 4: Booster Bay ----------------------------------------------------------------------------------------------

    /** Stress impact (SU per RPM). */
    public static final double BOOSTER_BAY_IMPACT = 16;
    public static final DeferredBlock<BoosterBayBlock> BOOSTER_BAY = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "booster_bay", BoosterBayBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .mapColor(MapColor.COLOR_LIGHT_BLUE).noOcclusion());
    public static final DeferredItem<BlockItem> BOOSTER_BAY_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BOOSTER_BAY);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BoosterBayBlockEntity>> BOOSTER_BAY_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("booster_bay", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BoosterBayBlockEntity(Boosters.BOOSTER_BAY_BE.get(), pos, state), BOOSTER_BAY.get()).build(null));
    public static final DeferredHolder<DisplaySource, BoosterBayDisplaySource> BOOSTER_BAY_SOURCE =
        BuffAttachments.DISPLAY_SOURCES.register("booster_bay", BoosterBayDisplaySource::new);

    public static final int BOOSTER_CELL_CAPACITY = 4000;
    public static final DeferredItem<OilCanItem> BOOSTER_CELL = CreateEvenMoreRecipes.ITEMS.registerItem("booster_cell",
        props -> new OilCanItem(props.stacksTo(1), BOOSTER_CELL_CAPACITY, false, true));

    // ---- Chat 5: Injector Rack decor ------------------------------------------------------------------------------------

    /** The Injector Rack decor (name part of {@code injector_rack_<name>}). */
    public static final List<String> RACK = List.of("casing", "plating", "panel", "grate", "vent", "lamp", "pillar", "cabinet");
    public static final List<DeferredBlock<? extends Block>> RACK_BLOCKS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> RACK_ITEMS = new ArrayList<>();

    static {
        for (String name : RACK) {
            String id = "injector_rack_" + name;
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
                .strength(1.5f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops();
            if (name.equals("lamp"))
                props = props.lightLevel(state -> 15);
            DeferredBlock<? extends Block> block = name.equals("pillar")
                ? CreateEvenMoreRecipes.BLOCKS.registerBlock(id, net.minecraft.world.level.block.RotatedPillarBlock::new, props)
                : CreateEvenMoreRecipes.BLOCKS.registerBlock(id, Block::new, props);
            RACK_BLOCKS.add(block);
            RACK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        }
    }

    private Boosters() {}

    /** From {@code Maintenance.init}: loading the holders adds their fluids, blocks, items and block entities. */
    public static void init() {
        BoosterFluids.init();
    }

    public static void register(IEventBus modEventBus) {
        BoosterAdvancements.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: fluid grades, return fluids, Display Sources. */
    public static void commonSetup() {
        fluid(com.more_recipes.even_more_recipes.fluids2.Fluids2.LIQUID_HELIUM.source().get(),
            com.more_recipes.even_more_recipes.fluids2.Fluids2.LIQUID_HELIUM.flowing().get(), BuffGrades.LIQUID_HELIUM);
        fluid(BoosterFluids.SUPERFLUID_COOLANT.source().get(), BoosterFluids.SUPERFLUID_COOLANT.flowing().get(),
            BuffGrades.SUPERFLUID_COOLANT);
        // Liquid Helium boils off into Helium gas (1:4, as the Cold Plate); Superfluid Coolant leaves Spent Coolant 1:1.
        BuffReturns.register(BuffGrades.LIQUID_HELIUM,
            () -> com.more_recipes.even_more_recipes.fluids.ExpansionFluids.HELIUM.source().get(), 4);
        BuffReturns.register(BuffGrades.SUPERFLUID_COOLANT,
            () -> com.more_recipes.even_more_recipes.fluids.ExpansionFluids.SPENT_COOLANT.source().get(), 1);
        // Chat 2 signature fluids: grade per fluid, and what each gives back.
        fluid(Fluids2.HYDRAULIC_FLUID, BuffGrades.HYDRAULIC_FLUID);
        fluid(Fluids2.SYNTHETIC_HYDRAULIC_FLUID, BuffGrades.SYNTHETIC_HYDRAULIC_FLUID);
        fluid(Fluids2.SILICONE_OIL, BuffGrades.SILICONE_OIL);
        fluid(Fluids4.LIQUID_ARGON, BuffGrades.LIQUID_ARGON);
        fluid(Fluids2.HYDROGEN_PEROXIDE, BuffGrades.HYDROGEN_PEROXIDE);
        fluid(Fluids3.FLUOROSULFURIC_ACID, BuffGrades.FLUOROSULFURIC_ACID);
        // Hydraulic fluids leave half as Spent Oil (as the cutting fluids); Liquid Argon boils off 2:1 (the Chiller makes
        // 0.4 liquid from 1 gas, so the loop loses); peroxide falls apart into Water; the superacid into Spent Superacid.
        java.util.function.Supplier<Fluid> spentOil = () -> LubricationFluids.SPENT_OIL.source().get();
        BuffReturns.register(BuffGrades.HYDRAULIC_FLUID, spentOil, Lubrications.SPENT_OIL_FRACTION);
        BuffReturns.register(BuffGrades.SYNTHETIC_HYDRAULIC_FLUID, spentOil, Lubrications.SPENT_OIL_FRACTION);
        BuffReturns.register(BuffGrades.LIQUID_ARGON, () -> ExpansionFluids.ARGON.source().get(), 2);
        BuffReturns.register(BuffGrades.HYDROGEN_PEROXIDE, () -> Fluids.WATER, 1);
        BuffReturns.register(BuffGrades.FLUOROSULFURIC_ACID, () -> Fluids3.SPENT_SUPERACID.source().get(), 1);
        // Chat 3: Ozone (Oxygen Lance and Injector), Liquid Light / Experience (Injector, Cell), the Afterburner's burst fluids
        fluid(Fluids3.OZONE, BuffGrades.OZONE);
        fluid(Fluids2.LIQUID_LIGHT, BuffGrades.LIQUID_LIGHT);
        fluid(Fluids2.LIQUID_EXPERIENCE, BuffGrades.LIQUID_EXPERIENCE);
        fluid(Fluids2.ROCKET_KEROSENE, BuffGrades.ROCKET_KEROSENE);
        fluid(Fluids2.HYPERGOLIC_FUEL, BuffGrades.HYPERGOLIC_FUEL);
        DisplaySource.BY_BLOCK.add(AFTERBURNER.get(), AFTERBURNER_SOURCE.get());
        DisplaySource.BY_BLOCK.add(BOOSTER_BAY.get(), BOOSTER_BAY_SOURCE.get());
        BlockStressValues.IMPACTS.register(BOOSTER_BAY.get(), () -> BOOSTER_BAY_IMPACT);
        DisplaySource.BY_BLOCK.add(BOOSTER_INJECTOR.get(), BuffAttachments.DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_BOOSTER_INJECTOR.get(), BuffAttachments.DISPLAY_SOURCE.get());
    }

    private static void fluid(com.more_recipes.even_more_recipes.fluids.ExpansionFluid fluid,
                              com.more_recipes.even_more_recipes.maintenance.BuffGrade grade) {
        fluid(fluid.source().get(), fluid.flowing().get(), grade);
    }

    private static void fluid(Fluid source, Fluid flowing, com.more_recipes.even_more_recipes.maintenance.BuffGrade grade) {
        BuffGrades.registerFluid(source, grade);
        BuffGrades.registerFluid(flowing, grade);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Supplier<BlockEntityType<BuffAttachmentBlockEntity>> type : List.<Supplier<BlockEntityType<BuffAttachmentBlockEntity>>>of(
            BOOSTER_INJECTOR_BE, COMPRESSED_BOOSTER_INJECTOR_BE))
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type.get(), (be, side) -> be.fluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, AFTERBURNER_BE.get(), (be, side) -> be.fluidHandler());
        // Every face but the two shaft ends.
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BOOSTER_BAY_BE.get(),
            (be, side) -> side != null && side.getAxis() == be.getBlockState().getValue(BoosterBayBlock.AXIS)
                ? null : be.fluidHandler());
        event.registerItem(Capabilities.FluidHandler.ITEM,
            (stack, ctx) -> new OilCanItem.CanHandler(stack, BOOSTER_CELL_CAPACITY, true), BOOSTER_CELL);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(BOOSTER_INJECTOR_ITEM.toStack());
        items.add(COMPRESSED_BOOSTER_INJECTOR_ITEM.toStack());
        items.add(AFTERBURNER_ITEM.toStack());
        items.add(BOOSTER_CELL.toStack());
        items.add(BOOSTER_BAY_ITEM.toStack());
        for (DeferredItem<BlockItem> rack : RACK_ITEMS)
            items.add(rack.toStack());
        return items;
    }
}
