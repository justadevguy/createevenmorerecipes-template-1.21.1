package com.more_recipes.even_more_recipes.kinetic.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.kinetic.ponder.scenes.ActorScenes;
import com.more_recipes.even_more_recipes.kinetic.ponder.scenes.GridScenes;
import com.more_recipes.even_more_recipes.kinetic.ponder.scenes.MoverScenes;
import com.more_recipes.even_more_recipes.kinetic.ponder.scenes.PowerScenes;
import com.more_recipes.even_more_recipes.kinetic.ponder.scenes.StorageScenes;
import com.more_recipes.even_more_recipes.kinetic.ponder.scenes.TransmissionScenes;
import com.more_recipes.even_more_recipes.kinetic.ponder.scenes.WirelessScenes;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers every Kinetic tier scene on the registry id of the item it explains (hold W over the item to open it).
 * <p>
 * To add a scene:
 * <ol>
 * <li>Write a function in {@code tools/gen_ponder_structures.py}, add it to {@code STRUCTURES}, and run the script:
 * it writes {@code assets/createevenmorerecipes/ponder/<name>.nbt}.</li>
 * <li>Write the scene as a method in {@code scenes/} (or a new class there): {@code scene.title("scene_id", "Title")}
 * first, then the instructions. Put every message in a literal {@code .text("...")} call inside the method itself.</li>
 * <li>Register it below, with {@code forComponents(...)} for several items sharing a scene, and add the item id to
 * {@link KineticPonderTags#KINETIC_ITEMS} (and to a Create tag there, if it fits).</li>
 * <li>Run {@code python3 tools/gen_ponder_lang.py} to regenerate the lang block.</li>
 * </ol>
 */
public final class KineticPonderScenes {

    private KineticPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tier = KineticPonderTags.KINETIC;

        // Generators
        helper.forComponents(id("combustion_engine"), id("compressed_combustion_engine"))
            .addStoryBoard("combustion_engine", PowerScenes::combustionEngine, AllCreatePonderTags.KINETIC_SOURCES, tier);
        helper.addStoryBoard(id("treadwheel"), "treadwheel", PowerScenes::treadwheel,
            AllCreatePonderTags.KINETIC_SOURCES, tier);
        helper.addStoryBoard(id("steel_sail"), "steel_sails", PowerScenes::steelSails, AllCreatePonderTags.SAILS, tier);

        // Transmission
        helper.addStoryBoard(id("ratio_gearbox"), "ratio_gearbox", TransmissionScenes::ratioGearbox,
            AllCreatePonderTags.KINETIC_RELAYS, tier);
        helper.addStoryBoard(id("kinetic_governor"), "kinetic_governor", TransmissionScenes::kineticGovernor,
            AllCreatePonderTags.KINETIC_RELAYS, tier);
        helper.addStoryBoard(id("overload_breaker"), "overload_breaker", TransmissionScenes::overloadBreaker,
            AllCreatePonderTags.KINETIC_RELAYS, tier);

        // Stress storage
        helper.forComponents(id("flywheel_accumulator"), id("compressed_flywheel_accumulator"))
            .addStoryBoard("flywheel_accumulator", StorageScenes::flywheelAccumulator,
                AllCreatePonderTags.KINETIC_SOURCES, tier);
        helper.addStoryBoard(id("clockwork_spring"), "clockwork_spring", StorageScenes::clockworkSpring,
            AllCreatePonderTags.KINETIC_SOURCES, tier);

        // Network tools and heat
        helper.addStoryBoard(id("lubricator"), "lubricator", GridScenes::lubricator, tier);
        helper.addStoryBoard(id("kinetic_monitor"), "kinetic_monitor", GridScenes::kineticMonitor,
            AllCreatePonderTags.DISPLAY_SOURCES, tier);
        helper.addStoryBoard(id("kinetic_goggles"), "kinetic_goggles", GridScenes::kineticGoggles, tier);
        helper.addStoryBoard(id("friction_heater"), "friction_heater", GridScenes::frictionHeater,
            AllCreatePonderTags.KINETIC_APPLIANCES, tier);

        // Movement
        helper.addStoryBoard(id("steel_mechanical_bearing"), "steel_bearing", ActorScenes::steelBearing,
            AllCreatePonderTags.MOVEMENT_ANCHOR, tier);
        helper.addStoryBoard(id("steel_drill"), "steel_drill", ActorScenes::steelDrill,
            AllCreatePonderTags.CONTRAPTION_ACTOR, tier);
        helper.addStoryBoard(id("steel_harvester"), "steel_harvester", ActorScenes::steelHarvester,
            AllCreatePonderTags.CONTRAPTION_ACTOR, tier);
        helper.addStoryBoard(id("steel_plough"), "steel_plough", ActorScenes::steelPlough,
            AllCreatePonderTags.CONTRAPTION_ACTOR, tier);

        helper.forComponents(id("steel_mechanical_piston"), id("sticky_steel_mechanical_piston"))
            .addStoryBoard("steel_piston", MoverScenes::steelPiston, AllCreatePonderTags.MOVEMENT_ANCHOR, tier);
        helper.addStoryBoard(id("steel_rope_pulley"), "steel_rope_pulley", MoverScenes::steelPulley,
            AllCreatePonderTags.MOVEMENT_ANCHOR, tier);
        helper.addStoryBoard(id("steel_gantry_carriage"), "steel_gantry", MoverScenes::steelGantry,
            AllCreatePonderTags.MOVEMENT_ANCHOR, tier);
        helper.addStoryBoard(id("steel_saw"), "steel_saw", ActorScenes::steelSaw,
            AllCreatePonderTags.CONTRAPTION_ACTOR, tier);

        // Wireless rotation
        helper.forComponents(id("kinetic_transmitter"), id("kinetic_receiver"))
            .addStoryBoard("kinetic_wireless", WirelessScenes::wireless, AllCreatePonderTags.KINETIC_RELAYS, tier);

        // Casing
        helper.forComponents(id("steel_casing"), id("steel_encased_shaft"), id("steel_encased_cogwheel"),
                id("steel_encased_large_cogwheel"))
            .addStoryBoard("steel_casing", ActorScenes::steelCasing, tier);

        // The Industry update's scenes (same plugin)
        com.more_recipes.even_more_recipes.industry.ponder.IndustryPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.industry2.ponder.Industry2PonderScenes.register(helper);
        // The Workshop update's scenes (same plugin)
        com.more_recipes.even_more_recipes.workshop.ponder.WorkshopPonderScenes.register(helper);
        // The Fabrication update's scenes (same plugin)
        com.more_recipes.even_more_recipes.fabrication.ponder.FabricationPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.tacz.armory.ponder.ArmoryPonderScenes.register(helper);
        // The Hardware update's scenes (same plugin)
        com.more_recipes.even_more_recipes.hardware.ponder.HardwarePonderScenes.register(helper);
        // The Bits & Bobs update's scenes (same plugin)
        com.more_recipes.even_more_recipes.bitsbobs.ponder.BitsBobsPonderScenes.register(helper);
        // The Small Items update's scenes (same plugin)
        com.more_recipes.even_more_recipes.components.ponder.ComponentsPonderScenes.register(helper);
        // The Industrial Logistics update's scenes (same plugin)
        com.more_recipes.even_more_recipes.indlog.ponder.IndLogPonderScenes.register(helper);
        // The Foundry update's scenes (same plugin)
        com.more_recipes.even_more_recipes.foundry.ponder.FoundryPonderScenes.register(helper);
        // The Frontier update's scenes (same plugin)
        com.more_recipes.even_more_recipes.frontier.ponder.FrontierPonderScenes.register(helper);
        // The Infrastructure update's scenes (same plugin)
        com.more_recipes.even_more_recipes.infrastructure.ponder.InfrastructurePonderScenes.register(helper);
        // The Smart Mechanical Pump's scenes (same plugin)
        com.more_recipes.even_more_recipes.smart_pump.ponder.SmartPumpPonderScenes.register(helper);
        // Industry III's scenes (same plugin)
        com.more_recipes.even_more_recipes.industry3.ponder.Industry3PonderScenes.register(helper);
        // The Grand Multiblocks' scenes (same plugin)
        com.more_recipes.even_more_recipes.multiblocks.ponder.GrandPonderScenes.register(helper);
        // The Transportation and Storage update's scenes (same plugin)
        com.more_recipes.even_more_recipes.transport.ponder.TransportPonderScenes.register(helper);
        // Industry IV's scenes (same plugin)
        com.more_recipes.even_more_recipes.industry4.ponder.Industry4PonderScenes.register(helper);
        com.more_recipes.even_more_recipes.fortified.ponder.FortifiedPonderScenes.register(helper);
        // The Lubrication update's scenes (same plugin)
        com.more_recipes.even_more_recipes.lubrication.ponder.LubricationPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.maintenance.ponder.MaintenancePonderScenes.register(helper);
        com.more_recipes.even_more_recipes.extension.ponder.ExtensionPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.nature.ponder.NaturePonderScenes.register(helper);
        com.more_recipes.even_more_recipes.deepfreeze.ponder.DeepFreezePonderScenes.register(helper);
        com.more_recipes.even_more_recipes.fluids2.ponder.BreweryPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.fluids2.ponder.ChemistryPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.fluids2.ponder.AgroPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.redstone.ponder.RedstonePonderScenes.register(helper);
        // The Millworks update's scenes (same plugin)
        com.more_recipes.even_more_recipes.millworks.ponder.MillworksPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.fluidindustry.ponder.scenes.PlumbingScenes.register(helper);
        com.more_recipes.even_more_recipes.fluidindustry.ponder.scenes.HeatLoopScenes.register(helper);
        // The Quartz update's growth scenes (same plugin)
        com.more_recipes.even_more_recipes.quartz.ponder.QuartzPonderScenes.register(helper);
        // The Quartz update's device scenes (same plugin)
        com.more_recipes.even_more_recipes.quartz.ponder.QuartzDevicePonderScenes.register(helper);
        // The Fluid Expansion update's scenes (same plugin)
        com.more_recipes.even_more_recipes.fluids.ponder.FluidPonderScenes.register(helper);
        // The Fluid Expansion's chemistry scenes (same plugin)
        com.more_recipes.even_more_recipes.fluids.ponder.ChemPonderScenes.register(helper);
        // The Industrial Revolution update's scenes (same plugin)
        com.more_recipes.even_more_recipes.revolution.ponder.RevolutionPonderScenes.register(helper);
        // The Fluid Expansion III update's scenes (same plugin)
        com.more_recipes.even_more_recipes.fluids3.ponder.Fluids3PonderScenes.register(helper);
        // The Fluid Expansion IV update's scenes (same plugin)
        com.more_recipes.even_more_recipes.fluids4.ponder.Fluids4PonderScenes.register(helper);
        // The Overhead Trolley update's scenes (same plugin)
        com.more_recipes.even_more_recipes.trolley.ponder.TrolleyPonderScenes.register(helper);
        // The Culinary update's scenes (same plugin)
        com.more_recipes.even_more_recipes.culinary.ponder.CulinaryPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.postal.ponder.PostalPonderScenes.register(helper);
        // The Frontier + Workshop expansion's scenes (same plugin)
        com.more_recipes.even_more_recipes.frontier2.ponder.Frontier2PonderScenes.register(helper);
        // The Logistics Extensions update's scenes (same plugin)
        com.more_recipes.even_more_recipes.logext.ponder.LogExtPonderScenes.register(helper);
        // The Gemworks update's scenes (same plugin)
        com.more_recipes.even_more_recipes.gemworks.ponder.GemworksPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.trades.ponder.TradesPonderScenes.register(helper);
        com.more_recipes.even_more_recipes.pyro.ponder.PyroPonderScenes.register(helper);
    }
}
