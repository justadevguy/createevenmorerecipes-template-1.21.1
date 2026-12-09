package com.more_recipes.even_more_recipes.fluids.pyrolysis;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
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

/** F4a C3: the Pyrolysis Retort and its recipe type {@code createevenmorerecipes:pyrolysis}. */
public final class Pyrolysis {

    public static final WorkshopRecipeType PYROLYSIS = WorkshopRecipeType.create("pyrolysis", PyrolysisRecipe::new);

    public static final DeferredBlock<PyrolysisRetortBlock> RETORT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "pyrolysis_retort", props -> new PyrolysisRetortBlock(props, false),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredItem<BlockItem> RETORT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(RETORT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PyrolysisRetortBlockEntity>> RETORT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pyrolysis_retort", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PyrolysisRetortBlockEntity(Pyrolysis.RETORT_BE.get(), pos, state, false),
            RETORT.get()).build(null));

    public static final DeferredBlock<PyrolysisRetortBlock> COMPRESSED_RETORT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_pyrolysis_retort", props -> new PyrolysisRetortBlock(props, true),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_RETORT_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_RETORT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PyrolysisRetortBlockEntity>> COMPRESSED_RETORT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_pyrolysis_retort", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PyrolysisRetortBlockEntity(Pyrolysis.COMPRESSED_RETORT_BE.get(), pos, state, true),
            COMPRESSED_RETORT.get()).build(null));

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    static {
        armPoint("pyrolysis_retort", RETORT);
        armPoint("compressed_pyrolysis_retort", COMPRESSED_RETORT);
    }

    private Pyrolysis() {}

    private static void armPoint(String id, Supplier<? extends Block> block) {
        ARM_POINTS.register(id, () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(block.get());
            }
        });
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
    }

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<PyrolysisRetortBlockEntity> type : List.of(RETORT_BE.get(), COMPRESSED_RETORT_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(RETORT_ITEM.toStack(), COMPRESSED_RETORT_ITEM.toStack());
    }
}
