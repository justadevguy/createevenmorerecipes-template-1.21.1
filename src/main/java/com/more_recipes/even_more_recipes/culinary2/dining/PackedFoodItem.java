package com.more_recipes.even_more_recipes.culinary2.dining;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.culinary.eating.FoodEvents;
import com.more_recipes.even_more_recipes.frontier2.gear.PouchItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Lunch Box, the Thermos and the Picnic Basket (Culinary II chat 5): a {@link PouchItem} that only takes food, drinks or both.
 * Sneak + right click opens the box (a vanilla chest screen); a plain right click eats or drinks the first thing inside, one at a time,
 * exactly as if you held it (its own eating time, effects and returned bottle or bowl), and counts for Well Fed, the Food Journal
 * and the Balanced Diet. The contents live in the {@code container} component: nothing ticks, nothing is scanned.
 */
public class PackedFoodItem extends PouchItem {

    /** What a box accepts. */
    public enum Kind {
        FOOD, DRINK, BOTH;

        boolean takes(ItemStack stack) {
            if (!stack.has(DataComponents.FOOD))
                return false;
            boolean drink = stack.getUseAnimation() == UseAnim.DRINK;
            return this == BOTH || (this == DRINK) == drink;
        }
    }

    private final Kind kind;

    public PackedFoodItem(Properties properties, int rows, Kind kind) {
        super(properties, rows, false);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public boolean accepts(ItemStack stack) {
        if (stack.isEmpty())
            return true;
        return !(stack.getItem() instanceof PouchItem) && kind.takes(stack);
    }

    /** Index of the first stack inside the box that can be eaten, or -1. */
    private int firstIndex(ItemStack box) {
        List<ItemStack> items = read(box, size());
        for (int i = 0; i < items.size(); i++)
            if (!items.get(i).isEmpty())
                return i;
        return -1;
    }

    private ItemStack first(ItemStack box) {
        int index = firstIndex(box);
        return index < 0 ? ItemStack.EMPTY : read(box, size()).get(index);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack box = player.getItemInHand(hand);
        ItemStack inside = first(box);
        if (player.isShiftKeyDown() || inside.isEmpty())
            return super.use(level, player, hand);
        FoodProperties food = inside.get(DataComponents.FOOD);
        if (food != null && !player.canEat(food.canAlwaysEat()))
            return InteractionResultHolder.fail(box);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(box);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack box) {
        ItemStack inside = first(box);
        return inside.isEmpty() ? UseAnim.NONE : inside.getUseAnimation();
    }

    @Override
    public int getUseDuration(ItemStack box, LivingEntity entity) {
        ItemStack inside = first(box);
        return inside.isEmpty() ? 0 : inside.getUseDuration(entity);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack box, Level level, LivingEntity entity) {
        List<ItemStack> items = read(box, size());
        int index = firstIndex(box);
        if (index < 0)
            return box;
        ItemStack inside = items.get(index);
        ItemStack single = inside.copyWithCount(1);
        ItemStack eaten = single.copy();
        ItemStack remainder = single.finishUsingItem(level, entity);
        inside.shrink(1);
        write(box, items);
        if (!level.isClientSide && entity instanceof Player player) {
            // a returned bowl or bottle (the eaten stack is used up, anything left that is not the food itself is a container)
            if (!remainder.isEmpty() && !ItemStack.isSameItemSameComponents(remainder, eaten) && !player.hasInfiniteMaterials())
                ItemHandlerHelper.giveItemToPlayer(player, remainder);
            if (player instanceof ServerPlayer serverPlayer) {
                FoodEvents.record(serverPlayer, eaten);
                com.more_recipes.even_more_recipes.culinary2.industrial.Industrial.onEaten(serverPlayer, eaten);
            }
        }
        return box;
    }

    @Override
    public void appendHoverText(ItemStack box, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int count = 0;
        List<Component> lines = new ArrayList<>();
        for (ItemStack stack : read(box, size()))
            if (!stack.isEmpty()) {
                count += stack.getCount();
                if (lines.size() < 4)
                    lines.add(Component.literal(stack.getCount() + " x ").append(stack.getHoverName()).withStyle(ChatFormatting.GRAY));
            }
        tooltip.add(Component.translatable("createevenmorerecipes.packed.contents", count).withStyle(ChatFormatting.GRAY));
        tooltip.addAll(lines);
        tooltip.add(Component.translatable("createevenmorerecipes.packed.hint." + kind.name().toLowerCase()).withStyle(ChatFormatting.DARK_GRAY));
    }
}
