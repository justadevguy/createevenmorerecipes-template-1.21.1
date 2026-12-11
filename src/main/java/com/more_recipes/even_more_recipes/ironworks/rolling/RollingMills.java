package com.more_recipes.even_more_recipes.ironworks.rolling;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Registration of the Rolling Mill and Compressed Rolling Mill (Iron Works I5) and recipe type {@code rolling}.
 */
public final class RollingMills {

    public static final WorkshopRecipeType ROLLING =
        WorkshopRecipeType.create("rolling", RollingRecipe::new);

    public static final double STRESS_IMPACT = 8.0;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 4);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public static final Machine<RollingMillBlock, RollingMillBlockEntity> ROLLING_MILL =
        WorkshopMachines.register("ingot_rolling_mill",
            props -> new RollingMillBlock(props, false, () -> RollingMills.ROLLING_MILL.type().get()),
            (type, pos, state) -> new RollingMillBlockEntity(type, pos, state, false),
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final Machine<RollingMillBlock, RollingMillBlockEntity> COMPRESSED_ROLLING_MILL =
        WorkshopMachines.register("compressed_ingot_rolling_mill",
            props -> new RollingMillBlock(props, true, () -> RollingMills.COMPRESSED_ROLLING_MILL.type().get()),
            (type, pos, state) -> new RollingMillBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.COLOR_BLACK));

    static {
        WorkshopMachines.armPoint("ingot_rolling_mill", ROLLING_MILL.block());
        WorkshopMachines.armPoint("compressed_ingot_rolling_mill", COMPRESSED_ROLLING_MILL.block());
    }

    private RollingMills() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void commonSetup() {
        WorkshopMachines.stress(ROLLING_MILL.block(), STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_ROLLING_MILL.block(), STRESS_IMPACT, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, ROLLING_MILL.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_ROLLING_MILL.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(ROLLING_MILL.stack(), COMPRESSED_ROLLING_MILL.stack());
    }
}
