package com.more_recipes.even_more_recipes.trades.fibre;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.fisher.FisherLoot;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * The Fishing Net: right-click water to sweep it. Every cast costs one durability, has a {@link #COOLDOWN} tick cooldown and
 * rolls the Mechanical Fisher's no-bait table ({@link FisherLoot}: fish, junk, treasure at 85 / 10 / 5).
 */
public class FishingNetItem extends Item {

    public static final int DURABILITY = 64;
    public static final int COOLDOWN = 40;

    public FishingNetItem(Properties properties) {
        super(properties.durability(DURABILITY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK || !level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER))
            return InteractionResultHolder.pass(stack);
        if (level instanceof ServerLevel server) {
            FisherLoot.Category category = FisherLoot.oddsFor(null).roll(server.random);
            List<ItemStack> loot = FisherLoot.roll(server, hit.getLocation(), category);
            for (ItemStack drop : loot) {
                if (!player.getInventory().add(drop))
                    player.drop(drop, false);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.PLAYERS, 0.6f, 1.0f);
            stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
