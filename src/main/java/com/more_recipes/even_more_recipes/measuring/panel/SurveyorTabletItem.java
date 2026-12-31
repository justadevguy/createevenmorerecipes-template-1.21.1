package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
 * Reads many sources at once, from anywhere in their dimension. Click a source to add or remove it, use it in the air
 * to list every reading, sneak-use in the air to forget them.
 */
public class SurveyorTabletItem extends Item {

    public static final int MAX = 8;
    private static final String KEY = "createevenmorerecipes.panel.tablet.";

    public SurveyorTabletItem(Properties properties) {
        super(properties);
    }

    private static List<GlobalPos> targets(ItemStack stack) {
        return stack.getOrDefault(Panels.SURVEY_TARGETS.get(), List.of());
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null || !Readings.readable(level, pos))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            GlobalPos here = GlobalPos.of(level.dimension(), pos.immutable());
            List<GlobalPos> list = new ArrayList<>(targets(stack));
            Component name = level.getBlockState(pos).getBlock().getName();
            if (list.remove(here))
                message(player, "removed", name, list.size(), MAX);
            else if (list.size() >= MAX)
                message(player, "full", MAX);
            else {
                list.add(here);
                message(player, "added", name, list.size(), MAX);
            }
            stack.set(Panels.SURVEY_TARGETS.get(), List.copyOf(list));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            List<GlobalPos> list = targets(stack);
            if (list.isEmpty())
                message(player, "empty");
            else if (player.isShiftKeyDown()) {
                stack.remove(Panels.SURVEY_TARGETS.get());
                message(player, "cleared");
            } else
                list.forEach(target -> player.sendSystemMessage(report(server, target)));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static Component report(ServerLevel server, GlobalPos target) {
        ServerLevel there = server.getServer().getLevel(target.dimension());
        BlockPos pos = target.pos();
        Reading reading = there == server ? Readings.read(server, pos) : null;
        Component name = reading == null ? Component.translatable(KEY + "offline")
            : server.getBlockState(pos).getBlock().getName();
        String value = reading == null ? "--" : reading.readout().replace("\n", " / ");
        if (value.isEmpty() && reading != null)
            value = String.valueOf(reading.comparator());
        return Component.translatable(KEY + "line", name, pos.getX(), pos.getY(), pos.getZ(),
            Component.literal(value).withStyle(ChatFormatting.GOLD));
    }

    private static void message(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(KEY + key, args), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(KEY + "holding", targets(stack).size(), MAX).withStyle(ChatFormatting.GRAY));
    }
}
