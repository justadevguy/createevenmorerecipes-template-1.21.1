package com.more_recipes.even_more_recipes.frontier.sprinkler;

import java.util.List;

import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** FR9: registration of the Irrigation Sprinkler. It has no recipe type: it waters, extinguishes and speeds up crops. */
public final class Sprinklers {

    public static final Machine<IrrigationSprinklerBlock, IrrigationSprinklerBlockEntity> SPRINKLER =
        WorkshopMachines.register("irrigation_sprinkler",
            props -> new IrrigationSprinklerBlock(props, FrontierTier.BASE),
            (type, pos, state) -> new IrrigationSprinklerBlockEntity(type, pos, state, FrontierTier.BASE),
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<IrrigationSprinklerBlock, IrrigationSprinklerBlockEntity> CALLOY_SPRINKLER =
        WorkshopMachines.register("calloy_irrigation_sprinkler",
            props -> new IrrigationSprinklerBlock(props, FrontierTier.CALLOY),
            (type, pos, state) -> new IrrigationSprinklerBlockEntity(type, pos, state, FrontierTier.CALLOY),
            WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final Machine<IrrigationSprinklerBlock, IrrigationSprinklerBlockEntity> COMPRESSED_SPRINKLER =
        WorkshopMachines.register("compressed_irrigation_sprinkler",
            props -> new IrrigationSprinklerBlock(props, FrontierTier.COMPRESSED),
            (type, pos, state) -> new IrrigationSprinklerBlockEntity(type, pos, state, FrontierTier.COMPRESSED),
            WorkshopMachines.properties(MapColor.COLOR_BROWN));

    private Sprinklers() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 2 / 4 / 16 SU per RPM. */
    public static void commonSetup() {
        WorkshopMachines.stress(SPRINKLER.block(), IrrigationSprinklerBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(CALLOY_SPRINKLER.block(), IrrigationSprinklerBlockEntity.STRESS_IMPACT * 2, false);
        WorkshopMachines.stress(COMPRESSED_SPRINKLER.block(), IrrigationSprinklerBlockEntity.STRESS_IMPACT, true);
    }

    /** Fill-only fluid handler (water or Liquid Fertilizer) on every side but the bottom (the shaft). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SPRINKLER.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.fillHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CALLOY_SPRINKLER.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.fillHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_SPRINKLER.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.fillHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SPRINKLER.stack(), CALLOY_SPRINKLER.stack(), COMPRESSED_SPRINKLER.stack());
    }
}
