package com.more_recipes.even_more_recipes.frontier.jaw_crusher;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** FR2: registration of the Jaw Crusher and the Compressed Jaw Crusher, and their recipe type. */
public final class JawCrushers {

    public static final WorkshopRecipeType JAW_CRUSHING = WorkshopRecipeType.create("jaw_crushing", JawCrushingRecipe::new);

    public static final Machine<JawCrusherBlock, JawCrusherBlockEntity> CRUSHER = WorkshopMachines.register("jaw_crusher",
        props -> new JawCrusherBlock(props, FrontierTier.BASE),
        (type, pos, state) -> new JawCrusherBlockEntity(type, pos, state, FrontierTier.BASE),
        WorkshopMachines.properties(MapColor.STONE));
    public static final Machine<JawCrusherBlock, JawCrusherBlockEntity> CALLOY_CRUSHER = WorkshopMachines.register(
        "calloy_jaw_crusher",
        props -> new JawCrusherBlock(props, FrontierTier.CALLOY),
        (type, pos, state) -> new JawCrusherBlockEntity(type, pos, state, FrontierTier.CALLOY),
        WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final Machine<JawCrusherBlock, JawCrusherBlockEntity> COMPRESSED_CRUSHER = WorkshopMachines.register(
        "compressed_jaw_crusher",
        props -> new JawCrusherBlock(props, FrontierTier.COMPRESSED),
        (type, pos, state) -> new JawCrusherBlockEntity(type, pos, state, FrontierTier.COMPRESSED),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("jaw_crusher", CRUSHER.block());
        WorkshopMachines.armPoint("calloy_jaw_crusher", CALLOY_CRUSHER.block());
        WorkshopMachines.armPoint("compressed_jaw_crusher", COMPRESSED_CRUSHER.block());
    }

    private JawCrushers() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 6 SU per RPM, 48 for the Compressed Jaw Crusher; Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(CRUSHER.block(), JawCrusherBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(CALLOY_CRUSHER.block(), JawCrusherBlockEntity.STRESS_IMPACT * 2, false);
        WorkshopMachines.stress(COMPRESSED_CRUSHER.block(), JawCrusherBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.add(CRUSHER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(CALLOY_CRUSHER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_CRUSHER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, CRUSHER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, CALLOY_CRUSHER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_CRUSHER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CRUSHER.stack(), CALLOY_CRUSHER.stack(), COMPRESSED_CRUSHER.stack());
    }
}
