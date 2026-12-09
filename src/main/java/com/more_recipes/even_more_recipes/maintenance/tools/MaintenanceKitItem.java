package com.more_recipes.even_more_recipes.maintenance.tools;

import java.util.List;

import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffItem;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Maintenance Kit: 9 slots of buff items (use in the air to open). Right-click a machine: for every channel it takes,
 * the best item in the kit that it accepts now is applied (one item per channel).
 */
public class MaintenanceKitItem extends Item implements MachineTool {

    public static final int SLOTS = 9;

    public MaintenanceKitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack kit = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            int held = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : -1;
            serverPlayer.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> new KitMenu(id, inventory, new KitContainer(kit), held, kit), kit.getHoverName()),
                buf -> buf.writeVarInt(held));
        }
        return InteractionResultHolder.sidedSuccess(kit, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return context.getPlayer() == null ? InteractionResult.PASS
            : useOnMachine(context.getLevel(), context.getClickedPos(), context.getItemInHand(), context.getPlayer());
    }

    @Override
    public InteractionResult useOnMachine(Level level, BlockPos pos, ItemStack kit, Player player) {
        NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        kit.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        int applied = 0;
        boolean any = false;
        for (BuffChannel channel : BuffChannel.VALUES) {
            BlockEntity be = MachineBuffs.targetAt(level, pos, channel);
            if (be == null)
                continue;
            int best = -1;
            BuffGrade bestGrade = null;
            for (int i = 0; i < SLOTS; i++) {
                if (!(items.get(i).getItem() instanceof BuffItem item) || item.grade().channel() != channel
                    || !MachineBuffs.canApply(be, item.grade()))
                    continue;
                if (bestGrade == null || better(item.grade(), bestGrade)) {
                    best = i;
                    bestGrade = item.grade();
                }
            }
            if (best < 0)
                continue;
            any = true;
            if (!level.isClientSide && ((BuffItem) items.get(best).getItem()).applyTo(level, pos, items.get(best), player)
                .consumesAction())
                applied++;
        }
        if (!any)
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        kit.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        player.displayClientMessage(Component.translatable("createevenmorerecipes.maintenance.kit.applied", applied)
            .withStyle(ChatFormatting.GOLD), true);
        return InteractionResult.CONSUME;
    }

    private static boolean better(BuffGrade a, BuffGrade b) {
        if (Math.abs(a.rank() - b.rank()) > 1e-4f)
            return a.rank() > b.rank();
        return a.ticks() > b.ticks();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int count = 0;
        for (ItemStack item : stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems())
            count += item.getCount();
        tooltip.add(Component.translatable("createevenmorerecipes.maintenance.kit.contents", count)
            .withStyle(ChatFormatting.GRAY));
    }
}
