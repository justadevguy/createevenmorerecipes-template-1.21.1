package com.more_recipes.even_more_recipes.foundry.bessemer;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Registration of the Bessemer Converter (see {@link BessemerConverterBlockEntity}) and its recipe type
 * {@code createevenmorerecipes:converting}. Hooked into {@code Foundry} under {@code // F7 Bessemer Converter}.
 */
public final class BessemerConverters {

    /** Create's standard processing JSON plus {@code min_temperature} and {@code min_air}, in {@code recipe/converting/}. */
    public static final WorkshopRecipeType CONVERTING = WorkshopRecipeType.create("converting", ConvertingRecipe.Serializer::new);

    public static final Machine<BessemerConverterBlock, BessemerConverterBlockEntity> CONVERTER =
        WorkshopMachines.register("bessemer_converter", BessemerConverterBlock::new, BessemerConverterBlockEntity::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 9f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());

    /** Fluxes (Calcite, Limestone, ...): the flux slot takes only these. */
    public static final TagKey<Item> FLUX = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "blast_flux"));
    /** The lining item; the Converter looks it up by id (it is registered by the Materials stage). */
    public static final ResourceLocation LINING_ITEM = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "refractory_lining");
    /** The only fluid the input tank takes (registered in {@code FoundryFluids}). */
    public static final ResourceLocation MOLTEN_CAST_IRON = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "molten_cast_iron");

    private BessemerConverters() {}

    /** Called from {@code Foundry.init}: loading the class registers the block, item, block entity and recipe type. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CONVERTER.type().get(), (be, side) -> be.fluidHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONVERTER.type().get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CONVERTER.stack());
    }
}
