package com.more_recipes.even_more_recipes.redstone.infuser;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** R4: registration of the Charge Infuser (block, item, block entity type). Its recipe type is {@code RedstoneSynthesis.CHARGE_INFUSING}. */
public final class ChargeInfusers {

    public static final Machine<ChargeInfuserBlock, ChargeInfuserBlockEntity> INFUSER = WorkshopMachines.register("charge_infuser",
        ChargeInfuserBlock::new,
        ChargeInfuserBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_GRAY));

    private ChargeInfusers() {}

    /** Called from the mod constructor: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 32 SU per RPM; Display Source (status / progress). */
    public static void commonSetup() {
        WorkshopMachines.stress(INFUSER.block(), ChargeInfuserBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(INFUSER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    /** Items in from the top and the sides, out from below (see {@link ChargeInfuserBlockEntity#itemHandler(net.minecraft.core.Direction)}). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INFUSER.type().get(), (be, side) -> be.itemHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(INFUSER.stack());
    }
}
