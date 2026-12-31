package com.more_recipes.even_more_recipes.tacz.arsenal;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tacz.arsenal.CombatKnifeItem.KnifeKind;
import com.more_recipes.even_more_recipes.tacz.arsenal.GrenadeItem.GrenadeKind;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * TaCZ Arsenal: gun part intermediates, melee combat knives, and thrown grenades.
 */
public final class TaczArsenal {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);

    public static final List<String> GUN_IDS = List.of(
        "bronze_trench_revolver",
        "wrought_iron_coach_gun",
        "steel_industrial_smg",
        "tool_steel_marksman_rifle",
        "spring_steel_riot_shotgun",
        "blazesteel_thermal_lmg",
        "titanium_carbide_amr",
        "cast_iron_40mm_launcher"
    );

    public static final List<String> ATTACHMENT_IDS = List.of(
        "bronze_bayonet",
        "steel_combat_bayonet",
        "tool_steel_suppressor",
        "spring_steel_extended_mag",
        "red_alloy_reflex_sight"
    );

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownGrenadeEntity>> THROWN_GRENADE =
        ENTITY_TYPES.register("thrown_grenade", () -> EntityType.Builder.<ThrownGrenadeEntity>of(
                ThrownGrenadeEntity::new, MobCategory.MISC)
            .sized(0.25f, 0.25f)
            .clientTrackingRange(4)
            .updateInterval(10)
            .build("thrown_grenade"));

    // --- Shared Gun Part Intermediates ---
    public static final DeferredItem<Item> STAMPED_BRONZE_RECEIVER =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("stamped_bronze_receiver");
    public static final DeferredItem<Item> MACHINED_STEEL_RECEIVER =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("machined_steel_receiver");
    public static final DeferredItem<Item> HARDENED_HEAVY_RECEIVER =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("hardened_heavy_receiver");
    public static final DeferredItem<Item> RIFLED_TOOL_STEEL_BARREL =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("rifled_tool_steel_barrel");
    public static final DeferredItem<Item> CLOCKWORK_TRIGGER_ASSEMBLY =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("clockwork_trigger_assembly");
    public static final DeferredItem<Item> THERMAL_CORE_ASSEMBLY =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("thermal_core_assembly",
            new Item.Properties().fireResistant());

    // --- Melee Combat Knives ---
    public static final DeferredItem<CombatKnifeItem> BRONZE_TRENCH_KNIFE =
        CreateEvenMoreRecipes.ITEMS.registerItem("bronze_trench_knife",
            p -> new CombatKnifeItem(KnifeKind.BRONZE_TRENCH, p));
    public static final DeferredItem<CombatKnifeItem> STEEL_COMBAT_KNIFE =
        CreateEvenMoreRecipes.ITEMS.registerItem("steel_combat_knife",
            p -> new CombatKnifeItem(KnifeKind.STEEL_COMBAT, p));
    public static final DeferredItem<CombatKnifeItem> TOOL_STEEL_STILETTO =
        CreateEvenMoreRecipes.ITEMS.registerItem("tool_steel_stiletto",
            p -> new CombatKnifeItem(KnifeKind.TOOL_STEEL_STILETTO, p));
    public static final DeferredItem<CombatKnifeItem> RED_ALLOY_SHOCK_KNIFE =
        CreateEvenMoreRecipes.ITEMS.registerItem("red_alloy_shock_knife",
            p -> new CombatKnifeItem(KnifeKind.RED_ALLOY_SHOCK, p));
    public static final DeferredItem<CombatKnifeItem> BLAZESTEEL_THERMAL_BLADE =
        CreateEvenMoreRecipes.ITEMS.registerItem("blazesteel_thermal_blade",
            p -> new CombatKnifeItem(KnifeKind.BLAZESTEEL_THERMAL, p.fireResistant()));
    public static final DeferredItem<CombatKnifeItem> TITANIUM_CARBIDE_KUKRI =
        CreateEvenMoreRecipes.ITEMS.registerItem("titanium_carbide_kukri",
            p -> new CombatKnifeItem(KnifeKind.TITANIUM_CARBIDE_KUKRI, p.fireResistant()));

    // --- Thrown Grenades ---
    public static final DeferredItem<GrenadeItem> STEEL_FRAG_GRENADE =
        CreateEvenMoreRecipes.ITEMS.registerItem("steel_frag_grenade",
            p -> new GrenadeItem(GrenadeKind.FRAG, p));
    public static final DeferredItem<GrenadeItem> BLAZESTEEL_THERMITE_GRENADE =
        CreateEvenMoreRecipes.ITEMS.registerItem("blazesteel_thermite_grenade",
            p -> new GrenadeItem(GrenadeKind.THERMITE, p.fireResistant()));
    public static final DeferredItem<GrenadeItem> PEWTER_FLASHBANG_GRENADE =
        CreateEvenMoreRecipes.ITEMS.registerItem("pewter_flashbang_grenade",
            p -> new GrenadeItem(GrenadeKind.FLASHBANG, p));
    public static final DeferredItem<GrenadeItem> RED_ALLOY_EMP_GRENADE =
        CreateEvenMoreRecipes.ITEMS.registerItem("red_alloy_emp_grenade",
            p -> new GrenadeItem(GrenadeKind.EMP, p));
    public static final DeferredItem<GrenadeItem> STICKY_STEEL_GRENADE =
        CreateEvenMoreRecipes.ITEMS.registerItem("sticky_steel_grenade",
            p -> new GrenadeItem(GrenadeKind.STICKY, p));
    public static final DeferredItem<GrenadeItem> HARDENED_DEMOLITION_CHARGE =
        CreateEvenMoreRecipes.ITEMS.registerItem("hardened_demolition_charge",
            p -> new GrenadeItem(GrenadeKind.DEMOLITION, p));

    public static Item grenadeItem(GrenadeKind kind) {
        return switch (kind) {
            case FRAG -> STEEL_FRAG_GRENADE.get();
            case THERMITE -> BLAZESTEEL_THERMITE_GRENADE.get();
            case FLASHBANG -> PEWTER_FLASHBANG_GRENADE.get();
            case EMP -> RED_ALLOY_EMP_GRENADE.get();
            case STICKY -> STICKY_STEEL_GRENADE.get();
            case DEMOLITION -> HARDENED_DEMOLITION_CHARGE.get();
            case MOLOTOV, PIPE_BOMB, FROST, ACID, FLARE, THROWING_KNIFE, CALTROPS ->
                com.more_recipes.even_more_recipes.tacz.frontline.Frontline.grenade(kind);
            case CRYO -> com.more_recipes.even_more_recipes.deepfreeze.DeepFreeze.CRYO_GRENADE.get();
            default -> com.more_recipes.even_more_recipes.tacz.armory.Armory.grenade(kind);
        };
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(
            STAMPED_BRONZE_RECEIVER,
            MACHINED_STEEL_RECEIVER,
            HARDENED_HEAVY_RECEIVER,
            RIFLED_TOOL_STEEL_BARREL,
            CLOCKWORK_TRIGGER_ASSEMBLY,
            THERMAL_CORE_ASSEMBLY,
            BRONZE_TRENCH_KNIFE,
            STEEL_COMBAT_KNIFE,
            TOOL_STEEL_STILETTO,
            RED_ALLOY_SHOCK_KNIFE,
            BLAZESTEEL_THERMAL_BLADE,
            TITANIUM_CARBIDE_KUKRI,
            STEEL_FRAG_GRENADE,
            BLAZESTEEL_THERMITE_GRENADE,
            PEWTER_FLASHBANG_GRENADE,
            RED_ALLOY_EMP_GRENADE,
            STICKY_STEEL_GRENADE,
            HARDENED_DEMOLITION_CHARGE
        );
    }

    private TaczArsenal() {}
}
