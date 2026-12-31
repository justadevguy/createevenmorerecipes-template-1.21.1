package com.more_recipes.even_more_recipes.kinetic.movers;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Kinetic tier, steel movers: the Steel Mechanical Piston (and its sticky version), the Steel Rope Pulley and the Steel
 * Gantry Carriage. Each is Create's block under our own block entity type that moves its contraption
 * {@value #SPEED_MULTIPLIER}x as fast; the piston and pulley also reach {@value #REACH_MULTIPLIER}x as far. They reuse
 * Create's piston poles and head, rope and magnet, and gantry shafts. Loading this class adds them to our registers.
 *
 * <p>The helpers at the bottom are what the mixins ask (Create tests its own blocks by identity, or reads the config
 * limit directly); they live here because Mixin refuses helper classes in the mixin package.
 */
public final class SteelMovers {

    /** How much faster than Create's each steel mover runs. */
    public static final int SPEED_MULTIPLIER = 2;
    /** How many more piston poles and how much more rope than Create's config allows. */
    public static final int REACH_MULTIPLIER = 2;

    private static BlockBehaviour.Properties steel() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion();
    }

    // ---- Steel Mechanical Piston -----------------------------------------------------------------------------------

    public static final DeferredBlock<SteelMechanicalPistonBlock> STEEL_MECHANICAL_PISTON = BLOCKS.registerBlock(
        "steel_mechanical_piston", p -> new SteelMechanicalPistonBlock(p, false), steel());
    public static final DeferredBlock<SteelMechanicalPistonBlock> STICKY_STEEL_MECHANICAL_PISTON = BLOCKS.registerBlock(
        "sticky_steel_mechanical_piston", p -> new SteelMechanicalPistonBlock(p, true), steel());
    public static final DeferredItem<BlockItem> STEEL_MECHANICAL_PISTON_ITEM = ITEMS.registerSimpleBlockItem(STEEL_MECHANICAL_PISTON);
    public static final DeferredItem<BlockItem> STICKY_STEEL_MECHANICAL_PISTON_ITEM =
        ITEMS.registerSimpleBlockItem(STICKY_STEEL_MECHANICAL_PISTON);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelMechanicalPistonBlockEntity>> STEEL_MECHANICAL_PISTON_BE =
        BLOCK_ENTITY_TYPES.register("steel_mechanical_piston",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SteelMechanicalPistonBlockEntity(SteelMovers.STEEL_MECHANICAL_PISTON_BE.get(), pos, state),
                STEEL_MECHANICAL_PISTON.get(), STICKY_STEEL_MECHANICAL_PISTON.get()).build(null));

    // ---- Steel Rope Pulley -----------------------------------------------------------------------------------------

    public static final DeferredBlock<SteelRopePulleyBlock> STEEL_ROPE_PULLEY = BLOCKS.registerBlock(
        "steel_rope_pulley", SteelRopePulleyBlock::new, steel());
    public static final DeferredItem<BlockItem> STEEL_ROPE_PULLEY_ITEM = ITEMS.registerSimpleBlockItem(STEEL_ROPE_PULLEY);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelRopePulleyBlockEntity>> STEEL_ROPE_PULLEY_BE =
        BLOCK_ENTITY_TYPES.register("steel_rope_pulley",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SteelRopePulleyBlockEntity(SteelMovers.STEEL_ROPE_PULLEY_BE.get(), pos, state),
                STEEL_ROPE_PULLEY.get()).build(null));

    // ---- Steel Gantry Carriage -------------------------------------------------------------------------------------

    public static final DeferredBlock<SteelGantryCarriageBlock> STEEL_GANTRY_CARRIAGE = BLOCKS.registerBlock(
        "steel_gantry_carriage", SteelGantryCarriageBlock::new, steel());
    public static final DeferredItem<BlockItem> STEEL_GANTRY_CARRIAGE_ITEM = ITEMS.registerSimpleBlockItem(STEEL_GANTRY_CARRIAGE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelGantryCarriageBlockEntity>> STEEL_GANTRY_CARRIAGE_BE =
        BLOCK_ENTITY_TYPES.register("steel_gantry_carriage",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SteelGantryCarriageBlockEntity(SteelMovers.STEEL_GANTRY_CARRIAGE_BE.get(), pos, state),
                STEEL_GANTRY_CARRIAGE.get()).build(null));

    private SteelMovers() {}

    /** Called from KineticTier.register: loading the class adds the entries to our registers. */
    public static void register() {}

    /** Called inside commonSetup's enqueueWork: twice Create's stress for each (Create's gantry carriage has none). */
    public static void commonSetup() {
        for (var piston : List.of(STEEL_MECHANICAL_PISTON, STICKY_STEEL_MECHANICAL_PISTON))
            BlockStressValues.IMPACTS.register(piston.get(),
                () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_PISTON.get()) * SPEED_MULTIPLIER);
        BlockStressValues.IMPACTS.register(STEEL_ROPE_PULLEY.get(),
            () -> BlockStressValues.getImpact(AllBlocks.ROPE_PULLEY.get()) * SPEED_MULTIPLIER);
        BlockStressValues.IMPACTS.register(STEEL_GANTRY_CARRIAGE.get(),
            () -> BlockStressValues.getImpact(AllBlocks.GANTRY_CARRIAGE.get()) * SPEED_MULTIPLIER);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(STEEL_MECHANICAL_PISTON_ITEM, STICKY_STEEL_MECHANICAL_PISTON_ITEM, STEEL_ROPE_PULLEY_ITEM,
            STEEL_GANTRY_CARRIAGE_ITEM);
    }

    // ---- Helpers for the mixins ------------------------------------------------------------------------------------

    public static boolean isSteelPiston(BlockState state) {
        return state.getBlock() instanceof SteelMechanicalPistonBlock;
    }

    public static boolean isStickySteelPiston(BlockState state) {
        return state.getBlock() instanceof SteelMechanicalPistonBlock piston && piston.isSticky();
    }

    public static boolean isSteelPulley(BlockState state) {
        return state.getBlock() instanceof SteelRopePulleyBlock;
    }

    public static boolean isSteelCarriage(BlockState state) {
        return state.getBlock() instanceof SteelGantryCarriageBlock;
    }

    /** The pole limit for the piston in this state: Create's config value, doubled for a steel piston. */
    public static int maxPoles(BlockState pistonState, int createLimit) {
        if (pistonState.getBlock() instanceof com.more_recipes.even_more_recipes.bitsbobs.ScrewJackBlock)
            return createLimit * com.more_recipes.even_more_recipes.bitsbobs.BitsDrives.JACK_REACH;
        return isSteelPiston(pistonState) ? createLimit * REACH_MULTIPLIER : createLimit;
    }

    /** The longest a piston of any kind can be: how far a broken head or pole looks for the rest of its piston. */
    public static int maxPolesAnyPiston() {
        return MechanicalPistonBlock.maxAllowedPistonPoles()
            * Math.max(REACH_MULTIPLIER, com.more_recipes.even_more_recipes.bitsbobs.BitsDrives.JACK_REACH);
    }

    /** Whether a gantry contraption is carried by a Steel Gantry Carriage (its anchor block, at local 0,0,0). */
    public static boolean hasSteelCarriage(Contraption contraption) {
        StructureBlockInfo anchor = contraption.getBlocks().get(BlockPos.ZERO);
        return anchor != null && isSteelCarriage(anchor.state());
    }
}
