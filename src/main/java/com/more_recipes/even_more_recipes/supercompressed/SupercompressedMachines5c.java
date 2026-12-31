package com.more_recipes.even_more_recipes.supercompressed;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteMixerBlock;
import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteMixerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.pyrolysis.Pyrolysis;
import com.more_recipes.even_more_recipes.fluids.pyrolysis.PyrolysisRetortBlock;
import com.more_recipes.even_more_recipes.fluids.pyrolysis.PyrolysisRetortBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemBlock;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.digester.Digesting;
import com.more_recipes.even_more_recipes.fluids2.digester.DigesterBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.soulstill.SoulStillBlock;
import com.more_recipes.even_more_recipes.fluids2.soulstill.SoulStillBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.soulstill.SoulStilling;
import com.more_recipes.even_more_recipes.industry4.Industry4;
import com.more_recipes.even_more_recipes.industry4.Industry4Kind;
import com.more_recipes.even_more_recipes.industry4.Industry4MachineBlock;
import com.more_recipes.even_more_recipes.industry4.Industry4MachineBlockEntity;
import com.more_recipes.even_more_recipes.ironworks.tiers.IronWorksTiers;
import com.more_recipes.even_more_recipes.oilworks.coker.CokerBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.coker.Cokers;
import com.more_recipes.even_more_recipes.oilworks.desalter.DesalterBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.desalter.Desalters;
import com.more_recipes.even_more_recipes.redstone.still.MercuryStillBlock;
import com.more_recipes.even_more_recipes.redstone.still.MercuryStillBlockEntity;
import com.more_recipes.even_more_recipes.redstone.still.StillTiers;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Chat 5c of the Supercompressed plan: the Cast Iron-graded Compressed machines, upgraded with Fortified Steel Sheet Blocks (the 8
 * original ones and Industry IV chat 3's six foundry-line twins; guide/systems/compressed.md, "Chat 5c"). Same hooks as
 * {@link SupercompressedMachines3b}: stress and Display Sources are mirrored from the Compressed twin by
 * {@link SupercompressedMachines#commonSetup()}, capabilities by {@link SupercompressedMachines#registerCapabilities}.
 * The block entity classes read their tier from the block ({@code WorkshopMachines.tierOf}): 4x the Compressed tanks, 2x the
 * output slots and runs, 1.5x the Compressed speed. The Glass Tank Furnace has a class pair of its own.
 */
public final class SupercompressedMachines5c {

    private SupercompressedMachines5c() {}

    // ---- Oil Works (Chem machines) -------------------------------------------------------------------------------------

    public static final Machine<ChemBlock<CokerBlockEntity>, CokerBlockEntity> DELAYED_COKER =
        SupercompressedMachines.addNoArm(Cokers.COMPRESSED_BLOCK, "supercompressed_delayed_coker",
            props -> new ChemBlock<>(props, CokerBlockEntity.class, () -> SupercompressedMachines5c.DELAYED_COKER.type().get()),
            (type, pos, state) -> new CokerBlockEntity(type, pos, state, true),
            SupercompressedMachines3.chemProps(MapColor.COLOR_BLACK, 5f, 10f), SupercompressedMachines3::chemCaps);

    public static final Machine<ChemKineticBlock<DesalterBlockEntity>, DesalterBlockEntity> DESALTER =
        SupercompressedMachines.addNoArm(Desalters.COMPRESSED_BLOCK, "supercompressed_desalter",
            props -> new ChemKineticBlock<>(props, DesalterBlockEntity.class, () -> SupercompressedMachines5c.DESALTER.type().get()),
            (type, pos, state) -> new DesalterBlockEntity(type, pos, state, true),
            SupercompressedMachines3.chemProps(MapColor.COLOR_LIGHT_BLUE, 5f, 10f), SupercompressedMachines3::chemCaps);

    // ---- Fluid Expansion I / II: Pyrolysis Retort, Soul Still, Sewage Digester ----------------------------------------

    public static final Machine<PyrolysisRetortBlock, PyrolysisRetortBlockEntity> PYROLYSIS_RETORT =
        SupercompressedMachines.add(Pyrolysis.COMPRESSED_RETORT, "supercompressed_pyrolysis_retort",
            props -> new PyrolysisRetortBlock(props, true),
            (type, pos, state) -> new PyrolysisRetortBlockEntity(type, pos, state, true),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
                .requiresCorrectToolForDrops().noOcclusion(),
            SupercompressedMachines5c::retortCaps);

    public static final Machine<SoulStillBlock, SoulStillBlockEntity> SOUL_STILL =
        SupercompressedMachines.addNoArm(SoulStilling.COMPRESSED_SOUL_STILL, "supercompressed_soul_still",
            props -> new SoulStillBlock(props, true, () -> SupercompressedMachines5c.SOUL_STILL.type().get()),
            (type, pos, state) -> new SoulStillBlockEntity(type, pos, state, true),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(4f, 8f).sound(SoundType.METAL).noOcclusion(),
            SupercompressedMachines3::kettleCaps);

    public static final Machine<KettleBlock, DigesterBlockEntity> SEWAGE_DIGESTER =
        SupercompressedMachines.addNoArm(Digesting.COMPRESSED_DIGESTER, "supercompressed_sewage_digester",
            props -> new KettleBlock(props, true, () -> SupercompressedMachines5c.SEWAGE_DIGESTER.type().get()),
            (type, pos, state) -> new DigesterBlockEntity(type, pos, state, true),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion(),
            SupercompressedMachines3::kettleCaps);

    // ---- Redstone: the Mercury Still ----------------------------------------------------------------------------------

    /** Speed 3x Create's (1.5x the Compressed 2x), 32,000 mB tanks (4x the Compressed 8,000), 8 runs per cycle (2x the Compressed 4). */
    public static final Machine<MercuryStillBlock, MercuryStillBlockEntity> MERCURY_STILL =
        SupercompressedMachines.addNoArm(StillTiers.COMPRESSED.block(), "supercompressed_mercury_still",
            props -> new MercuryStillBlock(props, () -> SupercompressedMachines5c.MERCURY_STILL.type().get()),
            (type, pos, state) -> new MercuryStillBlockEntity(type, pos, state,
                CompressionTier.SUPER.speedFactor(), CompressionTier.SUPER.tanks(StillTiers.COMPRESSED_TANK),
                CompressionTier.SUPER.batch(StillTiers.COMPRESSED_BATCH)),
            WorkshopMachines.properties(MapColor.COLOR_BLACK)
                .lightLevel(state -> state.getValue(MercuryStillBlock.DISTILLING) ? 7 : 0),
            SupercompressedMachines5c::stillCaps);

    // ---- Iron Works: Concrete Mixer and Glass Tank Furnace --------------------------------------------------------------

    public static final Machine<ConcreteMixerBlock, ConcreteMixerBlockEntity> CONCRETE_MIXER =
        SupercompressedMachines.addNoArm(IronWorksTiers.COMPRESSED_CONCRETE_MIXER, "supercompressed_concrete_mixer",
            props -> new ConcreteMixerBlock(props, true),
            (type, pos, state) -> new ConcreteMixerBlockEntity(type, pos, state, true),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0f, 12.0f).sound(SoundType.METAL)
                .requiresCorrectToolForDrops().noOcclusion(),
            SupercompressedMachines5c::mixerCaps);

    public static final Machine<SupercompressedGlassTankFurnaceBlock, SupercompressedGlassTankFurnaceBlockEntity> GLASS_TANK_FURNACE =
        SupercompressedMachines.addNoArm(IronWorksTiers.COMPRESSED_GLASS_TANK_FURNACE, "supercompressed_glass_tank_furnace",
            props -> new SupercompressedGlassTankFurnaceBlock(props, () -> SupercompressedMachines5c.GLASS_TANK_FURNACE.type().get()),
            SupercompressedGlassTankFurnaceBlockEntity::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0f, 12.0f).sound(SoundType.METAL)
                .requiresCorrectToolForDrops().noOcclusion(),
            SupercompressedMachines5c::furnaceCaps);

    // ---- Industry IV chat 3: the foundry line (Workshop-base machines) ----------------------------------------------------

    /** The six Cast Iron foundry-line kinds that have a Compressed twin and so a Supercompressed one. */
    public static final List<Industry4Kind> FOUNDRY_KINDS = List.of(Industry4Kind.CORE_OVEN, Industry4Kind.SAND_RECLAIMER,
        Industry4Kind.PATTERN_SHOP_BENCH, Industry4Kind.CASTING_CONVEYOR, Industry4Kind.BELT_GRINDER, Industry4Kind.DRILL_PRESS);

    private static final Map<Industry4Kind, Machine<Industry4MachineBlock, Industry4MachineBlockEntity>> FOUNDRY =
        new EnumMap<>(Industry4Kind.class);

    static {
        for (Industry4Kind kind : FOUNDRY_KINDS)
            FOUNDRY.put(kind, SupercompressedMachines.add(Industry4.compressedMachine(kind).block(), "supercompressed_" + kind.id,
                props -> new Industry4MachineBlock(props, kind, true),
                (type, pos, state) -> new Industry4MachineBlockEntity(type, pos, state, true),
                WorkshopMachines.properties(kind.colour), SupercompressedMachines5c::workshopCaps));
    }

    /** The Supercompressed machine of a foundry-line kind. */
    public static Machine<Industry4MachineBlock, Industry4MachineBlockEntity> foundry(Industry4Kind kind) {
        return FOUNDRY.get(kind);
    }

    // ---- Capabilities ------------------------------------------------------------------------------------------------------

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <BE extends BlockEntity> void workshopCaps(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
        WorkshopMachineBlockEntity.registerCapabilities(event, (BlockEntityType) type);
    }

    private static void retortCaps(RegisterCapabilitiesEvent event, BlockEntityType<PyrolysisRetortBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    private static void stillCaps(RegisterCapabilitiesEvent event, BlockEntityType<MercuryStillBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void mixerCaps(RegisterCapabilitiesEvent event, BlockEntityType<ConcreteMixerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler(side));
    }

    private static void furnaceCaps(RegisterCapabilitiesEvent event, BlockEntityType<SupercompressedGlassTankFurnaceBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inputInv);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.tank);
    }

    /** Loads this class so its entries register (called by {@link SupercompressedMachines#init()}). */
    public static void init() {}
}
