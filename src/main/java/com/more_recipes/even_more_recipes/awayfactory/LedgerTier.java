package com.more_recipes.even_more_recipes.awayfactory;

/**
 * What a Factory Ledger of each tier pays for the time its factory was away. Upgrades and later tiers never go past 75% or 8 hours
 * (the plan's cap): a loaded factory always makes more.
 *
 * @param speed    part of the measured speed that is paid
 * @param maxTicks longest time paid per trip
 * @param maxEdge  longest side of the area, in blocks
 * @param maxDocks docks (inputs and outputs together) one Ledger reads
 */
public record LedgerTier(String id, double speed, int maxTicks, int maxEdge, int maxDocks) {

    public static final LedgerTier BRASS = new LedgerTier("factory_ledger", 0.5, 2 * 72000, 32, 8);
    public static final LedgerTier STEEL = new LedgerTier("steel_factory_ledger", 0.6, 4 * 72000, 48, 12);
    public static final LedgerTier TITANIUM = new LedgerTier("titanium_factory_ledger", 0.75, 8 * 72000, 64, 16);
}
