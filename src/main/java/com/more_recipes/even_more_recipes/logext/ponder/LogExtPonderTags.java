package com.more_recipes.even_more_recipes.logext.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Logistics Extensions" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain string
 * literals). Called from {@code KineticPonderTags.register}.
 */
public final class LogExtPonderTags {

    public static final ResourceLocation LOGEXT = KineticPonder.id("logext");

    private LogExtPonderTags() {}

    public static final String[] ITEMS = {
        "vault_stack_i", "vault_stack_ii", "vault_stack_iii", "vault_filter", "vault_lock", "vault_magnet_i", "vault_magnet_ii",
        "vault_magnet_iii", "vault_ledger", "vault_label", "vault_void", "vault_tidy", "vault_ejector", "vault_overflow",
        "link_filter", "link_reserve", "link_gate", "link_quota", "link_ledger", "link_address", "link_alarm",
        "gauge_gate", "gauge_eco", "gauge_dial", "gauge_output", "gauge_ledger", "gauge_priority", "gauge_guard",
        "compressed_hub", "readout_gauge", "extension_copier",
        "extension_rack_casing", "extension_rack_plating", "extension_rack_panel", "extension_rack_grate", "extension_rack_vent",
        "extension_rack_lamp", "extension_rack_pillar", "extension_rack_cabinet",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(LOGEXT)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("compressed_hub")), true, false)
            .title("Logistics Extensions")
            .description("Passive plates that bolt onto vaults, Stock Links and Factory Gauges: bigger stacks, filters, locks, magnets, reserves, quotas, gates, alarms and readouts")
            .register();

        var tag = helper.addToTag(LOGEXT);
        for (String item : ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
