package com.more_recipes.even_more_recipes.fluids.horton;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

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
 * Fluid Expansion stage F6b, S13: the Horton Sphere, a Steel multiblock gas store (2x2 or 3x3, up to 3 high, 64,000 mB per
 * block, one gas). See {@code guide/systems/fluid-expansion.md}.
 */
public final class HortonSpheres {

    public static final DeferredBlock<HortonSphereBlock> HORTON_SPHERE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "horton_sphere", HortonSphereBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY)
            .strength(5.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredItem<BlockItem> HORTON_SPHERE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HORTON_SPHERE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HortonSphereBlockEntity>> HORTON_SPHERE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("horton_sphere", () -> BlockEntityType.Builder.of(
            (pos, state) -> new HortonSphereBlockEntity(HortonSpheres.HORTON_SPHERE_BE.get(), pos, state),
            HORTON_SPHERE.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, HortonSphereDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("horton_sphere", HortonSphereDisplaySource::new);

    private HortonSpheres() {}

    /** Loading the class adds the block, item and block entity type to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(HORTON_SPHERE.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HORTON_SPHERE_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(HORTON_SPHERE_ITEM.get()));
    }
}
