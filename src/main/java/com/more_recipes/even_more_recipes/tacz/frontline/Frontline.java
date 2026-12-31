package com.more_recipes.even_more_recipes.tacz.frontline;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tacz.arsenal.GrenadeItem;
import com.more_recipes.even_more_recipes.tacz.arsenal.GrenadeItem.GrenadeKind;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/** TaCZ Frontline: eight melee weapons and seven throwables ({@code guide/systems/tacz.md}). */
public final class Frontline {

    private static final Map<FrontlineMeleeItem.Kind, DeferredItem<Item>> MELEE = new EnumMap<>(FrontlineMeleeItem.Kind.class);
    private static final Map<GrenadeKind, DeferredItem<Item>> THROWABLES = new EnumMap<>(GrenadeKind.class);

    static {
        for (FrontlineMeleeItem.Kind kind : FrontlineMeleeItem.Kind.values())
            MELEE.put(kind, CreateEvenMoreRecipes.ITEMS.registerItem(kind.id, p -> new FrontlineMeleeItem(kind, p)));
        for (GrenadeKind kind : GrenadeKind.values()) {
            if (kind.ordinal() < GrenadeKind.MOLOTOV.ordinal() || kind.ordinal() > GrenadeKind.CALTROPS.ordinal())
                continue;
            THROWABLES.put(kind, CreateEvenMoreRecipes.ITEMS.registerItem(kind.id, p -> new GrenadeItem(kind, p)));
        }
    }

    /** TaCZ gun ids this update adds, finishes included (data-pack entries, checked against gen_frontline.py). */
    public static final List<String> GUN_IDS = List.of(
        "wrought_trapdoor_rifle",
        "brass_yellowboy_carbine",
        "prospector_long_pistol",
        "andesite_pump_shotgun",
        "andesite_machine_pistol",
        "brass_rhino_revolver",
        "wrought_pocket_revolver",
        "bronze_service_pistol",
        "bronze_sprayer_smg",
        "bronze_peasant_rifle",
        "bronze_tactical_carbine",
        "bronze_assault_rifle",
        "bronze_burst_pistol",
        "bronze_duck_gun",
        "bronze_trench_smg",
        "bronze_squad_gun",
        "bronze_heavy_sidearm",
        "steel_compact_pistol",
        "steel_modular_pistol",
        "steel_pdw",
        "steel_vortex_smg",
        "steel_patrol_rifle",
        "steel_carbine",
        "steel_cqb_carbine",
        "steel_compact_rifle",
        "steel_combat_rifle",
        "steel_tactical_shotgun",
        "steel_auto_shotgun",
        "steel_service_rifle",
        "tool_steel_dmr",
        "tool_steel_sniper",
        "cast_iron_bolt_rifle",
        "tool_steel_battle_rifle",
        "tool_steel_heavy_dmr",
        "cast_iron_belt_gun",
        "cast_iron_heavy_rifle",
        "tool_steel_operator_rifle",
        "tool_steel_bullpup",
        "titanium_long_rifle",
        "blazesteel_antimateriel_rifle",
        "hardened_heavy_sniper",
        "red_alloy_rotary_cannon",
        "titanium_precision_rifle",
        "golden_hand_cannon",
        "red_alloy_burst_carbine",
        "steel_compact_pistol_cerakote",
        "steel_carbine_cerakote",
        "steel_patrol_rifle_cerakote",
        "tool_steel_bullpup_cerakote",
        "steel_tactical_shotgun_cerakote",
        "steel_combat_rifle_desert",
        "tool_steel_dmr_desert",
        "steel_service_rifle_desert",
        "bronze_assault_rifle_desert",
        "tool_steel_sniper_desert",
        "titanium_long_rifle_arctic",
        "steel_pdw_arctic",
        "tool_steel_operator_rifle_arctic",
        "tool_steel_battle_rifle_arctic",
        "steel_auto_shotgun_arctic");

    /** TaCZ attachment ids (checked against gen_frontline.py). */
    public static final List<String> ATTACHMENT_IDS = List.of(
        "bronze_ring_sight",
        "steel_acog_scope",
        "tool_steel_dmr_scope",
        "titanium_long_range_scope",
        "blazesteel_flash_hider",
        "steel_compensator",
        "cast_iron_choke",
        "bronze_vertical_grip",
        "steel_angled_grip",
        "tool_steel_drum_mag",
        "hardened_sniper_mag",
        "red_alloy_heavy_stock");

    /** TaCZ ammo ids (checked against gen_frontline.py). */
    public static final List<String> AMMO_IDS = List.of(
        "subsonic_9mm",
        "incendiary_12g",
        "ap_556x45");

    public static Item melee(FrontlineMeleeItem.Kind kind) {
        return MELEE.get(kind).get();
    }

    public static Item grenade(GrenadeKind kind) {
        return THROWABLES.get(kind).get();
    }

    public static void init() {}

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>();
        items.addAll(MELEE.values());
        items.addAll(THROWABLES.values());
        return items;
    }

    private Frontline() {}
}
