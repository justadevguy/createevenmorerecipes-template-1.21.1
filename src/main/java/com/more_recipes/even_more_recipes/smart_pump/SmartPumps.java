package com.more_recipes.even_more_recipes.smart_pump;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.PlayerTrigger;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Smart Mechanical Pump line: a base pump on Create's copper network and one per {@link FluidTier} (13), each with
 * its own block entity type. Loading this class adds them to the shared registers. Ids: {@code smart_mechanical_pump}
 * and {@code <tier prefix>smart_mechanical_pump}.
 */
public final class SmartPumps {

    public static final String ID = "smart_mechanical_pump";

    /** One pump: the tier (null = Create's copper network), its block, its item (tunes to a Stock Link) and BE type. */
    public record Entry(@Nullable FluidTier tier, DeferredBlock<SmartPumpBlock> block,
                        DeferredItem<LogisticallyLinkedBlockItem> item,
                        DeferredHolder<BlockEntityType<?>, BlockEntityType<SmartPumpBlockEntity>> type) {}

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);
    /** {@code smart_pump_metered}: a metered pump pumped its last mB of a batch (fired for the players near it). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> METERED_TRIGGER =
        TRIGGERS.register("smart_pump_metered", PlayerTrigger::new);
    /** {@code smart_pump_demand}: a Stock Demand pump switched on because the network's stock fell below its target. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> DEMAND_TRIGGER =
        TRIGGERS.register("smart_pump_demand", PlayerTrigger::new);

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, SmartPumpDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register(ID, SmartPumpDisplaySource::new);

    /** The base pump first, then one per tier in {@link FluidTier#values()} order. */
    public static final List<Entry> ALL = new ArrayList<>();

    static {
        ALL.add(create(null));
        for (FluidTier tier : FluidTier.values())
            ALL.add(create(tier));
    }

    private SmartPumps() {}

    private static Entry create(@Nullable FluidTier tier) {
        String id = tier == null ? ID : tier.id(ID);
        DeferredBlock<SmartPumpBlock> block = BLOCKS.registerBlock(id, p -> new SmartPumpBlock(p, tier),
            BlockBehaviour.Properties.ofFullCopy(tier == null ? Blocks.COPPER_BLOCK : tier.material.baseBlock)
                .mapColor(MapColor.STONE));
        // Tuned like a Factory Gauge: click a Stock Link with the item before placing (SmartPumpBlockEntity reads Freq).
        DeferredItem<LogisticallyLinkedBlockItem> item = ITEMS.registerItem(id,
            props -> new LogisticallyLinkedBlockItem(block.get(), props));
        DeferredHolder<BlockEntityType<?>, BlockEntityType<SmartPumpBlockEntity>> type = blockEntity(id, block);
        return new Entry(tier, block, item, type);
    }

    @SuppressWarnings("unchecked")
    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<SmartPumpBlockEntity>> blockEntity(
            String id, DeferredBlock<SmartPumpBlock> block) {
        return BLOCK_ENTITY_TYPES.register(id, () -> {
            BlockEntityType<SmartPumpBlockEntity>[] type = new BlockEntityType[1];
            type[0] = BlockEntityType.Builder.of((pos, state) -> new SmartPumpBlockEntity(type[0], pos, state), block.get())
                .build(null);
            return type[0];
        });
    }

    public static Entry of(@Nullable FluidTier tier) {
        return ALL.get(tier == null ? 0 : 1 + tier.ordinal());
    }

    /** Called from the mod constructor: triggers, display source and packets. */
    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
        modEventBus.addListener(SmartPumpPackets::register);
    }

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {
        for (Entry entry : ALL) {
            // Stress: Create's pump times the tier's multiplier (the same as the tier's plain pump).
            double multiplier = entry.tier() == null ? 1 : entry.tier().pumpStressMultiplier();
            BlockStressValues.IMPACTS.register(entry.block().get(),
                () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_PUMP.get()) * multiplier);
            DisplaySource.BY_BLOCK.add(entry.block().get(), DISPLAY_SOURCE.get());
        }
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>();
        for (Entry entry : ALL)
            items.add(entry.item());
        return items;
    }
}
