package com.more_recipes.even_more_recipes.fluids2.layup;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.molder.MoldingRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Holder of the Fiberglass Layup Table (Fluid Expansion II X2): the {@code layup} recipe type, block, item, block entity, and the Glass Fibre Mat / Fiberglass Sheet. */
public final class Layup {

    public static final WorkshopRecipeType LAYUP =
        WorkshopRecipeType.create("layup", params -> new MoldingRecipe(Layup.LAYUP, params));

    /** Stress per RPM of the Layup Table. */
    public static final double STRESS_IMPACT = 6;

    public static final DeferredItem<Item> GLASS_FIBRE_MAT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("glass_fibre_mat");
    public static final DeferredItem<Item> FIBERGLASS_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("fiberglass_sheet");

    public static final DeferredBlock<KettleBlock> TABLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "fiberglass_layup_table", props -> new KettleBlock(props, false, () -> Layup.TABLE_BE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> TABLE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TABLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LayupTableBlockEntity>> TABLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("fiberglass_layup_table", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LayupTableBlockEntity(Layup.TABLE_BE.get(), pos, state), TABLE.get()).build(null));

    private Layup() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(TABLE.get(), () -> STRESS_IMPACT);
        DisplaySource.BY_BLOCK.add(TABLE.get(), Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Brewing.registerKettle(event, TABLE_BE.get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(TABLE_ITEM.toStack(), GLASS_FIBRE_MAT.toStack(), FIBERGLASS_SHEET.toStack());
    }
}
