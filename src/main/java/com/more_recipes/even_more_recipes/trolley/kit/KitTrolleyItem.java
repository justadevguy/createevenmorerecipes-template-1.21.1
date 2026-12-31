package com.more_recipes.even_more_recipes.trolley.kit;

import com.more_recipes.even_more_recipes.trolley.RailTier;
import com.more_recipes.even_more_recipes.trolley.TrolleyItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;

/** A trolley of a generated line: its own slots, rail tier and speed, and perhaps only one kind of cargo. */
public class KitTrolleyItem extends TrolleyItem {

    private final String only;

    /** @param only "" for anything, "#ns:tag" or "ns:item" */
    public KitTrolleyItem(Properties properties, int slots, RailTier minTier, float speedFactor, String only) {
        super(properties, slots, minTier, speedFactor, Kind.GENERAL);
        this.only = only;
    }

    @Override
    public boolean accepts(ItemStack stack) {
        if (!super.accepts(stack))
            return false;
        if (only.isEmpty())
            return true;
        if (only.startsWith("#"))
            return stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(only.substring(1))));
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.parse(only));
    }
}
