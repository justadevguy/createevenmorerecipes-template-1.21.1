package com.more_recipes.even_more_recipes.kinetic.ponder;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Kinetic Tier" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them
 * as plain string literals), and our items added to Create's own tags where they belong.
 */
public final class KineticPonderTags {

    public static final ResourceLocation KINETIC = KineticPonder.id("kinetic");

    private KineticPonderTags() {}

    /** Every item with a Kinetic tier scene: add new ones here as well as in {@link KineticPonderScenes}. */
    public static final String[] KINETIC_ITEMS = {
        "combustion_engine", "compressed_combustion_engine", "treadwheel", "steel_sail",
        "ratio_gearbox", "kinetic_governor", "overload_breaker",
        "flywheel_accumulator", "compressed_flywheel_accumulator", "clockwork_spring",
        "lubricator", "kinetic_monitor", "friction_heater",
        "steel_mechanical_bearing", "steel_drill", "steel_harvester", "steel_plough",
        "steel_mechanical_piston", "sticky_steel_mechanical_piston", "steel_rope_pulley", "steel_gantry_carriage",
        "steel_saw", "kinetic_transmitter", "kinetic_receiver", "kinetic_goggles",
        "steel_casing", "steel_encased_shaft", "steel_encased_cogwheel", "steel_encased_large_cogwheel",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(KINETIC)
            .addToIndex()
            .item(KineticTier.KINETIC_MECHANISM.get(), true, false)
            .title("Kinetic Tier")
            .description("Steel-clad power-grid machines which generate, store, regulate and measure Rotational Force")
            .register();

        var kinetic = helper.addToTag(KINETIC);
        for (String item : KINETIC_ITEMS)
            kinetic.add(KineticPonder.id(item));

        // Create's own tags: the Kinetic tier shows up in the same lists as the blocks it extends.
        helper.addToTag(AllCreatePonderTags.KINETIC_SOURCES)
            .add(KineticPonder.id("combustion_engine"))
            .add(KineticPonder.id("compressed_combustion_engine"))
            .add(KineticPonder.id("treadwheel"))
            .add(KineticPonder.id("flywheel_accumulator"))
            .add(KineticPonder.id("compressed_flywheel_accumulator"))
            .add(KineticPonder.id("clockwork_spring"));

        helper.addToTag(AllCreatePonderTags.KINETIC_RELAYS)
            .add(KineticPonder.id("ratio_gearbox"))
            .add(KineticPonder.id("kinetic_governor"))
            .add(KineticPonder.id("overload_breaker"))
            .add(KineticPonder.id("kinetic_transmitter"))
            .add(KineticPonder.id("kinetic_receiver"))
            .add(KineticPonder.id("steel_encased_shaft"))
            .add(KineticPonder.id("steel_encased_cogwheel"))
            .add(KineticPonder.id("steel_encased_large_cogwheel"));

        helper.addToTag(AllCreatePonderTags.KINETIC_APPLIANCES)
            .add(KineticPonder.id("friction_heater"))
            .add(KineticPonder.id("lubricator"))
            .add(KineticPonder.id("steel_drill"))
            .add(KineticPonder.id("steel_mechanical_bearing"));

        helper.addToTag(AllCreatePonderTags.MOVEMENT_ANCHOR)
            .add(KineticPonder.id("steel_mechanical_bearing"))
            .add(KineticPonder.id("steel_mechanical_piston"))
            .add(KineticPonder.id("sticky_steel_mechanical_piston"))
            .add(KineticPonder.id("steel_rope_pulley"))
            .add(KineticPonder.id("steel_gantry_carriage"));

        helper.addToTag(AllCreatePonderTags.CONTRAPTION_ACTOR)
            .add(KineticPonder.id("steel_drill"))
            .add(KineticPonder.id("steel_harvester"))
            .add(KineticPonder.id("steel_plough"))
            .add(KineticPonder.id("steel_saw"))
            .add(KineticPonder.id("steel_mechanical_bearing"));

        helper.addToTag(AllCreatePonderTags.SAILS)
            .add(KineticPonder.id("steel_sail"));

        helper.addToTag(AllCreatePonderTags.DISPLAY_SOURCES)
            .add(KineticPonder.id("kinetic_monitor"));

        helper.addToTag(AllCreatePonderTags.DECORATION)
            .add(KineticPonder.id("steel_casing"));

        com.more_recipes.even_more_recipes.industry.ponder.IndustryPonderTags.register(helper);
        com.more_recipes.even_more_recipes.workshop.ponder.WorkshopPonderTags.register(helper);
        com.more_recipes.even_more_recipes.fabrication.ponder.FabricationPonderTags.register(helper);
        com.more_recipes.even_more_recipes.tacz.armory.ponder.ArmoryPonderTags.register(helper);
        com.more_recipes.even_more_recipes.hardware.ponder.HardwarePonderTags.register(helper);
        com.more_recipes.even_more_recipes.bitsbobs.ponder.BitsBobsPonderTags.register(helper);
        com.more_recipes.even_more_recipes.components.ponder.ComponentsPonderTags.register(helper);
        com.more_recipes.even_more_recipes.indlog.ponder.IndLogPonderTags.register(helper);
        com.more_recipes.even_more_recipes.foundry.ponder.FoundryPonderTags.register(helper);
        com.more_recipes.even_more_recipes.frontier.ponder.FrontierPonderTags.register(helper);
        com.more_recipes.even_more_recipes.infrastructure.ponder.InfrastructurePonderTags.register(helper);
        com.more_recipes.even_more_recipes.lubrication.ponder.LubricationPonderTags.register(helper);
        com.more_recipes.even_more_recipes.maintenance.ponder.MaintenancePonderTags.register(helper);
        com.more_recipes.even_more_recipes.extension.ponder.ExtensionPonderTags.register(helper);
        com.more_recipes.even_more_recipes.nature.ponder.NaturePonderTags.register(helper);
        com.more_recipes.even_more_recipes.deepfreeze.ponder.DeepFreezePonderTags.register(helper);
        com.more_recipes.even_more_recipes.fluids2.ponder.BreweryPonderTags.register(helper);
        com.more_recipes.even_more_recipes.fluids2.ponder.ChemistryPonderTags.register(helper);
        com.more_recipes.even_more_recipes.fluids2.ponder.AgroPonderTags.register(helper);
        com.more_recipes.even_more_recipes.redstone.ponder.RedstonePonderTags.register(helper);
        com.more_recipes.even_more_recipes.millworks.ponder.MillworksPonderTags.register(helper);
        com.more_recipes.even_more_recipes.fluidindustry.ponder.FluidIndustryPonderTags.register(helper);
        // The Quartz update's growth scenes (same plugin)
        com.more_recipes.even_more_recipes.quartz.ponder.QuartzPonderTags.register(helper);
        // The Quartz update's device scenes (same plugin)
        com.more_recipes.even_more_recipes.quartz.ponder.QuartzDevicePonderTags.register(helper);
        // The Fluid Expansion update's scenes (same plugin)
        com.more_recipes.even_more_recipes.fluids.ponder.FluidPonderTags.register(helper);
        // The Fluid Expansion's chemistry scenes (same plugin)
        com.more_recipes.even_more_recipes.fluids.ponder.ChemPonderTags.register(helper);
        com.more_recipes.even_more_recipes.fluids.ponder.OilWorksPonderTags.register(helper);
        com.more_recipes.even_more_recipes.revolution.ponder.RevolutionPonderTags.register(helper);
        // The Fluid Expansion III update's scenes (same plugin)
        com.more_recipes.even_more_recipes.fluids3.ponder.Fluids3PonderTags.register(helper);
        // The Fluid Expansion IV update's tag (same plugin)
        com.more_recipes.even_more_recipes.fluids4.ponder.Fluids4PonderTags.register(helper);
        // The Overhead Trolley update's tag (same plugin)
        com.more_recipes.even_more_recipes.trolley.ponder.TrolleyPonderTags.register(helper);
        // The Culinary update's tag (same plugin)
        com.more_recipes.even_more_recipes.culinary.ponder.CulinaryPonderTags.register(helper);
        // The Postal update's tag (same plugin)
        com.more_recipes.even_more_recipes.postal.ponder.PostalPonderTags.register(helper);
        // The Logistics Extensions update's tag (same plugin)
        com.more_recipes.even_more_recipes.logext.ponder.LogExtPonderTags.register(helper);
        // The Frontier + Workshop expansion's tag (same plugin)
        com.more_recipes.even_more_recipes.frontier2.ponder.Frontier2PonderTags.register(helper);
        // The Gemworks update's tag (same plugin)
        com.more_recipes.even_more_recipes.gemworks.ponder.GemworksPonderTags.register(helper);
        com.more_recipes.even_more_recipes.trades.ponder.TradesPonderTags.register(helper);
        com.more_recipes.even_more_recipes.pyro.ponder.PyroPonderTags.register(helper);
    }
}
