package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Nature stage 2 (Farming), part 1: the Crop Harvester and Crop Planter and their Compressed versions. Four blocks, four
 * block entity types (the type tells the tiers apart for renderers and mixins). Guide: {@code guide/systems/nature.md}.
 */
public final class CropMachines {

    public static final Machine<CropAreaBlock<CropHarvesterBlockEntity>, CropHarvesterBlockEntity> HARVESTER =
        harvester("crop_harvester", false, MapColor.COLOR_YELLOW);
    public static final Machine<CropAreaBlock<CropHarvesterBlockEntity>, CropHarvesterBlockEntity> COMPRESSED_HARVESTER =
        harvester("compressed_crop_harvester", true, MapColor.COLOR_ORANGE);
    public static final Machine<CropAreaBlock<CropPlanterBlockEntity>, CropPlanterBlockEntity> PLANTER =
        planter("crop_planter", false, MapColor.COLOR_GREEN);
    public static final Machine<CropAreaBlock<CropPlanterBlockEntity>, CropPlanterBlockEntity> COMPRESSED_PLANTER =
        planter("compressed_crop_planter", true, MapColor.COLOR_LIGHT_GREEN);

    private CropMachines() {}

    private static Machine<CropAreaBlock<CropHarvesterBlockEntity>, CropHarvesterBlockEntity> harvester(String id,
            boolean compressed, MapColor colour) {
        return WorkshopMachines.register(id,
            props -> new CropAreaBlock<>(props, CropHarvesterBlockEntity.class,
                () -> (compressed ? CropMachines.COMPRESSED_HARVESTER : CropMachines.HARVESTER).type().get()),
            (type, pos, state) -> new CropHarvesterBlockEntity(type, pos, state, compressed),
            WorkshopMachines.properties(colour));
    }

    private static Machine<CropAreaBlock<CropPlanterBlockEntity>, CropPlanterBlockEntity> planter(String id,
            boolean compressed, MapColor colour) {
        return WorkshopMachines.register(id,
            props -> new CropAreaBlock<>(props, CropPlanterBlockEntity.class,
                () -> (compressed ? CropMachines.COMPRESSED_PLANTER : CropMachines.PLANTER).type().get()),
            (type, pos, state) -> new CropPlanterBlockEntity(type, pos, state, compressed),
            WorkshopMachines.properties(colour));
    }

    /** Called from {@code Nature.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM, 32 when Compressed. */
    public static void commonSetup() {
        WorkshopMachines.stress(HARVESTER.block(), CropAreaBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(PLANTER.block(), CropAreaBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_HARVESTER.block(), CropAreaBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(COMPRESSED_PLANTER.block(), CropAreaBlockEntity.STRESS_IMPACT, true);
    }

    /** Harvesters: take items out; Planters: put seeds in; never from below (the shaft). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var type : List.of(HARVESTER.type(), COMPRESSED_HARVESTER.type()))
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type.get(),
                (be, side) -> side == net.minecraft.core.Direction.DOWN ? null : be.handler());
        for (var type : List.of(PLANTER.type(), COMPRESSED_PLANTER.type()))
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type.get(),
                (be, side) -> side == net.minecraft.core.Direction.DOWN ? null : be.handler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(HARVESTER.stack(), COMPRESSED_HARVESTER.stack(), PLANTER.stack(), COMPRESSED_PLANTER.stack());
    }
}
