package com.more_recipes.even_more_recipes.industry.distillation;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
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
 * Industry stage 2: the Distillation Column (a base/controller and 1-8 stackable levels, see
 * {@link DistillationColumnBlockEntity}) and its recipe type {@code createevenmorerecipes:distilling}
 * ({@link DistillingRecipe}, recipes in {@code recipe/distilling/}). Hooked into {@code Industry} with one line per
 * method.
 */
public final class Distillation {

    /** The recipe type (registered on the Workshop's recipe registers, which the mod constructor binds). */
    public static final WorkshopRecipeType DISTILLING = WorkshopRecipeType.create("distilling", DistillingRecipe.Serializer::new);

    public static final DeferredBlock<DistillationColumnBlock> COLUMN = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "distillation_column", DistillationColumnBlock::new, properties());
    public static final DeferredItem<BlockItem> COLUMN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COLUMN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DistillationColumnBlockEntity>> COLUMN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("distillation_column", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DistillationColumnBlockEntity(Distillation.COLUMN_BE.get(), pos, state),
            COLUMN.get()).build(null));

    public static final DeferredBlock<DistillationSegmentBlock> SEGMENT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "distillation_segment", DistillationSegmentBlock::new, properties().noOcclusion());
    public static final DeferredItem<BlockItem> SEGMENT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SEGMENT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DistillationSegmentBlockEntity>> SEGMENT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("distillation_segment", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DistillationSegmentBlockEntity(Distillation.SEGMENT_BE.get(), pos, state),
            SEGMENT.get()).build(null));

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);
    /** {@code industry/full_column}: a run put a fraction into level 8 ({@link DistillingRecipe#MAX_LEVELS}), the top of a full tower. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> FULL_COLUMN_TRIGGER =
        TRIGGERS.register("distillation_full_column", PlayerTrigger::new);
    /** {@code distillation_cracking}: a column finished a run of a cracking recipe (Ultra heat or a superheated requirement). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> CRACKING_TRIGGER =
        TRIGGERS.register("distillation_cracking", PlayerTrigger::new);
    /** {@code distillation_max_reflux}: a column finished a run with {@link DistillationColumnBlockEntity#MAX_REFLUX_LEVELS} or more spare levels. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> MAX_REFLUX_TRIGGER =
        TRIGGERS.register("distillation_max_reflux", PlayerTrigger::new);
    /** {@code industry/cool_running}: a Combustion Engine started running on Coolant (fired by the engine). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> COOL_RUNNING_TRIGGER =
        TRIGGERS.register("combustion_coolant", PlayerTrigger::new);

    private Distillation() {}

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK);
    }

    /** From {@code Industry.init()}: loading the class registers the blocks, items, block entities and recipe type. */
    public static void init() {}

    /** From {@code Industry.register}: the advancement triggers. */
    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COLUMN_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COLUMN_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SEGMENT_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(COLUMN_ITEM.toStack(), SEGMENT_ITEM.toStack());
    }
}
