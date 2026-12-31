package com.more_recipes.even_more_recipes.trolley.kit;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.trolley.TankerTrolleyItem;
import com.more_recipes.even_more_recipes.trolley.TrolleyItem;
import com.more_recipes.even_more_recipes.trolley.TrolleyPaint;
import com.simibubi.create.content.logistics.box.PackageItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** What a passing trolley is asked by a generated switch or control part: one word of tools/tables/trolleys_table.py, "!" turns it round. */
public final class CargoRule {

    private final String rule;
    private final boolean not;

    public CargoRule(String text) {
        not = text.startsWith("!");
        rule = not ? text.substring(1) : text;
    }

    public boolean test(ItemStack trolley, boolean powered) {
        return matches(trolley, powered) != not;
    }

    private boolean matches(ItemStack trolley, boolean powered) {
        return switch (rule) {
            case "any" -> true;
            case "powered" -> powered;
            case "empty" -> TrolleyItem.isEmpty(trolley);
            case "full" -> TrolleyItem.isFull(trolley);
            case "fluid" -> TankerTrolleyItem.is(trolley);
            case "packages" -> TrolleyItem.cargo(trolley).stream().anyMatch(PackageItem::isPackage);
            case "painted" -> TrolleyPaint.dyeOf(trolley) != null;
            case "priority" -> TrolleyItem.priorityOf(trolley) > 0;
            case "addressed" -> !TrolleyItem.address(trolley).isEmpty();
            default -> named(trolley);
        };
    }

    private boolean named(ItemStack trolley) {
        if (rule.startsWith("trolley:"))
            return BuiltInRegistries.ITEM.getKey(trolley.getItem()).equals(id(rule.substring(8)));
        if (rule.startsWith("#")) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(rule.substring(1)));
            return TrolleyItem.cargo(trolley).stream().anyMatch(stack -> stack.is(tag));
        }
        ResourceLocation wanted = ResourceLocation.parse(rule);
        return TrolleyItem.cargo(trolley).stream()
            .anyMatch(stack -> !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(wanted));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}
