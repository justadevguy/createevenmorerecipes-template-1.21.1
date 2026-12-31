package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.logext.LogExt;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of the Logistics Extensions (guide: {@code guide/systems/logistics-extensions.md}). The numbers quoted in
 * the lang text come from {@code VaultStackBlockEntity.MULTIPLIERS} (2 / 4 / 8) and {@code VaultMagnetBlockEntity}
 * (radius 3 / 5 / 8, a scan every 10 ticks, 8 items), {@code VaultEjectorBlockEntity} (16 items / 4 drops every 20 ticks, cap 8)
 * and {@code VaultTidyBlockEntity} (one sort per 20 ticks), {@code LinkReserveBlockEntity} (8 to 512, default 64), {@code LinkQuotaBlockEntity} (16 to 1024 per 1200 ticks, default 128) and {@code LinkLedgerBlockEntity} (32 kinds, 8 shown, 15 for 40 ticks), and the gauge plates in {@code logext/gauge/}: Eco 1 to 10 s (default 2),
 * Dial 1 to 100 (default 64), Output every 10 ticks, Ledger 16 kinds / 8 shown / 15 for 40 ticks, Priority 1 to 10 (default 5), Guard 16 to 1024 (default 128, judged every 10 ticks), {@code LinkAlarmBlockEntity} 16 to 1024 (default 64, read every 20 ticks) and the Hub (5 hosts, comparator 3 per host): change them together.
 */
final class LogExtInfo {

    private static final String KEY = "createevenmorerecipes.info.logext.";

    static void register(IRecipeRegistration registration) {
        Component general1 = Component.translatable(KEY + "general1");
        Component general2 = Component.translatable(KEY + "general2");
        for (LogExt.Entry entry : LogExt.all()) {
            String family = entry.id().replaceAll("_(i|ii|iii)$", "");
            registration.addItemStackInfo(entry.item().toStack(), general1, general2, Component.translatable(KEY + family));
        }
        registration.addItemStackInfo(LogExt.EXTENSION_COPIER.toStack(), general1, Component.translatable(KEY + "extension_copier"));
        registration.addItemStackInfo(LogExt.HUB_ITEM.toStack(), general1, Component.translatable(KEY + "compressed_hub"));
        for (var rack : LogExt.RACK_ITEMS)
            registration.addItemStackInfo(rack.toStack(), Component.translatable(KEY + "extension_rack"));
    }

    private LogExtInfo() {}
}
