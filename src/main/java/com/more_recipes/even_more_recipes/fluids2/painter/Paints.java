package com.more_recipes.even_more_recipes.fluids2.painter;

import java.util.ArrayList;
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
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Line 3 Paints and Finishes (Fluid Expansion II X3): the Spray Painter, the painted decor families
 * ({@link PaintedDecor}) and the data-driven block families it paints ({@link PaintTargets}). Hooked through
 * {@code finishes.Finishes}.
 */
public final class Paints {

    public static final DeferredBlock<SprayPainterBlock> PAINTER = CreateEvenMoreRecipes.BLOCKS.registerBlock("spray_painter",
        SprayPainterBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.5f, 6.0f)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> PAINTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PAINTER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SprayPainterBlockEntity>> PAINTER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("spray_painter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SprayPainterBlockEntity(Paints.PAINTER_BE.get(), pos, state), PAINTER.get()).build(null));

    private Paints() {}

    public static void init() {
        PaintedDecor.init();
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(PaintTargets.INSTANCE));
    }

    public static void commonSetup() {
        MovementBehaviour.REGISTRY.register(PAINTER.get(), new SprayPainterMovementBehaviour());
        // The painter recolours the solid block in front of it: a piston pushing along its face must not drag that block in.
        com.simibubi.create.api.contraption.BlockMovementChecks.registerNotSupportiveCheck((state, direction) ->
            state.is(PAINTER.get()) && state.getValue(SprayPainterBlock.FACING) == direction
                ? com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult.SUCCESS
                : com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult.PASS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PAINTER_BE.get(), SprayPainterBlockEntity::fluidHandler);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(PAINTER_ITEM.toStack());
        items.addAll(PaintedDecor.tabItems());
        return items;
    }
}
