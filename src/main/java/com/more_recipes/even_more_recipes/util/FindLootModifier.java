package com.more_recipes.even_more_recipes.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/** Adds one of our finds to a loot table (chest, block, mob), or takes the place of its loot ({@code replace}: digging, fishing). */
public class FindLootModifier extends LootModifier {

    public static final MapCodec<FindLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).and(instance.group(
        BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(m -> m.item),
        Codec.INT.optionalFieldOf("max", 1).forGetter(m -> m.max),
        Codec.BOOL.optionalFieldOf("replace", false).forGetter(m -> m.replace))).apply(instance, FindLootModifier::new));

    private final Item item;
    private final int max;
    private final boolean replace;

    public FindLootModifier(LootItemCondition[] conditions, Item item, int max, boolean replace) {
        super(conditions);
        this.item = item;
        this.max = max;
        this.replace = replace;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (replace)
            loot.clear();
        loot.add(new ItemStack(item, 1 + context.getRandom().nextInt(max)));
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
