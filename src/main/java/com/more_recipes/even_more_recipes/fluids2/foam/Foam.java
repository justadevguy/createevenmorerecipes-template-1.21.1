package com.more_recipes.even_more_recipes.fluids2.foam;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Holder of the Foam Sprayer and Foam Insulation (Fluid Expansion II X2). */
public final class Foam {

    public static final DeferredBlock<FoamSprayerBlock> SPRAYER = CreateEvenMoreRecipes.BLOCKS.registerBlock("foam_sprayer",
        FoamSprayerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 6.0f)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> SPRAYER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SPRAYER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoamSprayerBlockEntity>> SPRAYER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("foam_sprayer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FoamSprayerBlockEntity(Foam.SPRAYER_BE.get(), pos, state), SPRAYER.get()).build(null));

    public static final DeferredBlock<FoamInsulationBlock> FOAM_INSULATION = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "foam_insulation", FoamInsulationBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW)
            .strength(0.5f).sound(SoundType.WOOL).noOcclusion().dynamicShape());
    public static final DeferredItem<BlockItem> FOAM_INSULATION_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FOAM_INSULATION);

    private Foam() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        MovementBehaviour.REGISTRY.register(SPRAYER.get(), new FoamSprayerMovementBehaviour());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SPRAYER_BE.get(), FoamSprayerBlockEntity::fluidHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(SPRAYER_ITEM.toStack(), FOAM_INSULATION_ITEM.toStack());
    }
}
