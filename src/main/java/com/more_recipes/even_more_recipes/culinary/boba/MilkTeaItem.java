package com.more_recipes.even_more_recipes.culinary.boba;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * A Milk Tea made at the Milk Tea Bar. The stack carries its parts ({@code minecraft:container}) and its own food value
 * ({@code minecraft:food}): the tea's nutrition plus 2 for milk, 2 per different topping and 1 for a sweetener, 16 at most,
 * with the tea's effects. Two different toppings and a sweetener make it Perfect. Sealed cups stack and drink faster.
 */
public class MilkTeaItem extends Item {

    public static final int MAX_NUTRITION = 16;

    private final boolean sealed;

    public MilkTeaItem(Properties properties, boolean sealed) {
        super(properties);
        this.sealed = sealed;
    }

    /** {@code parts}: the tea, the milk, then toppings and the sweetener. */
    public static ItemStack build(List<ItemStack> parts) {
        FoodProperties tea = parts.get(0).get(DataComponents.FOOD);
        long toppings = toppings(parts);
        int nutrition = Math.min(MAX_NUTRITION,
            (tea == null ? 2 : tea.nutrition()) + 2 + (int) toppings * 2 + (sweet(parts) ? 1 : 0));
        FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition)
            .saturationModifier(toppings >= 2 && sweet(parts) ? 0.8f : 0.5f).alwaysEdible();
        if (tea != null)
            for (FoodProperties.PossibleEffect effect : tea.effects())
                food.effect(effect::effect, effect.probability());
        ItemStack out = new ItemStack(Boba.MILK_TEA.get());
        out.set(DataComponents.FOOD, food.build());
        out.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(parts));
        return out;
    }

    /** The same drink under a lid. */
    public static ItemStack seal(ItemStack open) {
        ItemStack out = new ItemStack(Boba.SEALED_MILK_TEA.get());
        FoodProperties food = open.get(DataComponents.FOOD);
        if (food != null)
            out.set(DataComponents.FOOD, new FoodProperties(food.nutrition(), food.saturation(), food.canAlwaysEat(),
                1.0f, food.usingConvertsTo(), food.effects()));
        ItemContainerContents contents = open.get(DataComponents.CONTAINER);
        if (contents != null)
            out.set(DataComponents.CONTAINER, contents);
        return out;
    }

    private static long toppings(List<ItemStack> parts) {
        return parts.stream().filter(p -> p.is(Boba.PEARLS)).map(ItemStack::getItem).distinct().count();
    }

    private static boolean sweet(List<ItemStack> parts) {
        return parts.stream().anyMatch(p -> p.is(Boba.SWEETENERS));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null)
            return;
        List<ItemStack> parts = contents.stream().toList();
        for (ItemStack part : parts)
            tooltip.add(Component.literal("- ").append(part.getHoverName()).withStyle(ChatFormatting.GRAY));
        if (toppings(parts) >= 2 && sweet(parts))
            tooltip.add(Component.translatable("createevenmorerecipes.milk_tea.perfect").withStyle(ChatFormatting.GOLD));
        if (sealed)
            tooltip.add(Component.translatable("createevenmorerecipes.milk_tea.sealed").withStyle(ChatFormatting.AQUA));
    }
}
