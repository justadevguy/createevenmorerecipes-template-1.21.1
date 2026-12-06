package com.more_recipes.even_more_recipes.frontier.horse_gin;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** FR5: registration of the Horse Gin (an animal-powered generator). */
public final class HorseGins {

    public static final DeferredBlock<HorseGinBlock> HORSE_GIN = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "horse_gin", HorseGinBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).mapColor(MapColor.WOOD).noOcclusion());
    public static final DeferredItem<BlockItem> HORSE_GIN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HORSE_GIN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HorseGinBlockEntity>> HORSE_GIN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("horse_gin",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new HorseGinBlockEntity(HorseGins.HORSE_GIN_BE.get(), pos, state),
                HORSE_GIN.get()).build(null));

    private HorseGins() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: the medium size class's capacity per RPM, and the RPM (for tooltips). */
    public static void commonSetup() {
        BlockStressValues.CAPACITIES.register(HORSE_GIN.get(), () -> (double) HorseGinBlockEntity.CAPACITY[2]);
        BlockStressValues.RPM.register(HORSE_GIN.get(), new BlockStressValues.GeneratedRpm(HorseGinBlockEntity.RPM, true));
    }

    public static List<ItemStack> tabItems() {
        return List.of(HORSE_GIN_ITEM.toStack());
    }
}
