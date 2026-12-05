package com.more_recipes.even_more_recipes.industry.crucible;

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

/**
 * Registration of the Steel Crucible and the Compressed Steel Crucible (see {@link CrucibleBlockEntity}) and their
 * recipe type {@code createevenmorerecipes:crucible_smelting}.
 */
public final class Crucibles {

    /** Create's standard processing JSON, in {@code recipe/crucible_smelting/}. */
    public static final WorkshopRecipeType SMELTING = WorkshopRecipeType.create("crucible_smelting", CrucibleSmeltingRecipe::new);

    public static final DeferredBlock<CrucibleBlock> CRUCIBLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steel_crucible", props -> new CrucibleBlock(props, false), properties(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> CRUCIBLE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CRUCIBLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrucibleBlockEntity>> CRUCIBLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("steel_crucible", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CrucibleBlockEntity(Crucibles.CRUCIBLE_BE.get(), pos, state, false),
            CRUCIBLE.get()).build(null));

    public static final DeferredBlock<CrucibleBlock> COMPRESSED_CRUCIBLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_steel_crucible", props -> new CrucibleBlock(props, true), properties(MapColor.COLOR_BLACK));
    public static final DeferredItem<BlockItem> COMPRESSED_CRUCIBLE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_CRUCIBLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrucibleBlockEntity>> COMPRESSED_CRUCIBLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_steel_crucible", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CrucibleBlockEntity(Crucibles.COMPRESSED_CRUCIBLE_BE.get(), pos, state, true),
            COMPRESSED_CRUCIBLE.get()).build(null));

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    static {
        // The arm feeds the input slots and takes results out of the output buffer.
        armPoint("steel_crucible", CRUCIBLE);
        armPoint("compressed_steel_crucible", COMPRESSED_CRUCIBLE);
    }

    private Crucibles() {}

    private static BlockBehaviour.Properties properties(MapColor colour) {
        // noOcclusion: the vessel is open on top, so neighbours must still draw their faces against it.
        return BlockBehaviour.Properties.of().mapColor(colour).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion();
    }

    private static void armPoint(String id, Supplier<? extends Block> block) {
        ARM_POINTS.register(id, () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(block.get());
            }
        });
    }

    /** Called from the mod constructor: loading the class adds the blocks, items, block entities and recipe type. */
    public static void init() {}

    /** Called from the mod constructor: binds our own register (Mechanical Arm points). */
    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<CrucibleBlockEntity> type : List.of(CRUCIBLE_BE.get(), COMPRESSED_CRUCIBLE_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(CRUCIBLE_ITEM.toStack(), COMPRESSED_CRUCIBLE_ITEM.toStack());
    }
}
