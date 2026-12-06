package com.more_recipes.even_more_recipes.nozzle;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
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
 * Extension Nozzle and Pressurized Nozzle: full-block hubs that spread the air current ending on them (and its
 * processing type) out of every other side. See guide/systems/fan.md.
 */
public final class Nozzles {
    public static final DeferredBlock<NozzleBlock> EXTENSION_NOZZLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "extension_nozzle", p -> new NozzleBlock(p, NozzleTier.EXTENSION),
        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5f, 6.0f).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> EXTENSION_NOZZLE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(EXTENSION_NOZZLE);

    public static final DeferredBlock<NozzleBlock> PRESSURIZED_NOZZLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "pressurized_nozzle", p -> new NozzleBlock(p, NozzleTier.PRESSURIZED),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.5f, 6.0f).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> PRESSURIZED_NOZZLE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PRESSURIZED_NOZZLE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NozzleBlockEntity>> NOZZLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("nozzle",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new NozzleBlockEntity(Nozzles.NOZZLE_BE.get(), pos, state),
                EXTENSION_NOZZLE.get(), PRESSURIZED_NOZZLE.get()).build(null));

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
        DeferredRegister.create(Registries.PARTICLE_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<ParticleType<?>, ParticleType<NozzleAirFlowParticleData>> AIR_FLOW =
        PARTICLE_TYPES.register("nozzle_air_flow", NozzleAirFlowParticleData::createType);

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, NozzleDisplaySource> NOZZLE_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("nozzle", NozzleDisplaySource::new);

    private Nozzles() {}

    /** Called from the mod constructor: loads the class (blocks, items, block entity) and adds our registers. */
    public static void register(IEventBus modEventBus) {
        PARTICLE_TYPES.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(EXTENSION_NOZZLE.get(), NOZZLE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(PRESSURIZED_NOZZLE.get(), NOZZLE_DISPLAY_SOURCE.get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(EXTENSION_NOZZLE_ITEM.toStack(), PRESSURIZED_NOZZLE_ITEM.toStack());
    }
}
