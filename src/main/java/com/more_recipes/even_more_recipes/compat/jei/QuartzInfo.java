package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.network.dispatch.Dispatch;
import com.more_recipes.even_more_recipes.quartz.BudStage;
import com.more_recipes.even_more_recipes.quartz.Quartz;
import com.more_recipes.even_more_recipes.quartz.QuartzType;
import com.more_recipes.even_more_recipes.quartz.citrine.Citrine;
import com.more_recipes.even_more_recipes.quartz.citrine.tower.SolarTower;
import com.more_recipes.even_more_recipes.quartz.ember.Ember;
import com.more_recipes.even_more_recipes.quartz.ender.Ender;
import com.more_recipes.even_more_recipes.quartz.extras.QuartzExtras;
import com.more_recipes.even_more_recipes.quartz.onyx.Onyx;
import com.more_recipes.even_more_recipes.quartz.prismatic.Prismatic;
import com.more_recipes.even_more_recipes.quartz.rose.RoseQuartzBlocks;
import com.more_recipes.even_more_recipes.quartz.smoky.SmokyQuartz;
import com.more_recipes.even_more_recipes.quartz.storm.QuartzStorm;
import com.more_recipes.even_more_recipes.quartz.tuning.TuningCrystals;
import com.more_recipes.even_more_recipes.quartz.verdant.Verdant;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * JEI "info" pages of the Quartz update ({@code createevenmorerecipes.info.quartz.<id>}): the budding blocks, the
 * seven Tuning Crystals, the fan boosters and every machine, sensor and extra the stages Q3 to Q15 added. The Growth
 * Chambers' page is registered by {@link CrystalGrowingCategory} and the Compressed Cryo Chiller's by
 * {@link IndustryInfo}. The numbers in the text are copied by hand from the block entities and holder classes: change
 * both together (the guide's "Q16a JEI" section lists where each one lives).
 */
final class QuartzInfo {

    private static final String KEY = "createevenmorerecipes.info.quartz.";

    private QuartzInfo() {}

    static void register(IRecipeRegistration registration) {
        // Budding blocks, buds and clusters of all eleven types: one page.
        List<ItemStack> budding = new ArrayList<>();
        for (QuartzType type : QuartzType.values()) {
            budding.add(Quartz.buddingItem(type).toStack());
            for (BudStage stage : BudStage.values())
                budding.add(Quartz.budItem(type, stage).toStack());
        }
        registration.addItemStackInfo(budding, text("budding"));

        // Tuning Crystals
        crystal(registration, TuningCrystals.ROSE.toStack(), "rose_tuning_crystal");
        crystal(registration, TuningCrystals.SMOKY.toStack(), "smoky_tuning_crystal");
        crystal(registration, TuningCrystals.FROST.toStack(), "frost_tuning_crystal");
        crystal(registration, TuningCrystals.ENDER.toStack(), "ender_tuning_crystal");
        crystal(registration, TuningCrystals.VERDANT.toStack(), "verdant_tuning_crystal");
        crystal(registration, TuningCrystals.ONYX.toStack(), "onyx_tuning_crystal");
        crystal(registration, TuningCrystals.PRISMATIC.toStack(), "prismatic_tuning_crystal");

        // Fan boosters (the decor blocks are registered by QuartzDecor, so they are looked up by id)
        optional("frost_quartz_block").ifPresent(stack -> registration.addItemStackInfo(stack, text("fan_booster_freezing")));
        optional("verdant_quartz_block").ifPresent(stack -> registration.addItemStackInfo(stack, text("fan_booster_growing")));

        // Rose
        registration.addItemStackInfo(RoseQuartzBlocks.OSCILLATOR_ITEM.toStack(), text("quartz_oscillator"));
        registration.addItemStackInfo(RoseQuartzBlocks.SEQUENCER_ITEM.toStack(), text("quartz_sequencer"));

        // Smoky
        registration.addItemStackInfo(SmokyQuartz.HEAT_SIGHT_GLASS_ITEM.toStack(), text("heat_sight_glass"));
        registration.addItemStackInfo(SmokyQuartz.THERMOCOUPLE.stack(), text("thermocouple"));
        registration.addItemStackInfo(SmokyQuartz.QUARTZ_REFRACTORY_LINING.toStack(), text("quartz_refractory_lining"));

        // Citrine
        registration.addItemStackInfo(Citrine.PHOTOCELL_ITEM.toStack(), text("photocell"));
        registration.addItemStackInfo(Citrine.SOLAR_CONCENTRATOR_ITEM.toStack(), text("solar_concentrator"));
        registration.addItemStackInfo(Citrine.CITRINE_LENS.toStack(), text("citrine_lens"));
        registration.addItemStackInfo(List.of(SolarTower.HELIOSTAT_ITEM.toStack(), SolarTower.SOLAR_RECEIVER_ITEM.toStack()),
            text("solar_tower"));

        // Storm
        registration.addItemStackInfo(QuartzStorm.PIEZO_GENERATOR_ITEM.toStack(), text("piezo_generator"));
        registration.addItemStackInfo(QuartzStorm.TESLA_COIL_ITEM.toStack(), text("tesla_coil"));
        registration.addItemStackInfo(QuartzStorm.STORM_ENGINE_ITEM.toStack(), text("storm_engine"));

        // Verdant
        registration.addItemStackInfo(Verdant.GROWTH_CRYSTAL_ITEM.toStack(), text("growth_crystal"));
        registration.addItemStackInfo(Verdant.VERDANT_NOZZLE.toStack(), text("verdant_nozzle"));
        registration.addItemStackInfo(Verdant.GREENHOUSE.stack(), text("greenhouse_controller"));

        // Ember
        registration.addItemStackInfo(Ember.EMBER_LINING.toStack(), text("ember_lining"));
        registration.addItemStackInfo(Ember.EMBER_CORE.toStack(), text("ember_core"));

        // Onyx
        registration.addItemStackInfo(Onyx.SOUND_DAMPENER.stack(), text("sound_dampener"));
        registration.addItemStackInfo(Onyx.ONYX_WARD.stack(), text("onyx_ward"));
        registration.addItemStackInfo(Onyx.NULL_FIELD_GENERATOR.stack(), text("null_field_generator"));
        // Ender (Q9)
        registration.addItemStackInfo(Ender.ENDER_LENS.toStack(), text("ender_lens"));
        registration.addItemStackInfo(Ender.ENDER_AMPLIFIER.toStack(), text("ender_amplifier"));
        registration.addItemStackInfo(Ender.RECEPTACLE.stack(), text("ender_receptacle"));
        registration.addItemStackInfo(Ender.RELAY.stack(), text("ender_relay"));

        // Prismatic
        registration.addItemStackInfo(Prismatic.PRISM.toStack(), text("prism"));
        registration.addItemStackInfo(Prismatic.PRISM_LAMP_ITEM.toStack(), text("prism_lamp"));
        registration.addItemStackInfo(Prismatic.PRISMATIC_MECHANISM.toStack(), text("prismatic_mechanism"));

        // Dispatch Core
        registration.addItemStackInfo(Dispatch.CORE_ITEM.toStack(), text("dispatch_core"));

        // Fused Quartz and extras
        registration.addItemStackInfo(List.of(QuartzExtras.FUSED_QUARTZ_GLASS_ITEM.toStack(),
            QuartzExtras.FUSED_QUARTZ_GLASS_PANE_ITEM.toStack()), text("fused_quartz_glass"));
        registration.addItemStackInfo(QuartzExtras.QUARTZ_SANDPAPER.toStack(), text("quartz_sandpaper"));
        registration.addItemStackInfo(QuartzExtras.CRYSTAL_CHIMES_ITEM.toStack(), text("crystal_chimes"));
    }

    /** One page per Tuning Crystal, next to the shared "how to fit one" page of the Hardware update. */
    private static void crystal(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, text(id));
    }

    private static Component text(String id) {
        return Component.translatable(KEY + id);
    }

    private static java.util.Optional<ItemStack> optional(String path) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path))
            .map(ItemStack::new);
    }
}
