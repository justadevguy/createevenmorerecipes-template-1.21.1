package com.more_recipes.even_more_recipes.maintenance;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.attachment.BuffAttachments;
import com.more_recipes.even_more_recipes.maintenance.cap.CapRaisers;
import com.more_recipes.even_more_recipes.maintenance.overdrive.OverdriveCoils;
import com.more_recipes.even_more_recipes.maintenance.service.ServiceBays;
import com.more_recipes.even_more_recipes.maintenance.tools.MachineTool;
import com.more_recipes.even_more_recipes.maintenance.tools.MaintenanceTools;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The Maintenance update: stackable consumable buffs in channels on top of Lubrication (rules in
 * {@link MachineBuffs}, grades in {@link BuffGrades}). Every stage has its own sub-holder hooked in with ONE line in
 * each method below (and one in {@code client/MaintenanceClient}). Guide: {@code guide/systems/maintenance.md}.
 */
public final class Maintenance {

    private Maintenance() {}

    /** Called from the mod constructor: loading the holders adds their fluids, blocks, items and block entities. */
    public static void init() {
        MaintenanceFluids.init();
        MaintenanceItems.init();
        BuffAttachments.init();
        OverdriveCoils.init();
        CapRaisers.init();
        MaintenanceTools.init();
        ServiceBays.init();
        com.more_recipes.even_more_recipes.booster.Boosters.init();
    }

    /** Called from the mod constructor: our own registers and game-bus listeners. */
    public static void register(IEventBus modEventBus) {
        MaintenanceAdvancements.register(modEventBus);
        BuffAttachments.register(modEventBus);
        MaintenanceTools.register(modEventBus);
        ServiceBays.register(modEventBus);
        com.more_recipes.even_more_recipes.booster.Boosters.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, Maintenance::onRightClickBlock);
    }

    /** Common setup, inside {@code enqueueWork}: fluid grades, stress values, Display Sources, ... */
    public static void commonSetup() {
        BuffGrades.registerFluid(Fluids.WATER, BuffGrades.WATER_COOLING);
        BuffGrades.registerFluid(Fluids.FLOWING_WATER, BuffGrades.WATER_COOLING);
        fluid(IndustryFluids.COOLANT, BuffGrades.COOLANT);
        fluid(MaintenanceFluids.CRYO_COOLANT, BuffGrades.CRYO_COOLANT);
        fluid(MaintenanceFluids.SOLUBLE_OIL, BuffGrades.SOLUBLE_OIL);
        fluid(MaintenanceFluids.SULFURIZED_CUTTING_OIL, BuffGrades.SULFURIZED_CUTTING_OIL);
        fluid(MaintenanceFluids.SYNTHETIC_CUTTING_FLUID, BuffGrades.SYNTHETIC_CUTTING_FLUID);
        // B12 Fluid Expansion grades and return fluids
        fluid(ExpansionFluids.CHILLED_BRINE, BuffGrades.CHILLED_BRINE);
        fluid(ExpansionFluids.LIQUID_NITROGEN, BuffGrades.LIQUID_NITROGEN);
        fluid(ExpansionFluids.OXYGEN, BuffGrades.OXYGEN);
        fluid(ExpansionFluids.LIQUID_OXYGEN, BuffGrades.LIQUID_OXYGEN);
        Supplier<Fluid> spentOil = () -> LubricationFluids.SPENT_OIL.source().get();
        Supplier<Fluid> spentCoolant = () -> ExpansionFluids.SPENT_COOLANT.source().get();
        BuffReturns.register(BuffGrades.SOLUBLE_OIL, spentOil, Lubrications.SPENT_OIL_FRACTION);
        BuffReturns.register(BuffGrades.SULFURIZED_CUTTING_OIL, spentOil, Lubrications.SPENT_OIL_FRACTION);
        BuffReturns.register(BuffGrades.SYNTHETIC_CUTTING_FLUID, spentOil, Lubrications.SPENT_OIL_FRACTION);
        BuffReturns.register(BuffGrades.COOLANT, spentCoolant, 1);
        BuffReturns.register(BuffGrades.CRYO_COOLANT, spentCoolant, 1);
        BuffReturns.register(BuffGrades.CHILLED_BRINE, () -> ExpansionFluids.BRINE.source().get(), 1);
        BuffReturns.register(BuffGrades.LIQUID_NITROGEN, () -> ExpansionFluids.NITROGEN.source().get(), 4);
        BuffAttachments.commonSetup();
        CapRaisers.commonSetup();
        ServiceBays.commonSetup();
        com.more_recipes.even_more_recipes.booster.Boosters.commonSetup();
    }

    private static void fluid(ExpansionFluid fluid, BuffGrade grade) {
        BuffGrades.registerFluid(fluid.source().get(), grade);
        BuffGrades.registerFluid(fluid.flowing().get(), grade);
    }

    private static void fluid(com.more_recipes.even_more_recipes.ore_processing.OreProcessing.Slurry slurry, BuffGrade grade) {
        BuffGrades.registerFluid(slurry.source().get(), grade);
        BuffGrades.registerFluid(slurry.flowing().get(), grade);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BuffAttachments.registerCapabilities(event);
        OverdriveCoils.registerCapabilities(event);
        ServiceBays.registerCapabilities(event);
        com.more_recipes.even_more_recipes.booster.Boosters.registerCapabilities(event);
    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(BuffAttachments.tabItems());
        items.addAll(OverdriveCoils.tabItems());
        items.addAll(CapRaisers.tabItems());
        items.addAll(MaintenanceTools.tabItems());
        items.addAll(ServiceBays.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.booster.Boosters.tabItems());
        items.addAll(MaintenanceItems.tabItems());
        return items;
    }

    /** Buff items and the Kit / Tablet beat machines' own {@code useItemOn} (as Machine Upgrades and greases do). */
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().isSpectator())
            return;
        if (event.getItemStack().getItem() instanceof MachineTool tool) {
            InteractionResult result = tool.useOnMachine(event.getLevel(), event.getPos(), event.getItemStack(), event.getEntity());
            if (result != InteractionResult.PASS) {
                event.setCanceled(true);
                event.setCancellationResult(result);
            }
            return;
        }
        if (!(event.getItemStack().getItem() instanceof BuffItem item))
            return;
        if (MachineBuffs.targetAt(event.getLevel(), event.getPos(), item.grade().channel()) == null)
            return;
        InteractionResult result = item.applyTo(event.getLevel(), event.getPos(), event.getItemStack(), event.getEntity());
        event.setCanceled(true);
        event.setCancellationResult(result);
    }
}
