package com.more_recipes.even_more_recipes.kinetic.heat;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.more_recipes.even_more_recipes.kinetic.bearing.SteelBearingMovementBehaviour;
import com.more_recipes.even_more_recipes.kinetic.bearing.SteelMechanicalBearingBlock;
import com.more_recipes.even_more_recipes.kinetic.bearing.SteelMechanicalBearingBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Kinetic tier: the Friction Heater (rotation into Heated, never Superheated) and the Steel Mechanical Bearing (a
 * bearing that turns its contraption twice as fast). Loading this class adds both to the shared registers.
 */
public final class KineticHeat {

    // ---- Friction Heater (kinetic/heat) ---------------------------------------------------------------------------

    public static final DeferredBlock<FrictionHeaterBlock> FRICTION_HEATER = BLOCKS.registerBlock(
        "friction_heater", FrictionHeaterBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion()
            .lightLevel(state -> FrictionHeaterBlock.isKindled(state) ? 10 : 0));
    public static final DeferredItem<BlockItem> FRICTION_HEATER_ITEM = ITEMS.registerSimpleBlockItem(FRICTION_HEATER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FrictionHeaterBlockEntity>> FRICTION_HEATER_BE =
        BLOCK_ENTITY_TYPES.register("friction_heater",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new FrictionHeaterBlockEntity(KineticHeat.FRICTION_HEATER_BE.get(), pos, state),
                FRICTION_HEATER.get()).build(null));

    // ---- Steel Mechanical Bearing (kinetic/bearing) ---------------------------------------------------------------

    public static final DeferredBlock<SteelMechanicalBearingBlock> STEEL_MECHANICAL_BEARING = BLOCKS.registerBlock(
        "steel_mechanical_bearing", SteelMechanicalBearingBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> STEEL_MECHANICAL_BEARING_ITEM = ITEMS.registerSimpleBlockItem(STEEL_MECHANICAL_BEARING);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelMechanicalBearingBlockEntity>> STEEL_MECHANICAL_BEARING_BE =
        BLOCK_ENTITY_TYPES.register("steel_mechanical_bearing",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SteelMechanicalBearingBlockEntity(KineticHeat.STEEL_MECHANICAL_BEARING_BE.get(), pos, state),
                STEEL_MECHANICAL_BEARING.get()).build(null));

    private KineticHeat() {}

    /** Called from KineticTier.register: loading the class adds the entries to our registers. */
    public static void register() {}

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(FRICTION_HEATER.get(), () -> (double) FrictionHeaterBlockEntity.STRESS_IMPACT);
        // A Fluid Tank boiler on a kindled heater counts it as a kindled Blaze Burner: one heat level.
        // (BLAZE_BURNER reads the same blaze property, which this block only ever sets to NONE or KINDLED.)
        BoilerHeater.REGISTRY.register(FRICTION_HEATER.get(), BoilerHeater.BLAZE_BURNER);

        // The bearing is Create's at twice the stress, and a carried one counter-rotates its steel top plate.
        BlockStressValues.IMPACTS.register(STEEL_MECHANICAL_BEARING.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_BEARING.get()) * 2);
        MovementBehaviour.REGISTRY.register(STEEL_MECHANICAL_BEARING.get(), new SteelBearingMovementBehaviour());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(FRICTION_HEATER_ITEM, STEEL_MECHANICAL_BEARING_ITEM);
    }
}
