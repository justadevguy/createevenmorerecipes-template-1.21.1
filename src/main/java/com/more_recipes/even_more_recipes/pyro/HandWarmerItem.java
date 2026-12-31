package com.more_recipes.even_more_recipes.pyro;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/**
 * The Hand Warmer: a pocket iron tin with a slow coal core. Hold it (hotbar or off hand) and, while it has warmth left, it keeps the
 * {@link Warmth} effect on you. Refuel by right-clicking with a fuel in the other hand: every burn tick of the fuel gives
 * {@value #WARMTH_PER_BURN} warmth ticks, up to {@value #CAPACITY} (20 minutes). The charge is {@code Warmth} in the custom data.
 */
public class HandWarmerItem extends Item {

    public static final int CAPACITY = 24000;
    public static final int WARMTH_PER_BURN = 4;
    private static final int INTERVAL = 20;
    private static final String KEY = "Warmth";

    public HandWarmerItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static int warmth(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : data.copyTag().getInt(KEY);
    }

    private static void setWarmth(ItemStack stack, int warmth) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putInt(KEY, Math.max(0, Math.min(CAPACITY, warmth)));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack warmer = player.getItemInHand(hand);
        ItemStack fuel = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        int burn = PyroFuels.burnTime(fuel);
        if (burn <= 0 || fuel.hasCraftingRemainingItem() || warmth(warmer) >= CAPACITY)
            return InteractionResultHolder.pass(warmer);
        if (!level.isClientSide) {
            setWarmth(warmer, warmth(warmer) + burn * WARMTH_PER_BURN);
            if (!player.getAbilities().instabuild)
                fuel.shrink(1);
            level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.4f, 1.4f);
        }
        return InteractionResultHolder.sidedSuccess(warmer, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player) || slot > 8
            || (player.tickCount + slot) % INTERVAL != 0)
            return;
        int warmth = warmth(stack);
        if (warmth <= 0)
            return;
        Warmth.give(player);
        setWarmth(stack, warmth - INTERVAL);
    }

    /** The charge changes every second: without this a held warmer would bob each time. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(oldStack.getItem());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return warmth(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13f * warmth(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xE8803A;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int seconds = warmth(stack) / 20;
        tooltip.add(Component.translatable("createevenmorerecipes.pyro.hand_warmer.charge", seconds / 60, String.format("%02d", seconds % 60))
            .withStyle(ChatFormatting.GOLD));
    }
}
