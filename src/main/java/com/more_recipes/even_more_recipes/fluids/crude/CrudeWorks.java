package com.more_recipes.even_more_recipes.fluids.crude;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Fluid Expansion F2, Oil deposits: oil seeps (world gen), the Seismic Surveyor and Charge, the Wellhead, the Pumpjacks and
 * the Mud Pump. See {@code guide/systems/fluid-expansion.md}.
 */
public final class CrudeWorks {

    private static BlockBehaviour.Properties castIron() {
        return WorkshopMachines.properties(MapColor.COLOR_GRAY).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties steel() {
        return WorkshopMachines.properties(MapColor.METAL).strength(5.0f, 9.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    public static final DeferredItem<Item> SEISMIC_CHARGE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("seismic_charge");

    public static final Machine<SeismicSurveyorBlock, SeismicSurveyorBlockEntity> SURVEYOR = WorkshopMachines.register(
        "seismic_surveyor", SeismicSurveyorBlock::new, SeismicSurveyorBlockEntity::new, castIron());
    public static final Machine<WellheadBlock, WellheadBlockEntity> WELLHEAD_MACHINE = WorkshopMachines.register(
        "wellhead", WellheadBlock::new, WellheadBlockEntity::new, castIron());
    public static final Machine<PumpjackBlock, PumpjackBlockEntity> PUMPJACK_MACHINE = WorkshopMachines.register(
        "pumpjack", p -> new PumpjackBlock(p, false), (t, pos, s) -> new PumpjackBlockEntity(t, pos, s, false), castIron());
    public static final Machine<PumpjackBlock, PumpjackBlockEntity> STEEL_PUMPJACK_MACHINE = WorkshopMachines.register(
        "steel_pumpjack", p -> new PumpjackBlock(p, true), (t, pos, s) -> new PumpjackBlockEntity(t, pos, s, true), steel());
    public static final Machine<MudPumpBlock, MudPumpBlockEntity> MUD_PUMP = WorkshopMachines.register(
        "mud_pump", MudPumpBlock::new, MudPumpBlockEntity::new, castIron());

    public static final DeferredBlock<PumpjackTopBlock> PUMPJACK_TOP =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("pumpjack_top", PumpjackTopBlock::new, castIron());
    public static final DeferredBlock<PumpjackTopBlock> STEEL_PUMPJACK_TOP =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("steel_pumpjack_top", PumpjackTopBlock::new, steel());

    public static final DeferredBlock<WellheadBlock> WELLHEAD = WELLHEAD_MACHINE.block();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SeismicSurveyorBlockEntity>> SURVEYOR_BE = SURVEYOR.type();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WellheadBlockEntity>> WELLHEAD_BE = WELLHEAD_MACHINE.type();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpjackBlockEntity>> PUMPJACK_BE = PUMPJACK_MACHINE.type();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpjackBlockEntity>> STEEL_PUMPJACK_BE = STEEL_PUMPJACK_MACHINE.type();

    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<Feature<?>, OilSeepFeature> OIL_SEEP = FEATURES.register("oil_seep", OilSeepFeature::new);

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, SeismicSurveyorDisplaySource> SURVEYOR_DISPLAY =
        DISPLAY_SOURCES.register("seismic_surveyor", SeismicSurveyorDisplaySource::new);
    public static final DeferredHolder<DisplaySource, WellheadDisplaySource> WELLHEAD_DISPLAY =
        DISPLAY_SOURCES.register("wellhead", WellheadDisplaySource::new);

    private CrudeWorks() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
        OilDeposits.ATTACHMENTS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: stress values and Display Sources. */
    public static void commonSetup() {
        WorkshopMachines.stress(PUMPJACK_MACHINE.block(), PumpjackBlockEntity.CAST_IRON_STRESS, false);
        WorkshopMachines.stress(STEEL_PUMPJACK_MACHINE.block(), PumpjackBlockEntity.STEEL_STRESS, false);
        WorkshopMachines.stress(MUD_PUMP.block(), MudPumpBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(SURVEYOR.block().get(), SURVEYOR_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(WELLHEAD.get(), WELLHEAD_DISPLAY.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WELLHEAD_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, MUD_PUMP.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SURVEYOR_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(SEISMIC_CHARGE.get()), SURVEYOR.stack(), WELLHEAD_MACHINE.stack(), PUMPJACK_MACHINE.stack(),
            STEEL_PUMPJACK_MACHINE.stack(), MUD_PUMP.stack());
    }
}
