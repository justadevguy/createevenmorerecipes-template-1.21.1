package com.more_recipes.even_more_recipes.travel.flight;

import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Held while gliding: one burst of speed the way you look for {@value #COST} mB of fuel. */
public class GliderBoosterItem extends Item implements FlightTank.Holder {

    public static final int CAPACITY = 1000;
    public static final int COST = 100;
    public static final int COOLDOWN = 30;
    private static final double BOOST_SPEED = 1.6;

    public GliderBoosterItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int capacity() {
        return CAPACITY;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isFallFlying())
            return fail(level, player, stack, "createevenmorerecipes.flight.not_gliding");
        int cost = FlightTank.cost(stack, COST);
        if (!player.hasInfiniteMaterials() && FlightTank.amount(stack) < cost)
            return fail(level, player, stack, "createevenmorerecipes.flight.no_fuel");
        if (level.isClientSide) {
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.add(player.getLookAngle().scale(BOOST_SPEED).subtract(motion).scale(0.75)));
        } else {
            if (!player.hasInfiniteMaterials())
                FlightTank.burn(stack, cost);
            ((ServerLevel) level).sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.3, player.getZ(),
                20, 0.2, 0.2, 0.2, 0.05);
            level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.8f, 0.8f);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static InteractionResultHolder<ItemStack> fail(Level level, Player player, ItemStack stack, String key) {
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable(key), true);
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return FlightTank.barWidth(stack, CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return FlightTank.BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        JetpackItem.appendFuel(stack, CAPACITY, tooltip);
    }
}
