package com.more_recipes.even_more_recipes.culinary.parlour;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * A Sundae or Banana Split. The stack carries its parts ({@code minecraft:container}) and its own food value
 * ({@code minecraft:food}): two thirds of the scoops' nutrition plus 2 per different topping (a split adds 3 for the banana),
 * 18 at most. Three different scoops and two different toppings make it Perfect (richer saturation). A sundae leaves its glass.
 */
public class SundaeItem extends Item {

    public static final int MAX_NUTRITION = 18;

    public SundaeItem(Properties properties) {
        super(properties);
    }

    /** {@code parts}: the vessel first, then scoops and toppings. */
    public static ItemStack build(List<ItemStack> parts) {
        boolean split = parts.get(0).is(Parlour.BANANA);
        List<ItemStack> contents = parts.subList(1, parts.size());
        int scoopFood = 0;
        for (ItemStack part : contents) {
            FoodProperties food = part.get(DataComponents.FOOD);
            if (part.is(Parlour.SCOOPS) && food != null)
                scoopFood += food.nutrition();
        }
        int nutrition = Math.min(MAX_NUTRITION,
            scoopFood * 2 / 3 + (int) different(contents, false) * 2 + (split ? 3 : 0));
        FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition)
            .saturationModifier(perfect(contents) ? 0.8f : 0.5f);
        if (!split)
            food.usingConvertsTo(Parlour.SUNDAE_GLASS.get());
        ItemStack out = new ItemStack(split ? Parlour.BANANA_SPLIT.get() : Parlour.SUNDAE.get());
        out.set(DataComponents.FOOD, food.build());
        out.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
        return out;
    }

    private static long different(List<ItemStack> parts, boolean scoop) {
        return parts.stream().filter(p -> p.is(scoop ? Parlour.SCOOPS : Parlour.TOPPINGS)).map(ItemStack::getItem).distinct().count();
    }

    private static boolean perfect(List<ItemStack> parts) {
        return different(parts, true) >= 3 && different(parts, false) >= 2;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null)
            return;
        List<ItemStack> parts = contents.stream().toList();
        for (ItemStack part : parts)
            tooltip.add(Component.literal("- ").append(part.getHoverName()).withStyle(ChatFormatting.GRAY));
        if (perfect(parts))
            tooltip.add(Component.translatable("createevenmorerecipes.sundae.perfect").withStyle(ChatFormatting.GOLD));
    }
}
