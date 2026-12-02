package com.more_recipes.even_more_recipes.advanced_gauge;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Breaking a gauge block: Create's loot table drops one factory gauge (for one panel) and the block entity pops one
 * more per extra panel. FactoryPanelBlockEntityMixin makes the extras match the panels, leaving a normal panel for
 * the loot table when there is one. This swaps the loot table's gauge for an Advanced one when every panel is
 * advanced. Applied to {@code create:blocks/factory_gauge} (see data/createevenmorerecipes/loot_modifiers).
 */
public class AdvancedGaugeLootModifier extends LootModifier {

    public static final MapCodec<AdvancedGaugeLootModifier> CODEC = RecordCodecBuilder.mapCodec(
        instance -> codecStart(instance).apply(instance, AdvancedGaugeLootModifier::new));

    public AdvancedGaugeLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!(context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof FactoryPanelBlockEntity be))
            return loot;
        int[] counts = AdvancedFactoryGauge.countPanels(be);
        if (counts[0] > 0 || counts[1] == 0)
            return loot;
        loot.replaceAll(stack -> AllBlocks.FACTORY_GAUGE.isIn(stack)
            ? new ItemStack(CreateEvenMoreRecipes.ADVANCED_FACTORY_GAUGE.get(), stack.getCount()) : stack);
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
