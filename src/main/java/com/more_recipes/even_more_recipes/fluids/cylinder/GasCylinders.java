package com.more_recipes.even_more_recipes.fluids.cylinder;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid Expansion F6a, S12: the Gas Cylinder (4,000 mB) and the Compressed Gas Cylinder (32,000 mB), items that hold
 * only gases and place as a small upright cylinder block.
 */
public final class GasCylinders {

    public static final int CAPACITY = 4_000;
    public static final int COMPRESSED_CAPACITY = 32_000;
    /** Supercompressed Gas Cylinder: 4x the Compressed one (supercompressed/). */
    public static final int SUPER_CAPACITY = COMPRESSED_CAPACITY * com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier.SUPER_TANK_FACTOR;

    public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gas_cylinders"));

    private static final BlockBehaviour.Properties STEEL = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
        .mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK).strength(3.0f, 6.0f).noOcclusion();

    public static final DeferredBlock<GasCylinderBlock> CYLINDER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "gas_cylinder", p -> new GasCylinderBlock(p, CAPACITY), STEEL);
    public static final DeferredItem<GasCylinderItem> CYLINDER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "gas_cylinder", p -> new GasCylinderItem(CYLINDER.get(), p), new Item.Properties().stacksTo(1));
    public static final DeferredBlock<GasCylinderBlock> COMPRESSED_CYLINDER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_gas_cylinder", p -> new GasCylinderBlock(p, COMPRESSED_CAPACITY), STEEL);
    public static final DeferredItem<GasCylinderItem> COMPRESSED_CYLINDER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "compressed_gas_cylinder", p -> new GasCylinderItem(COMPRESSED_CYLINDER.get(), p), new Item.Properties().stacksTo(1));

    public static final DeferredBlock<GasCylinderBlock> SUPER_CYLINDER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "supercompressed_gas_cylinder", p -> new GasCylinderBlock(p, SUPER_CAPACITY), STEEL);
    public static final DeferredItem<GasCylinderItem> SUPER_CYLINDER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "supercompressed_gas_cylinder", p -> new GasCylinderItem(SUPER_CYLINDER.get(), p), new Item.Properties().stacksTo(1));

    /** One block entity type for all cylinders. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasCylinderBlockEntity>> CYLINDER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("gas_cylinder", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GasCylinderBlockEntity(GasCylinders.CYLINDER_BE.get(), pos, state),
            CYLINDER.get(), COMPRESSED_CYLINDER.get(), SUPER_CYLINDER.get()).build(null));

    private GasCylinders() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CYLINDER_BE.get(), (be, side) -> be.tank());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new GasCylinderHandler(stack, CAPACITY),
            CYLINDER_ITEM.get());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new GasCylinderHandler(stack, COMPRESSED_CAPACITY),
            COMPRESSED_CYLINDER_ITEM.get());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new GasCylinderHandler(stack, SUPER_CAPACITY),
            SUPER_CYLINDER_ITEM.get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(CYLINDER_ITEM.get()), new ItemStack(COMPRESSED_CYLINDER_ITEM.get()));
    }
}
