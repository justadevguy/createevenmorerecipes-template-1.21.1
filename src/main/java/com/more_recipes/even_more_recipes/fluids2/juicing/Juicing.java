package com.more_recipes.even_more_recipes.fluids2.juicing;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Registration of the Juice Press and the Compressed Juice Press (Workshop base) and their recipe type {@code juicing}. */
public final class Juicing {

    public static final WorkshopRecipeType JUICING = WorkshopRecipeType.create("juicing", JuicingRecipe::new);

    public static final Machine<JuicePressBlock, JuicePressBlockEntity> PRESS = WorkshopMachines.register("juice_press",
        props -> new JuicePressBlock(props, false),
        (type, pos, state) -> new JuicePressBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_RED));
    public static final Machine<JuicePressBlock, JuicePressBlockEntity> COMPRESSED_PRESS = WorkshopMachines.register(
        "compressed_juice_press",
        props -> new JuicePressBlock(props, true),
        (type, pos, state) -> new JuicePressBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("juice_press", PRESS.block());
        WorkshopMachines.armPoint("compressed_juice_press", COMPRESSED_PRESS.block());
    }

    private Juicing() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM (32 for the Compressed press) and the Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(PRESS.block(), JuicePressBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_PRESS.block(), JuicePressBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.add(PRESS.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_PRESS.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, PRESS.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_PRESS.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(PRESS.stack(), COMPRESSED_PRESS.stack());
    }
}
