package com.more_recipes.even_more_recipes.quartz.frost;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.chiller.ChillerBlock;
import com.more_recipes.even_more_recipes.industry.chiller.ChillerBlockEntity;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Quartz update, Frost (Q6): the Compressed Cryo Chiller. It reuses the Cryo Chiller's block entity class under its own
 * type with the Compressed flag (2x speed, 8x stress, 8x tanks, 18 outputs, 2 upgrade slots, 16 runs per cycle) and the
 * Chiller's {@code chilling} recipes.
 */
public final class FrostMachines {

    public static final Machine<ChillerBlock, ChillerBlockEntity> COMPRESSED_CHILLER = WorkshopMachines.register(
        "compressed_cryo_chiller",
        props -> new ChillerBlock(props, true),
        (type, pos, state) -> new ChillerBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.ICE));

    static {
        WorkshopMachines.armPoint("compressed_cryo_chiller", COMPRESSED_CHILLER.block());
    }

    private FrostMachines() {}

    /** Called from the mod constructor: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM x8 and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(COMPRESSED_CHILLER.block(), ChillerBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.add(COMPRESSED_CHILLER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_CHILLER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(COMPRESSED_CHILLER.stack());
    }
}
