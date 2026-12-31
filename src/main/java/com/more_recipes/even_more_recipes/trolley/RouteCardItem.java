package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * A Route Card: a list of up to {@value RouteData#MAX_STOPS} stops. Sneak + use on a station, depot, buffer or Waypoint
 * Post adds it as the next stop; use (no sneaking) on a stop that is already on the card cycles that stop's condition
 * ({@link StopConditions}); use in the air switches Loop / One way; sneak + use in the air clears the card. A card
 * is put on a trolley at an anvil ({@link TrolleyUpgradeEvents}) or into a Timetable Depot.
 */
public class RouteCardItem extends Item {

    public RouteCardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player == null || !(level.getBlockEntity(context.getClickedPos()) instanceof RailPartBlockEntity part) || !part.isStop())
            return InteractionResult.PASS;
        if (!player.isShiftKeyDown())
            return cycleCondition(context, player, level);
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack stack = context.getItemInHand();
        RouteData data = RouteCards.dataOf(stack);
        RouteData.Stop stop = Routes.stopOf(part);
        if (data.stops().size() >= RouteData.MAX_STOPS) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.route.full", RouteData.MAX_STOPS), true);
        } else if (!data.isEmpty() && data.stops().get(data.stops().size() - 1).pos().equals(stop.pos())) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.route.same"), true);
        } else {
            RouteData updated = data.withStop(stop);
            // A stack of cards: split one off so only it changes.
            ItemStack target = stack.getCount() > 1 ? stack.split(1) : stack;
            target.set(Trolleys.ROUTE.get(), updated);
            if (target != stack && !player.getInventory().add(target))
                player.drop(target, false);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.route.added", updated.stops().size(),
                RouteCards.describe(stop)), true);
        }
        return InteractionResult.SUCCESS;
    }

    /** Use on a stop that is on the card: its condition moves on one step (see {@link StopConditions}). */
    private static InteractionResult cycleCondition(UseOnContext context, Player player, Level level) {
        ItemStack stack = context.getItemInHand();
        RouteData data = RouteCards.dataOf(stack);
        int found = -1;
        for (int i = data.stops().size() - 1; i >= 0 && found < 0; i--)
            if (data.stops().get(i).pos().equals(context.getClickedPos()))
                found = i;
        if (found < 0)
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        RouteData.Stop stop = StopConditions.cycle(data.stops().get(found));
        ItemStack target = stack.getCount() > 1 ? stack.split(1) : stack;
        target.set(Trolleys.ROUTE.get(), data.withStopAt(found, stop));
        if (target != stack && !player.getInventory().add(target))
            player.drop(target, false);
        Component condition = StopConditions.describe(stop);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.route.condition", found + 1,
            condition == null ? Component.translatable("createevenmorerecipes.trolley.cond.none") : condition), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide)
            return InteractionResultHolder.success(stack);
        ItemStack target = stack.getCount() > 1 ? stack.split(1) : stack;
        RouteData data = RouteCards.dataOf(target);
        if (player.isShiftKeyDown()) {
            target.remove(Trolleys.ROUTE.get());
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.route.cleared"), true);
        } else {
            target.set(Trolleys.ROUTE.get(), data.withLoop(!data.loop()));
            player.displayClientMessage(Component.translatable(data.loop() ? "createevenmorerecipes.trolley.route.oneway"
                : "createevenmorerecipes.trolley.route.loop"), true);
        }
        if (target != stack && !player.getInventory().add(target))
            player.drop(target, false);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        RouteData data = Routes.of(stack);
        if (data == null || data.isEmpty()) {
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.route.blank").withStyle(ChatFormatting.GRAY));
            return;
        }
        RouteCards.appendRoute(tooltip, data, false);
    }
}
