package com.more_recipes.even_more_recipes.fluids.leacher;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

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

/** Fluid Expansion B11: the Lye Leacher and its recipe type {@code leaching}. */
public final class Leachers {

    public static final WorkshopRecipeType LEACHING = WorkshopRecipeType.create("leaching", LeachingRecipe::new);

    public static final DeferredBlock<LeacherBlock> LEACHER = CreateEvenMoreRecipes.BLOCKS.registerBlock("lye_leacher",
        LeacherBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0f, 6f)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> LEACHER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(LEACHER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LeacherBlockEntity>> LEACHER_TYPE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("lye_leacher", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LeacherBlockEntity(Leachers.LEACHER_TYPE.get(), pos, state), LEACHER.get()).build(null));

    private Leachers() {}

    public static void init() {}

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, LEACHER_TYPE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LEACHER_TYPE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(LEACHER_ITEM.toStack());
    }
}
