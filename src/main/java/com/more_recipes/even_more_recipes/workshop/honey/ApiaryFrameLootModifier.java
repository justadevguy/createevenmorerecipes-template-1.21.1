package com.more_recipes.even_more_recipes.workshop.honey;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Breaking a beehive or bee nest that holds an Apiary Frame drops the frame too (the frame lives on the block entity,
 * which the loot context carries). Applied to the two hive loot tables (data/createevenmorerecipes/loot_modifiers).
 */
public class ApiaryFrameLootModifier extends LootModifier {

    public static final MapCodec<ApiaryFrameLootModifier> CODEC = RecordCodecBuilder.mapCodec(
        instance -> codecStart(instance).apply(instance, ApiaryFrameLootModifier::new));

    public ApiaryFrameLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof BeehiveBlockEntity hive && ApiaryFrames.hasFrame(hive))
            loot.add(new ItemStack(HoneyExtractors.APIARY_FRAME.get()));
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
