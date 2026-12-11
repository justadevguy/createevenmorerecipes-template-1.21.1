package com.more_recipes.even_more_recipes.fluids2.propellant;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.ChemRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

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

/** Holder of the Propellant Mixer (Fluid Expansion II X5, Line 8): block, item, block entity type and the {@code propellant_mixing} recipe type. */
public final class PropellantMixing {

    public static final WorkshopRecipeType PROPELLANT_MIXING =
        WorkshopRecipeType.create("propellant_mixing", params -> new ChemRecipe(PropellantMixing.PROPELLANT_MIXING, params, false));

    public static final DeferredBlock<KettleBlock> PROPELLANT_MIXER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "propellant_mixer", props -> new KettleBlock(props, false, () -> PropellantMixing.PROPELLANT_MIXER_BE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 6f)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> PROPELLANT_MIXER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PROPELLANT_MIXER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PropellantMixerBlockEntity>> PROPELLANT_MIXER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("propellant_mixer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PropellantMixerBlockEntity(PropellantMixing.PROPELLANT_MIXER_BE.get(), pos, state), PROPELLANT_MIXER.get()).build(null));

    private PropellantMixing() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(PROPELLANT_MIXER.get(), () -> KettleBlockEntity.STRESS_IMPACT);
        DisplaySource.BY_BLOCK.add(PROPELLANT_MIXER.get(), Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<PropellantMixerBlockEntity> type = PROPELLANT_MIXER_BE.get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(PROPELLANT_MIXER_ITEM.toStack());
    }
}
