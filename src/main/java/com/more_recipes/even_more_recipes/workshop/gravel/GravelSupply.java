package com.more_recipes.even_more_recipes.workshop.gravel;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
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
 * Gravel supply (Sifting Industry chat 4): the Rock Breaker (a stone into its own gravel; recipe type
 * {@code rock_breaking}), the Gravel Bin (bulk storage that feeds a Sifter below), Gravel Tailings and the Tailings Path.
 */
public final class GravelSupply {

    public static final WorkshopRecipeType ROCK_BREAKING = WorkshopRecipeType.create("rock_breaking", RockBreakingRecipe::new);

    public static final Machine<RockBreakerBlock, RockBreakerBlockEntity> BREAKER = WorkshopMachines.register("rock_breaker",
        RockBreakerBlock::new,
        (type, pos, state) -> new RockBreakerBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.STONE));

    public static final DeferredBlock<GravelBinBlock> BIN = CreateEvenMoreRecipes.BLOCKS.registerBlock("gravel_bin",
        GravelBinBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2f).sound(SoundType.WOOD)
            .noOcclusion());
    public static final DeferredItem<BlockItem> BIN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BIN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GravelBinBlockEntity>> BIN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("gravel_bin",
            () -> BlockEntityType.Builder.of(GravelBinBlockEntity::new, BIN.get()).build(null));

    /** What a Gravel Bin holds. */
    public static final TagKey<Item> BIN_CONTENTS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gravel_bin_contents"));

    public static final DeferredItem<Item> TAILINGS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("gravel_tailings");

    /** Paving: walking on it is a quarter faster. */
    public static final DeferredBlock<Block> PATH = CreateEvenMoreRecipes.BLOCKS.registerBlock("tailings_path",
        Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).mapColor(MapColor.TERRACOTTA_GRAY)
            .strength(1f).sound(SoundType.GRAVEL).speedFactor(1.25f));
    public static final DeferredItem<BlockItem> PATH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PATH);

    static {
        WorkshopMachines.armPoint("rock_breaker", BREAKER.block());
    }

    private GravelSupply() {}

    /** Called from {@code Workshop.init()}. */
    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(BREAKER.block(), RockBreakerBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, BREAKER.type().get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BIN_BE.get(), (bin, side) -> bin.inventory);
    }

    public static List<ItemStack> tabItems() {
        return List.of(BREAKER.stack(), BIN_ITEM.toStack(), TAILINGS.toStack(), PATH_ITEM.toStack());
    }
}
