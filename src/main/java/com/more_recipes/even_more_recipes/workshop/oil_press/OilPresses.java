package com.more_recipes.even_more_recipes.workshop.oil_press;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Registration of the Seed Oil Press and the Compressed Seed Oil Press, and their recipe type. */
public final class OilPresses {

    public static final WorkshopRecipeType OIL_PRESSING = WorkshopRecipeType.create("oil_pressing", OilPressingRecipe::new);

    public static final Machine<OilPressBlock, OilPressBlockEntity> PRESS = WorkshopMachines.register("seed_oil_press",
        props -> new OilPressBlock(props, false),
        (type, pos, state) -> new OilPressBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<OilPressBlock, OilPressBlockEntity> COMPRESSED_PRESS = WorkshopMachines.register(
        "compressed_seed_oil_press",
        props -> new OilPressBlock(props, true),
        (type, pos, state) -> new OilPressBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("seed_oil_press", PRESS.block());
        WorkshopMachines.armPoint("compressed_seed_oil_press", COMPRESSED_PRESS.block());
    }

    private OilPresses() {}

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM, 32 for the Compressed press. */
    public static void commonSetup() {
        WorkshopMachines.stress(PRESS.block(), OilPressBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_PRESS.block(), OilPressBlockEntity.STRESS_IMPACT, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, PRESS.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_PRESS.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(PRESS.stack(), COMPRESSED_PRESS.stack());
    }
}
