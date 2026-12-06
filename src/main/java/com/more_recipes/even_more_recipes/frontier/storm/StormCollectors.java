package com.more_recipes.even_more_recipes.frontier.storm;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * FR16 Storm Collector: registration of the collector, its block entity, the {@code fulgurite} item and the recipe
 * type {@code createevenmorerecipes:charging} (see {@link StormCollectorBlockEntity}). Hooked into {@code Frontier}.
 */
public final class StormCollectors {

    /** {@code recipe/charging/}: one item, one result, a {@code charge} cost. Bound by {@code Workshop.register}. */
    public static final WorkshopRecipeType CHARGING = WorkshopRecipeType.create("charging", ChargingRecipe.Serializer::new);

    public static final DeferredBlock<StormCollectorBlock> STORM_COLLECTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "storm_collector", StormCollectorBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE).noOcclusion()
            .lightLevel(state -> state.getValue(StormCollectorBlock.CHARGE_LEVEL) * 2));
    public static final DeferredItem<BlockItem> STORM_COLLECTOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STORM_COLLECTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StormCollectorBlockEntity>> STORM_COLLECTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("storm_collector", () -> BlockEntityType.Builder.of(
            (pos, state) -> new StormCollectorBlockEntity(StormCollectors.STORM_COLLECTOR_BE.get(), pos, state),
            STORM_COLLECTOR.get()).build(null));

    /** Glassy lightning-fused sand; Glassworks (FR14) turns it into tinted glass. */
    public static final DeferredItem<Item> FULGURITE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("fulgurite");

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    static {
        // The Mechanical Arm feeds the input slot and takes the output slot.
        armPoint("storm_collector", STORM_COLLECTOR);
    }

    private StormCollectors() {}

    private static void armPoint(String id, Supplier<? extends Block> block) {
        ARM_POINTS.register(id, () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(block.get());
            }
        });
    }

    /** Called from {@code Frontier.init()}: loading the class adds the block, items, block entity and recipe type. */
    public static void init() {}

    /** Called from {@code Frontier.register}: our own register (Mechanical Arm point). */
    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STORM_COLLECTOR_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(STORM_COLLECTOR_ITEM.toStack(), FULGURITE.toStack());
    }
}
