package com.more_recipes.even_more_recipes.fluids2.algae;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.agro.AgroRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.soulstill.SoulStillBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Holder of the Algae Bioreactor (Fluid Expansion II X4, Line 6): blocks, block entity types and the {@code algae_growing} type. */
public final class Algae {

    public static final WorkshopRecipeType ALGAE_GROWING =
        WorkshopRecipeType.create("algae_growing", params -> new AgroRecipe(Algae.ALGAE_GROWING, params, false, false));

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    public static final DeferredBlock<SoulStillBlock> BIOREACTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "algae_bioreactor", props -> new SoulStillBlock(props, false, () -> Algae.BIOREACTOR_BE.get()), properties(MapColor.COLOR_GREEN));
    public static final DeferredItem<BlockItem> BIOREACTOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BIOREACTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlgaeBioreactorBlockEntity>> BIOREACTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("algae_bioreactor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AlgaeBioreactorBlockEntity(Algae.BIOREACTOR_BE.get(), pos, state, false), BIOREACTOR.get()).build(null));

    public static final DeferredBlock<SoulStillBlock> COMPRESSED_BIOREACTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_algae_bioreactor", props -> new SoulStillBlock(props, true, () -> Algae.COMPRESSED_BIOREACTOR_BE.get()),
        properties(MapColor.EMERALD));
    public static final DeferredItem<BlockItem> COMPRESSED_BIOREACTOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_BIOREACTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlgaeBioreactorBlockEntity>> COMPRESSED_BIOREACTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_algae_bioreactor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AlgaeBioreactorBlockEntity(Algae.COMPRESSED_BIOREACTOR_BE.get(), pos, state, true),
            COMPRESSED_BIOREACTOR.get()).build(null));

    private Algae() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(BIOREACTOR.get(), Brewing.DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_BIOREACTOR.get(), Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<AlgaeBioreactorBlockEntity> type : List.of(BIOREACTOR_BE.get(), COMPRESSED_BIOREACTOR_BE.get()))
            Brewing.registerKettle(event, type);
    }

    public static List<ItemStack> tabItems() {
        return List.of(BIOREACTOR_ITEM.toStack(), COMPRESSED_BIOREACTOR_ITEM.toStack());
    }
}
