package com.more_recipes.even_more_recipes.utility_alloys.heater;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllDisplaySources;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers the Kinetic Induction Heater and Compressed Kinetic Induction Heater.
 */
public final class InductionHeaters {

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DisplaySource, InductionHeaterDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("induction_heater", InductionHeaterDisplaySource::new);

    private static final BlockBehaviour.Properties PROPS = BlockBehaviour.Properties.of()
        .mapColor(MapColor.METAL)
        .strength(4.5f, 6.0f)
        .sound(SoundType.METAL)
        .requiresCorrectToolForDrops()
        .lightLevel(state -> state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL)
            && state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != HeatLevel.NONE ? 12 : 0);

    public static final DeferredBlock<InductionHeaterBlock> INDUCTION_HEATER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("induction_heater",
            p -> new InductionHeaterBlock(p, false), PROPS);
    public static final DeferredItem<BlockItem> INDUCTION_HEATER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(INDUCTION_HEATER);

    public static final DeferredBlock<InductionHeaterBlock> COMPRESSED_INDUCTION_HEATER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_induction_heater",
            p -> new InductionHeaterBlock(p, true), PROPS);
    public static final DeferredItem<BlockItem> COMPRESSED_INDUCTION_HEATER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_INDUCTION_HEATER);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InductionHeaterBlockEntity>> INDUCTION_HEATER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("induction_heater",
            () -> BlockEntityType.Builder.of(InductionHeaters::createBase, INDUCTION_HEATER.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InductionHeaterBlockEntity>> COMPRESSED_INDUCTION_HEATER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_induction_heater",
            () -> BlockEntityType.Builder.of(InductionHeaters::createCompressed, COMPRESSED_INDUCTION_HEATER.get()).build(null));

    private static InductionHeaterBlockEntity createBase(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return new InductionHeaterBlockEntity(INDUCTION_HEATER_BE.get(), pos, state, false);
    }

    private static InductionHeaterBlockEntity createCompressed(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return new InductionHeaterBlockEntity(COMPRESSED_INDUCTION_HEATER_BE.get(), pos, state, true);
    }

    private InductionHeaters() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(INDUCTION_HEATER.get(), () -> InductionHeaterBlockEntity.BASE_STRESS);
        BlockStressValues.IMPACTS.register(COMPRESSED_INDUCTION_HEATER.get(), () -> InductionHeaterBlockEntity.COMPRESSED_STRESS);

        BoilerHeater heater = (level, pos, state) -> {
            if (!state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL))
                return BoilerHeater.NO_HEAT;
            return switch (state.getValue(BlazeBurnerBlock.HEAT_LEVEL)) {
                case SEETHING -> 2;
                case KINDLED -> 1;
                default -> BoilerHeater.NO_HEAT;
            };
        };
        BoilerHeater.REGISTRY.register(INDUCTION_HEATER.get(), heater);
        BoilerHeater.REGISTRY.register(COMPRESSED_INDUCTION_HEATER.get(), heater);

        DisplaySource.BY_BLOCK.add(INDUCTION_HEATER.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_INDUCTION_HEATER.get(), DISPLAY_SOURCE.get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(INDUCTION_HEATER_ITEM.toStack(), COMPRESSED_INDUCTION_HEATER_ITEM.toStack());
    }
}
