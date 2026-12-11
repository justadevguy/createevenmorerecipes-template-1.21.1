package com.more_recipes.even_more_recipes.homestead.prospecting;

import com.more_recipes.even_more_recipes.homestead.HomesteadAdvancements;
import com.more_recipes.even_more_recipes.homestead.materials.HomesteadMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;

/**
 * Handheld panning tool: use while standing in or looking at water with gravel, sand, mud, clay,
 * or paydirt in the offhand. Yields nuggets only (strictly respects the no-infinite-metal cap).
 */
public class ProspectingPanItem extends Item {

    public ProspectingPanItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack pan = player.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack material = player.getItemInHand(otherHand);

        boolean validMat = material.is(Items.GRAVEL) || material.is(Items.SAND)
            || material.is(Items.MUD) || material.is(Items.CLAY)
            || material.is(HomesteadMaterials.PAYDIRT.get());
        if (!validMat) {
            return InteractionResultHolder.pass(pan);
        }

        BlockPos feet = player.blockPosition();
        boolean inWater = player.isInWater()
            || level.getFluidState(feet).is(Fluids.WATER)
            || level.getFluidState(feet.below()).is(Fluids.WATER);
        if (!inWater) {
            return InteractionResultHolder.pass(pan);
        }

        if (!level.isClientSide) {
            if (!player.isCreative()) {
                material.shrink(1);
                pan.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            ItemStack reward = rollReward(level.random, material);
            if (!reward.isEmpty() && !player.getInventory().add(reward)) {
                player.drop(reward, false);
            }
            level.playSound(null, feet, SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.7f, 1.2f);
            if (player instanceof ServerPlayer sp) {
                HomesteadAdvancements.PANNING_STRIKE.get().trigger(sp);
            }
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.sidedSuccess(pan, level.isClientSide);
    }

    private static ItemStack rollReward(RandomSource rng, ItemStack input) {
        float r = rng.nextFloat();
        if (input.is(HomesteadMaterials.PAYDIRT.get())) {
            if (r < 0.35f) return new ItemStack(Items.IRON_NUGGET);
            if (r < 0.60f) return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", "copper_nugget")));
            if (r < 0.78f) return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", "zinc_nugget")));
            if (r < 0.90f) return new ItemStack(Items.GOLD_NUGGET);
            return new ItemStack(Items.FLINT);
        }
        if (r < 0.25f) return new ItemStack(Items.FLINT);
        if (r < 0.45f) return new ItemStack(HomesteadMaterials.RIVER_SILT.get());
        if (r < 0.60f) return new ItemStack(HomesteadMaterials.PAYDIRT.get());
        if (r < 0.72f) return new ItemStack(Items.CLAY_BALL);
        if (r < 0.84f) return new ItemStack(Items.IRON_NUGGET);
        if (r < 0.92f) return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", "copper_nugget")));
        if (r < 0.96f) return new ItemStack(Items.GOLD_NUGGET);
        return ItemStack.EMPTY;
    }
}
