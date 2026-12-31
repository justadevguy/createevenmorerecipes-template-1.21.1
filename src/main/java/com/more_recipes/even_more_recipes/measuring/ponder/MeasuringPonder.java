package com.more_recipes.even_more_recipes.measuring.ponder;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.measuring.ponder.scenes.MeasuringScenes;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.resources.ResourceLocation;

/** Ponder of the instruments (a shaft line with a lamp beside it) and wall panels (a casing wall). Client only. */
public final class MeasuringPonder implements PonderPlugin {

    private static final String STRUCTURE = "measuring/instrument";
    private static final String PANEL = "measuring/panel";

    public static void register() {
        PonderIndex.addPlugin(new MeasuringPonder());
    }

    @Override
    public String getModId() {
        return CreateEvenMoreRecipes.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.addStoryBoard(id("tachometer"), STRUCTURE, MeasuringScenes::tachometer, AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.addStoryBoard(id("speed_switch"), STRUCTURE, MeasuringScenes::speedSwitch, AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.addStoryBoard(id("stress_switch"), STRUCTURE, MeasuringScenes::stressSwitch, AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.addStoryBoard(id("load_meter"), STRUCTURE, MeasuringScenes::loadMeter, AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.addStoryBoard(id("power_meter"), STRUCTURE, MeasuringScenes::powerMeter, AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.addStoryBoard(id("overstress_alarm"), STRUCTURE, MeasuringScenes::overstressAlarm,
            AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.addStoryBoard(id("peak_hold_dial"), PANEL, MeasuringScenes::peakHoldDial, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("instrument_panel"), PANEL, MeasuringScenes::instrumentPanel, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("big_digit_display"), PANEL, MeasuringScenes::bigDigitDisplay, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("annunciator"), PANEL, MeasuringScenes::annunciator, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("remote_dial"), PANEL, MeasuringScenes::remoteDial, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("rate_meter"), PANEL, MeasuringScenes::rateMeter, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("item_totalizer"), PANEL, MeasuringScenes::itemTotalizer, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("idle_monitor"), PANEL, MeasuringScenes::idleMonitor, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("jam_detector"), PANEL, MeasuringScenes::jamDetector, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("light_meter"), PANEL, MeasuringScenes::lightMeter, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("altimeter"), PANEL, MeasuringScenes::altimeter, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("rangefinder"), PANEL, MeasuringScenes::rangefinder, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("entity_radar"), PANEL, MeasuringScenes::entityRadar, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("crop_meter"), PANEL, MeasuringScenes::cropMeter, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("tick_meter"), PANEL, MeasuringScenes::tickMeter, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("day_moon_dial"), PANEL, MeasuringScenes::dayMoonDial, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("xp_meter"), PANEL, MeasuringScenes::xpMeter, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("apiary_meter"), PANEL, MeasuringScenes::apiaryMeter, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("compressed_entity_radar"), PANEL, MeasuringScenes::compressedEntityRadar, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("compressed_rangefinder"), PANEL, MeasuringScenes::compressedRangefinder, AllCreatePonderTags.DISPLAY_SOURCES);
        helper.addStoryBoard(id("fluid_totalizer"), PANEL, MeasuringScenes::fluidTotalizer, AllCreatePonderTags.FLUIDS);
        helper.addStoryBoard(id("batching_valve"), PANEL, MeasuringScenes::batchingValve, AllCreatePonderTags.FLUIDS);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}
