package com.more_recipes.even_more_recipes.fabrication;

import com.more_recipes.even_more_recipes.fabrication.caster.DieCasters;
import com.more_recipes.even_more_recipes.fabrication.extruder.Extruders;
import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPressDisplaySource;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The Fabrication machines' Display Sources, registered on {@link Fabrication#DISPLAY_SOURCES}:
 * {@code stamping_press} (the Stamping Press, and the Parallel / Routed ones through {@link #bindStampingPress}) and
 * {@code fabrication_machine} (Extruder, Sand Caster, Gear Hobber, Die Caster). Lang {@code createevenmorerecipes.display_source.<id>.*}.
 */
public final class FabricationDisplaySources {

    public static final DeferredHolder<DisplaySource, StampingPressDisplaySource> STAMPING_PRESS =
        Fabrication.DISPLAY_SOURCES.register("stamping_press", StampingPressDisplaySource::new);
    public static final DeferredHolder<DisplaySource, FabricationMachineDisplaySource> MACHINE =
        Fabrication.DISPLAY_SOURCES.register("fabrication_machine", FabricationMachineDisplaySource::new);

    private FabricationDisplaySources() {}

    /** Called from {@code Fabrication.init()}: loading the class registers the sources. */
    public static void init() {}

    /** Binds a stamping press block (plain, Parallel or Routed) to the Stamping Press source. */
    public static void bindStampingPress(Block block) {
        DisplaySource.BY_BLOCK.add(block, STAMPING_PRESS.get());
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        bindStampingPress(StampingPresses.STAMPING_PRESS.get());
        bindStampingPress(com.more_recipes.even_more_recipes.fabrication.stamping.StampingTiers.PARALLEL_STAMPING_PRESS.get());
        bindStampingPress(com.more_recipes.even_more_recipes.fabrication.stamping.StampingTiers.ROUTED_STAMPING_PRESS.get());
        DisplaySource.BY_BLOCK.add(Extruders.EXTRUDER.block().get(), MACHINE.get());
        DisplaySource.BY_BLOCK.add(GearHobbers.HOBBER.block().get(), MACHINE.get());
        DisplaySource.BY_BLOCK.add(DieCasters.DIE_CASTER.block().get(), MACHINE.get());
        DisplaySource.BY_BLOCK.add(com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasters.SAND_CASTER.block().get(), MACHINE.get());
    }
}
