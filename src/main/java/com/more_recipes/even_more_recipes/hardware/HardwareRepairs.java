package com.more_recipes.even_more_recipes.hardware;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.sifter.GeneratedMeshes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Which material repairs which tool at the Trip Anvil. {@code HammerHeads} asks {@code Item.isValidRepairItem}, and the
 * dies, hobs and meshes override it to call {@link #isRepairMaterial} first. Each strike uses one material and restores
 * a quarter of max durability (see {@code guide/systems/hardware.md}).
 */
public final class HardwareRepairs {

    private static final Map<ResourceLocation, ResourceLocation> REPAIRS = Map.ofEntries(
        // Fabrication dies
        Map.entry(mod("frame_die"), mod("iron_offcuts")),
        Map.entry(mod("plate_die"), mod("iron_offcuts")),
        Map.entry(mod("rail_die"), mod("iron_offcuts")),
        Map.entry(mod("shell_die"), mod("iron_offcuts")),
        Map.entry(mod("cast_iron_frame_die"), mod("cast_iron_offcuts")),
        Map.entry(mod("cast_iron_plate_die"), mod("cast_iron_offcuts")),
        Map.entry(mod("cast_iron_rail_die"), mod("cast_iron_offcuts")),
        Map.entry(mod("cast_iron_shell_die"), mod("cast_iron_offcuts")),
        // Gear Hobber hobs
        Map.entry(mod("iron_hob"), mod("iron_offcuts")),
        Map.entry(mod("bronze_hob"), mod("bronze_rivets")),
        Map.entry(mod("cast_iron_hob"), mod("cast_iron_flange")),
        Map.entry(mod("steel_hob"), mod("steel_bolts")),
        Map.entry(mod("blazesteel_hob"), mod("blazesteel_rod")),
        // Kinetic Sifter meshes
        Map.entry(mod("string_mesh"), ResourceLocation.withDefaultNamespace("string")),
        Map.entry(mod("netting_mesh"), mod("netting")),
        Map.entry(mod("iron_mesh"), mod("iron_nails")),
        Map.entry(mod("bronze_mesh"), mod("bronze_rivets")),
        Map.entry(mod("cast_iron_mesh"), mod("cast_iron_nugget")),
        Map.entry(mod("steel_mesh"), mod("steel_wire")),
        Map.entry(mod("blazesteel_mesh"), mod("blazesteel_rod")),
        Map.entry(mod("titanium_mesh"), mod("titanium_nugget")),
        Map.entry(mod("cryosteel_mesh"), mod("cryosteel_wire")),
        Map.entry(mod("coarse_mesh"), ResourceLocation.withDefaultNamespace("flint")),
        Map.entry(mod("fine_mesh"), mod("netting")),
        Map.entry(mod("magnetic_mesh"), mod("iron_nails")),
        Map.entry(mod("silk_mesh"), ResourceLocation.withDefaultNamespace("string")));

    private HardwareRepairs() {}

    private static ResourceLocation mod(String id) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, id);
    }

    /** True when {@code material} is the repair part of {@code tool} (an empty or unknown tool is never repaired). */
    public static boolean isRepairMaterial(ItemStack tool, ItemStack material) {
        if (tool.isEmpty() || material.isEmpty())
            return false;
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(tool.getItem());
        if (material.is(com.more_recipes.even_more_recipes.hardware.tools.HardwareTools.BRAZING_ROD.get())
                && (REPAIRS.containsKey(key) || GeneratedMeshes.REPAIRS.containsKey(key))) {
            return true;
        }
        ResourceLocation repair = REPAIRS.containsKey(key) ? REPAIRS.get(key) : GeneratedMeshes.REPAIRS.get(key);
        return repair != null && repair.equals(BuiltInRegistries.ITEM.getKey(material.getItem()));
    }

    /** Tool item id to repair material item id, for JEI. */
    public static Map<ResourceLocation, ResourceLocation> all() {
        Map<ResourceLocation, ResourceLocation> all = new HashMap<>(REPAIRS);
        all.putAll(GeneratedMeshes.REPAIRS);
        return Collections.unmodifiableMap(all);
    }
}
