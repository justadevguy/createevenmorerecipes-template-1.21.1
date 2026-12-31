package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.crude.CrudeWorks;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.jei.fluids.SteelAJEI;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import com.more_recipes.even_more_recipes.compat.jei.fluids.CastIronBJEI;
import com.more_recipes.even_more_recipes.compat.jei.fluids.SteelBJEI;
import com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeBJEI;

/** JEI info pages of the Fluid Expansion: one per fluid, on its bucket (gases: on the fluid itself). */
final class FluidExpansionJEI {
    private static final String KEY = "createevenmorerecipes.info.fluids.";

    private FluidExpansionJEI() {}

    /** Categories of the stage classes under {@code compat/jei/fluids/}. */
    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        com.more_recipes.even_more_recipes.compat.jei.fluids.CastIronAJEI.addCategories(categories);
        SteelAJEI.addCategories(categories);
        CastIronBJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeCJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeAJEI.addCategories(categories);
        SteelBJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.fluids.GasworksJEI.addCategories(categories);
        BronzeBJEI.addCategories(categories); // F3b
        com.more_recipes.even_more_recipes.compat.jei.fluids.GasJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.fluids.FluidUsesJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.oilworks.OilWorksJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.fluids2.FluidExpansion2JEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.fluids3.FluidExpansion3JEI.addCategories(categories);
    }

    static void register(IRecipeRegistration registration) {
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            Component text = Component.translatable(KEY + fluid.id());
            if (fluid.bucket() != null)
                registration.addItemStackInfo(fluid.bucket().toStack(), text);
            else
                registration.addIngredientInfo(new FluidStack(fluid.source().get(), 1000), NeoForgeTypes.FLUID_STACK, text);
        }
        // F2 Oil deposits
        info(registration, CrudeWorks.PUMPJACK_MACHINE.stack(), "pumpjack");
        info(registration, CrudeWorks.STEEL_PUMPJACK_MACHINE.stack(), "steel_pumpjack");
        info(registration, CrudeWorks.SURVEYOR.stack(), "seismic_surveyor");
        info(registration, CrudeWorks.WELLHEAD_MACHINE.stack(), "wellhead");
        info(registration, CrudeWorks.MUD_PUMP.stack(), "mud_pump");
        info(registration, new ItemStack(com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.CORE_SAMPLER.get()), "core_sampler");
        info(registration, com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.ROTARY_TABLE.stack(), "rotary_table");
        info(registration, new ItemStack(com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.DERRICK_MAST.get()), "rotary_table");
        info(registration, new ItemStack(com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.WELL_CASING.get()), "well_casing");
        info(registration, new ItemStack(com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.BLOWOUT_PREVENTER.get()), "blowout_preventer");
        info(registration, new ItemStack(com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.CAPPING_STACK.get()), "capping_stack");
        info(registration, new ItemStack(com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.PERFORATING_GUN.get()), "perforating_gun");
        info(registration, com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.CHOKE.stack(), "production_choke");
        info(registration, com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.LOGGER.stack(), "well_logger");
        info(registration, com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.SHAKER.stack(), "shale_shaker");
        info(registration, com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.COMPRESSED_SHAKER.stack(), "shale_shaker");
        info(registration, com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.SEPARATOR.stack(), "three_phase_separator");
        info(registration, com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.COMPRESSED_SEPARATOR.stack(), "three_phase_separator");
        info(registration, com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.TREATER.stack(), "produced_water_treater");
        info(registration, com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.COMPRESSED_TREATER.stack(), "produced_water_treater");
        info(registration, com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.INJECTION_WELL.stack(), "injection_well");
        info(registration, com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.GAS_LIFT_VALVE.stack(), "gas_lift_valve");
        info(registration, com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.HYDROCRACKER.stack(), "hydrocracker");
        info(registration, com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.COMPRESSED_HYDROCRACKER.stack(), "hydrocracker");
        info(registration, com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.VISBREAKER.stack(), "visbreaker");
        info(registration, com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.COMPRESSED_VISBREAKER.stack(), "visbreaker");
        info(registration, com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.DEASPHALTER.stack(), "propane_deasphalter");
        info(registration, com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.COMPRESSED_DEASPHALTER.stack(), "propane_deasphalter");
        info(registration, com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.OXIDISER.stack(), "bitumen_oxidiser");
        info(registration, com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.COMPRESSED_OXIDISER.stack(), "bitumen_oxidiser");
        info(registration, com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.ASPHALTENE.toStack(), "asphaltene");
        info(registration, com.more_recipes.even_more_recipes.fluids.tar.TarWorks.STILL.stack(), "tar_still");
        info(registration, com.more_recipes.even_more_recipes.fluids.tar.TarWorks.COMPRESSED_STILL.stack(), "tar_still");
        info(registration, com.more_recipes.even_more_recipes.fluids.tar.TarWorks.CYLINDER.stack(), "pressure_treating_cylinder");
        info(registration, com.more_recipes.even_more_recipes.fluids.tar.TarWorks.COMPRESSED_CYLINDER.stack(), "pressure_treating_cylinder");
        info(registration, com.more_recipes.even_more_recipes.fluids.tar.TarWorks.TAR_PIT_ITEM.toStack(), "tar_pit");
        info(registration, com.more_recipes.even_more_recipes.fluids.tar.TarWorks.NAPHTHALENE.toStack(), "naphthalene");
        info(registration, com.more_recipes.even_more_recipes.fluids.tar.TarWorks.COAL_TAR_PITCH.toStack(), "coal_tar_pitch");
        info(registration, com.more_recipes.even_more_recipes.fluids.tar.TarWorks.MOTHBALLS.toStack(), "mothballs");
        info(registration, com.more_recipes.even_more_recipes.fluids.tar.TarWorks.OAKUM.toStack(), "oakum");
        info(registration, com.more_recipes.even_more_recipes.fluids.tar.TarWorks.TAR_COATING.toStack(), "tar_coating");
        info(registration, com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.DEWAXER.stack(), "dewaxing_unit");
        info(registration, com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.COMPRESSED_DEWAXER.stack(), "dewaxing_unit");
        info(registration, com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.BATCH_PLANT.stack(), "asphalt_batch_plant");
        info(registration, com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.COMPRESSED_BATCH_PLANT.stack(), "asphalt_batch_plant");
        info(registration, com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.SLACK_WAX.toStack(), "slack_wax");
        info(registration, com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.PETROLEUM_JELLY.toStack(), "petroleum_jelly");
        info(registration, com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.WAXED_PAPER.toStack(), "waxed_paper");
        info(registration, com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.GRADED_AGGREGATE.toStack(), "graded_aggregate");
        info(registration, com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.DETERGENT.toStack(), "detergent");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.BANBURY.stack(), "banbury_mixer");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.COMPRESSED_BANBURY.stack(), "banbury_mixer");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.CALENDER.stack(), "calender");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.COMPRESSED_CALENDER.stack(), "calender");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.TYRE_PRESS.stack(), "tyre_press");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.COMPRESSED_TYRE_PRESS.stack(), "tyre_press");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.SHREDDER.stack(), "tyre_shredder");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.COMPRESSED_SHREDDER.stack(), "tyre_shredder");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.CRUMB_RUBBER.toStack(), "crumb_rubber");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.RUBBER_COMPOUND.toStack(), "rubber_compound");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.RUBBERISED_FABRIC.toStack(), "rubberised_fabric");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.TYRE_CORD.toStack(), "tyre_cord");
        info(registration, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.WADERS.toStack(), "waders");
        info(registration, new net.minecraft.world.item.ItemStack(com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.SMALL_TYRE.get()), "tyres");
        info(registration, new net.minecraft.world.item.ItemStack(com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.MEDIUM_TYRE.get()), "tyres");
        info(registration, new net.minecraft.world.item.ItemStack(com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.LARGE_TYRE.get()), "tyres");
        info(registration, new net.minecraft.world.item.ItemStack(com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.DOCK_BUMPER.get()), "dock_bumper");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.BLOW_MOULDER.stack(), "blow_moulder");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.COMPRESSED_BLOW_MOULDER.stack(), "blow_moulder");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.FILM_BLOWER.stack(), "film_blower");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.COMPRESSED_FILM_BLOWER.stack(), "film_blower");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.THERMOFORMER.stack(), "thermoformer");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.COMPRESSED_THERMOFORMER.stack(), "thermoformer");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.RECYCLER.stack(), "plastics_recycler");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.COMPRESSED_RECYCLER.stack(), "plastics_recycler");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.POLYTHENE_FILM.toStack(), "polythene_film");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.FOAM_BOARD.toStack(), "foam_board");
        info(registration, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.PLASTIC_REGRIND.toStack(), "plastic_regrind");
        info(registration, new ItemStack(com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.GREENHOUSE_SHEETING.get()), "greenhouse_sheeting");
        info(registration, new ItemStack(com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.WRAPPED_FODDER_BALE.get()), "wrapped_fodder_bale");
        for (var crayon : com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.CRAYONS)
            info(registration, crayon.toStack(), "crayon");
        info(registration, new ItemStack(CrudeWorks.SEISMIC_CHARGE.get()), "seismic_charge");
        com.more_recipes.even_more_recipes.compat.jei.fluids.SteelCJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.CastIronAJEI.register(registration);
        SteelAJEI.register(registration);
        CastIronBJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeCJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeAJEI.registerRecipes(registration);
        BronzeBJEI.registerRecipes(registration);
        SteelBJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.GasworksJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.OxyBurnerJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.StorageGasJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.GasJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.FluidUsesJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.oilworks.OilWorksJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids2.FluidExpansion2JEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids3.FluidExpansion3JEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.culinary.CulinaryJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids4.FluidExpansion4JEI.register(registration);
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + id));
    }

    static void registerCatalysts(mezz.jei.api.registration.IRecipeCatalystRegistration registration) {
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeCJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.RowTiersJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.ChemTiersJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.FluidUsesJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.oilworks.OilWorksJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids2.FluidExpansion2JEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids3.FluidExpansion3JEI.registerCatalysts(registration);
    }
}
