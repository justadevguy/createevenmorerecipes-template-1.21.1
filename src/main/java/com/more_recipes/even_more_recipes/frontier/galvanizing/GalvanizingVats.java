package com.more_recipes.even_more_recipes.frontier.galvanizing;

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
 * FR10 Galvanizing Vat: registration of the vat, its block entity and its recipe type
 * {@code createevenmorerecipes:galvanizing} (see {@link GalvanizingVatBlockEntity}). Hooked into {@code Frontier} with
 * one line per method.
 */
public final class GalvanizingVats {

    /** Create's standard processing JSON, in {@code recipe/galvanizing/}. */
    public static final WorkshopRecipeType GALVANIZING = WorkshopRecipeType.create("galvanizing", GalvanizingRecipe::new);

    public static final DeferredBlock<GalvanizingVatBlock> VAT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "galvanizing_vat", GalvanizingVatBlock::new,
        // noOcclusion: the tub is open on top, so neighbours must still draw their faces against it.
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> VAT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(VAT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GalvanizingVatBlockEntity>> VAT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("galvanizing_vat", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GalvanizingVatBlockEntity(GalvanizingVats.VAT_BE.get(), pos, state), VAT.get()).build(null));

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    static {
        // The Mechanical Arm feeds the melt and work slots and takes the output buffer.
        armPoint("galvanizing_vat", VAT);
    }

    private GalvanizingVats() {}

    private static void armPoint(String id, Supplier<? extends Block> block) {
        ARM_POINTS.register(id, () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(block.get());
            }
        });
    }

    /** Called from {@code Frontier.init()}: loading the class adds the block, item, block entity and recipe type. */
    public static void init() {}

    /** Called from {@code Frontier.register}: our own register (Mechanical Arm point). */
    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VAT_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VAT_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(VAT_ITEM.toStack());
    }
}
