package com.more_recipes.even_more_recipes.components.gadgets;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A handheld reader (Multimeter, Infrared Thermometer, Pressure Probe, Laser Rangefinder, Gyro Compass). Right-clicking a block
 * is handled by {@link ComponentGadgets#onRightClickBlock} (so it also works on machines that open a menu), which calls
 * {@link #readBlock} on the server; right-clicking the air calls {@link #readAir}. Every read sends chat lines to the one
 * player; nothing is stored, nothing is scanned, nothing ticks.
 */
public abstract class GadgetItem extends Item {

    /** Ticks between two reads (half a second): the lines are chat, so no spam. */
    public static final int COOLDOWN = 10;

    protected GadgetItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** Server: the player right-clicked {@code pos} on {@code face}. */
    protected abstract void readBlock(ServerPlayer player, ServerLevel level, BlockPos pos, Direction face, BlockState state);

    /** Server: the player right-clicked the air. Default: nothing. */
    protected void readAir(ServerPlayer player, ServerLevel level) {}

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this))
            return InteractionResultHolder.fail(stack);
        if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer) {
            player.getCooldowns().addCooldown(this, COOLDOWN);
            readAir(serverPlayer, server);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    protected static void say(ServerPlayer player, Component line) {
        player.sendSystemMessage(line);
    }

    protected static void say(ServerPlayer player, List<Component> lines) {
        lines.forEach(player::sendSystemMessage);
    }

    /** "label: value" with a grey label and a gold value. */
    protected static Component line(String key, Object... args) {
        return Component.translatable(key, args).withStyle(ChatFormatting.GRAY);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
