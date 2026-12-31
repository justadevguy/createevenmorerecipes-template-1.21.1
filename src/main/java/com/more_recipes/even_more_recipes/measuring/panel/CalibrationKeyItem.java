package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.List;

import com.more_recipes.even_more_recipes.measuring.panel.client.CalibrationScreen;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Links sources to panels. Click a source to pick it up, then a panel slot to put it there; name the key in an anvil
 * to label the slot with that name. Sneak-click a linked slot to set its label and scale, or to unlink it.
 */
public class CalibrationKeyItem extends Item {

    private static final String KEY = "createevenmorerecipes.panel.key.";

    public CalibrationKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null)
            return InteractionResult.PASS;
        InteractionResult done = InteractionResult.sidedSuccess(level.isClientSide);
        if (level.getBlockEntity(pos) instanceof PanelBlockEntity panel && panel.slots() > 0) {
            Direction facing = panel.getBlockState().getValue(PanelBlock.FACING);
            if (context.getClickedFace() != facing)
                return InteractionResult.PASS;
            int slot = slotAt(panel, facing, context.getClickLocation());
            GlobalPos target = stack.get(Panels.LINK_TARGET.get());
            if (player.isShiftKeyDown()) {
                if (level.isClientSide && panel.link(slot) != null)
                    CalibrationScreen.open(pos, slot);
                return done;
            }
            if (!level.isClientSide) {
                if (target == null)
                    message(player, "empty");
                else if (target.dimension() != level.dimension() || target.pos().equals(pos))
                    message(player, "invalid");
                else {
                    Component name = stack.get(DataComponents.CUSTOM_NAME);
                    panel.setLink(slot, Link.of(target.pos(), name == null ? "" : name.getString()));
                    message(player, "linked", slot + 1);
                }
            }
            return done;
        }
        if (!Readings.readable(level, pos))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            stack.set(Panels.LINK_TARGET.get(), GlobalPos.of(level.dimension(), pos.immutable()));
            message(player, "picked", level.getBlockState(pos).getBlock().getName());
        }
        return done;
    }

    private static int slotAt(PanelBlockEntity panel, Direction facing, Vec3 click) {
        Vec3 offset = click.subtract(Vec3.atCenterOf(panel.getBlockPos()));
        Direction right = facing.getCounterClockWise();
        float u = (float) (offset.x * right.getStepX() + offset.z * right.getStepZ()) + .5f;
        float v = .5f - (float) offset.y;
        return Math.max(0, Math.min(panel.slots() - 1, panel.slotAt(clamp(u), clamp(v))));
    }

    private static float clamp(float value) {
        return Math.max(0, Math.min(.999f, value));
    }

    private static void message(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(KEY + key, args), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos target = stack.get(Panels.LINK_TARGET.get());
        if (target != null)
            tooltip.add(Component.translatable(KEY + "holding", target.pos().getX(), target.pos().getY(),
                target.pos().getZ()).withStyle(ChatFormatting.GRAY));
    }
}
