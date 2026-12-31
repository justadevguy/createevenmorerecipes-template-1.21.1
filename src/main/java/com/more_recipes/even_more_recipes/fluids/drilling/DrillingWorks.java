package com.more_recipes.even_more_recipes.fluids.drilling;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Oil Expansion chat 1, drilling: the Core Sampler, deep reservoirs, the Rotary Table and Derrick Mast, drill bits and
 * pipe, and the Shale Shaker. See {@code guide/systems/oil-expansion.md}.
 */
public final class DrillingWorks {

    public static final ExpansionFluid SPENT_MUD = ExpansionFluids.def("spent_mud:OILY:4A3A2C:V2");

    private static BlockBehaviour.Properties castIron() {
        return WorkshopMachines.properties(MapColor.COLOR_GRAY).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    public static final DeferredItem<CoreSamplerItem> CORE_SAMPLER =
        CreateEvenMoreRecipes.ITEMS.registerItem("core_sampler", CoreSamplerItem::new);
    public static final DeferredItem<DrillBitItem> CAST_IRON_BIT = CreateEvenMoreRecipes.ITEMS.registerItem(
        "cast_iron_drill_bit", p -> new DrillBitItem(p, 100, 128));
    public static final DeferredItem<DrillBitItem> HARDENED_BIT = CreateEvenMoreRecipes.ITEMS.registerItem(
        "hardened_steel_drill_bit", p -> new DrillBitItem(p, 160, 256));
    public static final DeferredItem<DrillBitItem> TITANIUM_BIT = CreateEvenMoreRecipes.ITEMS.registerItem(
        "titanium_drill_bit", p -> new DrillBitItem(p, DeepReservoirs.MAX_DEPTH, 512));
    public static final DeferredItem<Item> DRILL_PIPE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("drill_pipe");
    public static final DeferredItem<Item> DRILL_CUTTINGS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("drill_cuttings");

    public static final Machine<RotaryTableBlock, RotaryTableBlockEntity> ROTARY_TABLE = WorkshopMachines.register(
        "rotary_table", RotaryTableBlock::new, RotaryTableBlockEntity::new, castIron());
    public static final DeferredBlock<DerrickMastBlock> DERRICK_MAST =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("derrick_mast", DerrickMastBlock::new, castIron());
    static {
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DERRICK_MAST);
    }

    public static final Machine<ChemKineticBlock<ShaleShakerBlockEntity>, ShaleShakerBlockEntity> SHAKER = shaker("shale_shaker", false);
    public static final Machine<ChemKineticBlock<ShaleShakerBlockEntity>, ShaleShakerBlockEntity> COMPRESSED_SHAKER =
        shaker("compressed_shale_shaker", true);

    // ---- Chat 2: well control ---------------------------------------------------------------------------------------

    public static final DeferredItem<Item> WELL_CASING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("well_casing");
    public static final DeferredItem<WellToolItem> PERFORATING_GUN = CreateEvenMoreRecipes.ITEMS.registerItem(
        "perforating_gun", p -> new WellToolItem(p.stacksTo(4), WellToolItem.Tool.PERFORATING_GUN));
    public static final DeferredItem<WellToolItem> CAPPING_STACK = CreateEvenMoreRecipes.ITEMS.registerItem(
        "capping_stack", p -> new WellToolItem(p.stacksTo(1), WellToolItem.Tool.CAPPING_STACK));
    public static final DeferredBlock<BlowoutPreventerBlock> BLOWOUT_PREVENTER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("blowout_preventer", BlowoutPreventerBlock::new, castIron());
    static {
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLOWOUT_PREVENTER);
    }
    public static final Machine<ProductionChokeBlock, ProductionChokeBlockEntity> CHOKE = WorkshopMachines.register(
        "production_choke", ProductionChokeBlock::new, ProductionChokeBlockEntity::new, castIron());
    public static final Machine<WellLoggerBlock, WellLoggerBlockEntity> LOGGER = WorkshopMachines.register(
        "well_logger", WellLoggerBlock::new, WellLoggerBlockEntity::new, castIron());

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, WellLoggerDisplaySource> LOGGER_DISPLAY =
        DISPLAY_SOURCES.register("well_logger", WellLoggerDisplaySource::new);

    private static Machine<ChemKineticBlock<ShaleShakerBlockEntity>, ShaleShakerBlockEntity> shaker(String id, boolean compressed) {
        return WorkshopMachines.register(id,
            p -> new ChemKineticBlock<>(p, ShaleShakerBlockEntity.class, () -> compressed
                ? DrillingWorks.COMPRESSED_SHAKER.type().get() : DrillingWorks.SHAKER.type().get()),
            (t, pos, s) -> new ShaleShakerBlockEntity(t, pos, s, compressed), castIron());
    }

    private DrillingWorks() {}

    /** Loading the class adds the blocks, items, fluid and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DeepReservoirs.ATTACHMENTS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
    }

    public static void commonSetup() {
        WorkshopMachines.stress(ROTARY_TABLE.block(), RotaryTableBlockEntity.STRESS, false);
        WorkshopMachines.stress(SHAKER.block(), ShaleShakerBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_SHAKER.block(), ShaleShakerBlockEntity.STRESS, true);
        DisplaySource.BY_BLOCK.add(LOGGER.block().get(), LOGGER_DISPLAY.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ROTARY_TABLE.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ROTARY_TABLE.type().get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CHOKE.type().get(), (be, side) -> be.fluidHandler());
        for (var shaker : List.of(SHAKER, COMPRESSED_SHAKER)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, shaker.type().get(), (be, side) -> be.core().fluidHandler);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, shaker.type().get(), (be, side) -> be.core().itemHandler);
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(CORE_SAMPLER.get()), ROTARY_TABLE.stack(), new ItemStack(DERRICK_MAST.get()),
            new ItemStack(CAST_IRON_BIT.get()), new ItemStack(HARDENED_BIT.get()), new ItemStack(TITANIUM_BIT.get()),
            new ItemStack(DRILL_PIPE.get()), new ItemStack(WELL_CASING.get()), new ItemStack(BLOWOUT_PREVENTER.get()),
            new ItemStack(CAPPING_STACK.get()), new ItemStack(PERFORATING_GUN.get()), CHOKE.stack(), LOGGER.stack(), SHAKER.stack(), COMPRESSED_SHAKER.stack(), new ItemStack(DRILL_CUTTINGS.get()));
    }
}
