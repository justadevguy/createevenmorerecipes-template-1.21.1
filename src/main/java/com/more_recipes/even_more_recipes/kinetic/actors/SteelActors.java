package com.more_recipes.even_more_recipes.kinetic.actors;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Kinetic tier's steel actors: Steel Drill, Saw, Harvester and Plough, Create's contraption tools with a steel
 * upgrade. Each is a subclass of Create's block with its own block entity type (where Create has one).
 * <ul>
 * <li>Steel Drill: 3x break speed, stationary and on contraptions; can carry Fortune (I to III) or Silk Touch from an
 * Enchanted Book ({@link SteelDrillEnchantRecipe}).</li>
 * <li>Steel Saw: 3x break and tree-felling speed, 2x on stationary cutting.</li>
 * <li>Steel Harvester and Plough: work the 3-wide strip in front of them ({@link ActorStrip}).</li>
 * </ul>
 * Loading this class (from {@link com.more_recipes.even_more_recipes.kinetic.KineticTier#register}) adds its entries
 * to the shared registers.
 */
public final class SteelActors {

    /** Stress per RPM of the drill and saw, as a multiple of Create's (they work faster, and so cost more). */
    public static final double STRESS_MULTIPLIER = 2;

    // ---- Registers of its own -------------------------------------------------------------------------------------

    private static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    /** The Steel Drill's Fortune or Silk Touch, on its item. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DrillEnchantment>> DRILL_ENCHANTMENT =
        COMPONENTS.registerComponentType("drill_enchantment", b -> b
            .persistent(DrillEnchantment.CODEC)
            .networkSynchronized(DrillEnchantment.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<SteelDrillEnchantRecipe>> DRILL_ENCHANT_SERIALIZER =
        SERIALIZERS.register("steel_drill_enchanting", () -> new SimpleCraftingRecipeSerializer<>(SteelDrillEnchantRecipe::new));

    // ---- Blocks ---------------------------------------------------------------------------------------------------

    private static BlockBehaviour.Properties steel() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion();
    }

    public static final DeferredBlock<SteelDrillBlock> STEEL_DRILL = BLOCKS.registerBlock("steel_drill", SteelDrillBlock::new, steel());
    public static final DeferredItem<SteelDrillItem> STEEL_DRILL_ITEM =
        ITEMS.registerItem("steel_drill", p -> new SteelDrillItem(STEEL_DRILL.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelDrillBlockEntity>> STEEL_DRILL_BE =
        BLOCK_ENTITY_TYPES.register("steel_drill",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SteelDrillBlockEntity(SteelActors.STEEL_DRILL_BE.get(), pos, state),
                STEEL_DRILL.get()).build(null));

    public static final DeferredBlock<SteelSawBlock> STEEL_SAW = BLOCKS.registerBlock("steel_saw", SteelSawBlock::new, steel());
    public static final DeferredItem<BlockItem> STEEL_SAW_ITEM = ITEMS.registerSimpleBlockItem(STEEL_SAW);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelSawBlockEntity>> STEEL_SAW_BE =
        BLOCK_ENTITY_TYPES.register("steel_saw",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SteelSawBlockEntity(SteelActors.STEEL_SAW_BE.get(), pos, state),
                STEEL_SAW.get()).build(null));

    public static final DeferredBlock<SteelHarvesterBlock> STEEL_HARVESTER =
        BLOCKS.registerBlock("steel_harvester", SteelHarvesterBlock::new, steel().forceSolidOn());
    public static final DeferredItem<BlockItem> STEEL_HARVESTER_ITEM = ITEMS.registerSimpleBlockItem(STEEL_HARVESTER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HarvesterBlockEntity>> STEEL_HARVESTER_BE =
        BLOCK_ENTITY_TYPES.register("steel_harvester",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new HarvesterBlockEntity(SteelActors.STEEL_HARVESTER_BE.get(), pos, state),
                STEEL_HARVESTER.get()).build(null));

    public static final DeferredBlock<SteelPloughBlock> STEEL_PLOUGH =
        BLOCKS.registerBlock("steel_plough", SteelPloughBlock::new, steel().forceSolidOn());
    public static final DeferredItem<BlockItem> STEEL_PLOUGH_ITEM = ITEMS.registerSimpleBlockItem(STEEL_PLOUGH);

    static {
        // The Mechanical Arm can feed a running saw that faces up, as Create's.
        ARM_POINTS.register("steel_saw", () -> new AllArmInteractionPointTypes.SawType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(STEEL_SAW.get()) && state.getValue(SawBlock.FACING) == Direction.UP
                    && level.getBlockEntity(pos) instanceof SawBlockEntity saw && saw.getSpeed() != 0;
            }
        });
    }

    private SteelActors() {}

    /** Called from {@code KineticTier.register}, which also loads this class so the entries above exist in time. */
    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        SERIALIZERS.register(modEventBus);
        ARM_POINTS.register(modEventBus);
    }

    /** Called inside commonSetup's enqueueWork: stress, movement behaviours, and Create's contraption checks. */
    public static void commonSetup() {
        // The drill and saw cost 2x Create's stress (follows Create's stress config); the harvester and plough have none.
        BlockStressValues.IMPACTS.register(STEEL_DRILL.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_DRILL.get()) * STRESS_MULTIPLIER);
        BlockStressValues.IMPACTS.register(STEEL_SAW.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_SAW.get()) * STRESS_MULTIPLIER);

        MovementBehaviour.REGISTRY.register(STEEL_DRILL.get(), new SteelDrillMovementBehaviour());
        MovementBehaviour.REGISTRY.register(STEEL_SAW.get(), new SteelSawMovementBehaviour());
        MovementBehaviour.REGISTRY.register(STEEL_HARVESTER.get(), new SteelHarvesterMovementBehaviour());
        MovementBehaviour.REGISTRY.register(STEEL_PLOUGH.get(), new SteelPloughMovementBehaviour());

        // Create's own drill and saw don't hold up what is stuck to their working face (checked by block id, so ours
        // need the same). The harvester and plough are caught by Create's AttachedActorBlock test.
        BlockMovementChecks.registerNotSupportiveCheck((state, direction) ->
            (state.is(STEEL_DRILL.get()) || state.is(STEEL_SAW.get()))
                && state.getValue(BlockStateProperties.FACING) == direction
                    ? BlockMovementChecks.CheckResult.SUCCESS : BlockMovementChecks.CheckResult.PASS);
    }

    /** The Saw's belt-and-hopper input, as Create registers for its own saw. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEEL_SAW_BE.get(),
            (be, context) -> context != Direction.DOWN ? be.inventory : null);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(STEEL_DRILL_ITEM, STEEL_SAW_ITEM, STEEL_HARVESTER_ITEM, STEEL_PLOUGH_ITEM);
    }
}
