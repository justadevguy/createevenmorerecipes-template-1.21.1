package com.more_recipes.even_more_recipes.redstone.retort;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Registration of the Cinnabar Retort (R1 of the Redstone Synthesis update, see {@link CinnabarRetortBlockEntity}).
 * Hooked into {@code CreateEvenMoreRecipes} (init, capabilities, creative tab). Later tiers (R11) register their own
 * machines with other {@code speed} / {@code batch} constructor arguments.
 */
public final class CinnabarRetorts {

    /** Work speed multiplier and cycles per run of the base retort. */
    public static final float BASE_SPEED = 1.0f;
    public static final int BASE_BATCH = 1;

    public static final Machine<CinnabarRetortBlock, CinnabarRetortBlockEntity> RETORT =
        WorkshopMachines.register("cinnabar_retort", CinnabarRetortBlock::new,
            (type, pos, state) -> new CinnabarRetortBlockEntity(type, pos, state, BASE_SPEED, BASE_BATCH),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 9f).sound(SoundType.NETHERITE_BLOCK)
                .noOcclusion().lightLevel(state -> state.getValue(CinnabarRetortBlock.LIT) ? 12 : 0));

    private CinnabarRetorts() {}

    /** Called from the mod constructor: loading the class registers the block, item and block entity. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RETORT.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RETORT.type().get(), (be, side) -> be.itemHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(RETORT.stack());
    }
}
