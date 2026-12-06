package com.more_recipes.even_more_recipes.fabrication.caster;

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

/**
 * Registration of the Die Caster (Fabrication, Blazesteel tier) and its recipe type {@code die_casting}: a casting
 * machine on an Ultra-heated Extreme Blaze Burner that turns molten metal and a few items into boilerplate parts at up
 * to 2.5x. Hooked into {@code Fabrication} with one line per method.
 */
public final class DieCasters {

    public static final WorkshopRecipeType DIE_CASTING = WorkshopRecipeType.create("die_casting", CastingRecipe::new);

    public static final Machine<DieCasterBlock, DieCasterBlockEntity> DIE_CASTER = WorkshopMachines.register(
        "die_caster",
        DieCasterBlock::new,
        (type, pos, state) -> new DieCasterBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_RED));

    static {
        WorkshopMachines.armPoint("die_caster", DIE_CASTER.block());
    }

    private DieCasters() {}

    /** Called from {@code Fabrication.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 16 SU per RPM and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(DIE_CASTER.block(), DieCasterBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(DIE_CASTER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, DIE_CASTER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(DIE_CASTER.stack());
    }
}
