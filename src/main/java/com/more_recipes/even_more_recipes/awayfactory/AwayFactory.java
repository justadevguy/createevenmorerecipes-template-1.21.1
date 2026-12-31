package com.more_recipes.even_more_recipes.awayfactory;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import java.util.function.Supplier;

/**
 * The Away Factory update: a Factory Ledger measures a factory while it is loaded and pays its production out of the real docked
 * inputs after its chunks were away. Notes and the anti-cheat rules: {@code guide/systems/away-factory.md}.
 */
public final class AwayFactory {

    /** What a Display Link on a Ledger shows. */
    public static final Supplier<DisplaySource> LEDGER_SOURCE = DisplayKit.source("away_factory", FactoryLedgerBlockEntity.class,
        DisplayKit.mode("status", FactoryLedgerBlockEntity::statusLines), DisplayKit.mode("last", FactoryLedgerBlockEntity::lastLines),
        DisplayKit.mode("rates", FactoryLedgerBlockEntity::ratesLines));

    public static final BlockKit<FactoryLedgerBlock, FactoryLedgerBlockEntity> LEDGER = ledger(LedgerTier.BRASS, MapColor.GOLD);
    public static final BlockKit<FactoryLedgerBlock, FactoryLedgerBlockEntity> STEEL_LEDGER = ledger(LedgerTier.STEEL, MapColor.COLOR_GRAY);
    public static final BlockKit<FactoryLedgerBlock, FactoryLedgerBlockEntity> TITANIUM_LEDGER =
        ledger(LedgerTier.TITANIUM, MapColor.SNOW);
    private static final Map<FactoryDockBlock.Kind, BlockKit<FactoryDockBlock, FactoryDockBlockEntity>> DOCKS =
        new EnumMap<>(FactoryDockBlock.Kind.class);
    static {
        for (FactoryDockBlock.Kind kind : FactoryDockBlock.Kind.values())
            DOCKS.put(kind, dock(kind));
    }
    public static final DeferredItem<SurveyToolItem> SURVEY_TOOL = CreateEvenMoreRecipes.ITEMS.registerItem(
        "factory_survey_tool", SurveyToolItem::new, new Item.Properties().stacksTo(1));

    private static BlockKit<FactoryDockBlock, FactoryDockBlockEntity> dock(FactoryDockBlock.Kind kind) {
        return BlockKit.block(kind.id, p -> new FactoryDockBlock(p, kind), WorkshopMachines.properties(MapColor.GOLD).noOcclusion())
            .entity(FactoryDockBlockEntity::new).tab();
    }

    private static BlockKit<FactoryLedgerBlock, FactoryLedgerBlockEntity> ledger(LedgerTier tier, MapColor colour) {
        return BlockKit.block(tier.id(), p -> new FactoryLedgerBlock(p, tier), WorkshopMachines.properties(colour))
            .entity(FactoryLedgerBlockEntity::new).display(LEDGER_SOURCE).tab();
    }

    static BlockEntityType<FactoryDockBlockEntity> dockType(FactoryDockBlock.Kind kind) {
        return DOCKS.get(kind).type();
    }

    static BlockEntityType<FactoryLedgerBlockEntity> ledgerType(LedgerTier tier) {
        return (tier == LedgerTier.TITANIUM ? TITANIUM_LEDGER : tier == LedgerTier.STEEL ? STEEL_LEDGER : LEDGER).type();
    }

    public static MutableComponent text(String key, Object... args) {
        return Component.translatable("createevenmorerecipes.away." + key, args);
    }

    public static void init() {
        AwayConfig.register();
        NeoForge.EVENT_BUS.addListener(AwayClock::onServerTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> RecipeSolver.clear());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SURVEY_TOOL.toStack());
    }

    private AwayFactory() {}
}
