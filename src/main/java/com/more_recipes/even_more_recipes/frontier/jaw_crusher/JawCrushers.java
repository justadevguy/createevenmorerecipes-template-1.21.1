package com.more_recipes.even_more_recipes.frontier.jaw_crusher;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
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
        props -> new JawCrusherBlock(props, false),
        (type, pos, state) -> new JawCrusherBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.STONE));
    public static final Machine<JawCrusherBlock, JawCrusherBlockEntity> COMPRESSED_CRUSHER = WorkshopMachines.register(
        "compressed_jaw_crusher",
        props -> new JawCrusherBlock(props, true),
        (type, pos, state) -> new JawCrusherBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("jaw_crusher", CRUSHER.block());
        WorkshopMachines.armPoint("compressed_jaw_crusher", COMPRESSED_CRUSHER.block());
    }

    private JawCrushers() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 6 SU per RPM, 48 for the Compressed Jaw Crusher; Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(CRUSHER.block(), JawCrusherBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_CRUSHER.block(), JawCrusherBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.add(CRUSHER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_CRUSHER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, CRUSHER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_CRUSHER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CRUSHER.stack(), COMPRESSED_CRUSHER.stack());
    }
}
