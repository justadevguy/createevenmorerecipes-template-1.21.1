package com.more_recipes.even_more_recipes.frontier.crucible;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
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
 * FR23 Alloy Crucible: registration of the block, BE, recipe type {@code createevenmorerecipes:crucible_alloying} and arm point.
 */
public final class AlloyCrucibles {

    public static final WorkshopRecipeType ALLOYING = WorkshopRecipeType.create("crucible_alloying", CrucibleAlloyingRecipe::new);

    public static final DeferredBlock<AlloyCrucibleBlock> CRUCIBLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "alloy_crucible", AlloyCrucibleBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> CRUCIBLE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CRUCIBLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlloyCrucibleBlockEntity>> CRUCIBLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("alloy_crucible", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AlloyCrucibleBlockEntity(AlloyCrucibles.CRUCIBLE_BE.get(), pos, state),
            CRUCIBLE.get()).build(null));

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    static {
        armPoint("alloy_crucible", CRUCIBLE);
    }

    private AlloyCrucibles() {}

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

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(CRUCIBLE.get(), () -> 8.0);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRUCIBLE_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CRUCIBLE_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CRUCIBLE_ITEM.toStack());
    }
}
