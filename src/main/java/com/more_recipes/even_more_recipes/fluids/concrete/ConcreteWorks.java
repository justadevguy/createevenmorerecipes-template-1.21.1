package com.more_recipes.even_more_recipes.fluids.concrete;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;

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

/** Registration of the Concrete Mixer and the Formwork (F4b, C7 and C8) and the recipe type {@code concrete_mixing}. */
public final class ConcreteWorks {

    /** Create's standard processing JSON, in {@code recipe/concrete_mixing/}. */
    public static final WorkshopRecipeType MIXING = WorkshopRecipeType.create("concrete_mixing", ConcreteMixingRecipe::new);

    public static final Machine<ConcreteMixerBlock, ConcreteMixerBlockEntity> MIXER = WorkshopMachines.register("concrete_mixer",
        ConcreteMixerBlock::new, (type, pos, state) -> new ConcreteMixerBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final DeferredBlock<FormworkBlock> FORMWORK = CreateEvenMoreRecipes.BLOCKS.registerBlock("formwork",
        FormworkBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f, 3f)
            .sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<BlockItem> FORMWORK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FORMWORK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FormworkBlockEntity>> FORMWORK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("formwork", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FormworkBlockEntity(ConcreteWorks.FORMWORK_BE.get(), pos, state), FORMWORK.get()).build(null));

    static {
        WorkshopMachines.armPoint("concrete_mixer", MIXER.block());
    }

    private ConcreteWorks() {}

    public static void init() {}

    /** In {@code enqueueWork}: 6 SU per RPM, contraption mixing and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(MIXER.block(), ConcreteMixerBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(MIXER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        MovementBehaviour.REGISTRY.register(MIXER.block().get(), new ConcreteMixerMovementBehaviour());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, MIXER.type().get());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FORMWORK_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FORMWORK_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(MIXER.stack(), FORMWORK_ITEM.toStack());
    }
}
