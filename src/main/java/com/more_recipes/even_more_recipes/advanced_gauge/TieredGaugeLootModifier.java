package com.more_recipes.even_more_recipes.advanced_gauge;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Breaking a gauge block: Create's loot table drops one factory gauge (for one panel) and the block entity pops one
 * more per extra panel. FactoryPanelBlockEntityMixin makes the extras match the panels, leaving the lowest tier
 * present for the loot table ({@link AdvancedFactoryGauge#lootTier}). This swaps the loot table's gauge for that
 * tier's item when it isn't Create's. Applied to {@code create:blocks/factory_gauge} (see
 * data/createevenmorerecipes/loot_modifiers).
 */
public class TieredGaugeLootModifier extends LootModifier {

    public static final MapCodec<TieredGaugeLootModifier> CODEC = RecordCodecBuilder.mapCodec(
        instance -> codecStart(instance).apply(instance, TieredGaugeLootModifier::new));

    public TieredGaugeLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!(context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof FactoryPanelBlockEntity be))
            return loot;
        GaugeTier tier = AdvancedFactoryGauge.lootTier(AdvancedFactoryGauge.countPanels(be));
        Item item = tier == null ? null : tier.item();
        if (item == null)
            return loot;
        loot.replaceAll(stack -> AllBlocks.FACTORY_GAUGE.isIn(stack) ? new ItemStack(item, stack.getCount()) : stack);
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
