package com.more_recipes.even_more_recipes.fluids.blender;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Fluid Expansion B6: the Inline Fluid Mixer and its recipe type {@code createevenmorerecipes:blending}. */
public final class Blender {

    /** Create's standard processing JSON, in {@code recipe/blending/}. */
    public static final WorkshopRecipeType BLENDING = WorkshopRecipeType.create("blending", BlendingRecipe::new);

    public static final Machine<InlineFluidMixerBlock, InlineFluidMixerBlockEntity> MIXER = WorkshopMachines.register(
        "inline_fluid_mixer",
        InlineFluidMixerBlock::new,
        (type, pos, state) -> new InlineFluidMixerBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    private Blender() {}

    /** Called from {@code FluidExpansion.init()}: loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<InlineFluidMixerBlockEntity> type = MIXER.type().get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(MIXER.stack());
    }
}
