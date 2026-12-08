package com.more_recipes.even_more_recipes.redstone.still;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Redstone Synthesis R2: the Mercury Still (see {@link MercuryStillBlockEntity}). Its recipe type is
 * {@code RedstoneSynthesis.QUICKSILVER_REFINING}. Tiers (R11) add more {@code Machine}s built with other speed and
 * capacity constructor arguments.
 */
public final class MercuryStills {

    public static final Machine<MercuryStillBlock, MercuryStillBlockEntity> STILL = WorkshopMachines.register("mercury_still",
        props -> new MercuryStillBlock(props, () -> MercuryStills.STILL.type().get()),
        (type, pos, state) -> new MercuryStillBlockEntity(type, pos, state, MercuryStillBlockEntity.SPEED,
            MercuryStillBlockEntity.TANK_CAPACITY),
        WorkshopMachines.properties(MapColor.COLOR_GRAY).lightLevel(state -> state.getValue(MercuryStillBlock.DISTILLING) ? 7 : 0));

    private MercuryStills() {}

    /** Called from the mod constructor: loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STILL.type().get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(STILL.stack());
    }
}
