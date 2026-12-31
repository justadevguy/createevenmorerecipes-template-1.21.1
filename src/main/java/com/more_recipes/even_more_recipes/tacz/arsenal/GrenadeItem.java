package com.more_recipes.even_more_recipes.tacz.arsenal;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Throwable tactical grenade item.
 */
public class GrenadeItem extends Item {

    public enum GrenadeKind {
        FRAG("steel_frag_grenade", 50, 1.35f),
        THERMITE("blazesteel_thermite_grenade", 45, 1.3f),
        FLASHBANG("pewter_flashbang_grenade", 35, 1.45f),
        EMP("red_alloy_emp_grenade", 40, 1.4f),
        STICKY("sticky_steel_grenade", 60, 1.35f),
        DEMOLITION("hardened_demolition_charge", 70, 1.1f),
        // Armory update: filled at the Ordnance Filling Station (tacz/armory/)
        TEAR_GAS("tear_gas_grenade", 40, 1.35f),
        NAPALM("napalm_grenade", 45, 1.3f),
        SMOKE("smoke_grenade", 30, 1.4f),
        CLUSTER("cluster_grenade", 55, 1.3f),
        SHAPED_CHARGE("shaped_charge_grenade", 60, 1.35f),
        CONCUSSION("concussion_grenade", 35, 1.4f),
        // TaCZ Frontline: tacz/frontline/ (appended: ordinals are saved)
        MOLOTOV("molotov_cocktail", 80, 1.2f),
        PIPE_BOMB("pipe_bomb", 45, 1.25f),
        FROST("frost_grenade", 40, 1.35f),
        ACID("acid_grenade", 40, 1.35f),
        FLARE("flare_grenade", 20, 1.3f),
        THROWING_KNIFE("throwing_knife", 200, 1.8f),
        CALTROPS("caltrop_pouch", 30, 1.2f),
        // Deep Freeze: deepfreeze/DeepFreeze (appended: ordinals are saved)
        CRYO("cryo_grenade", 40, 1.35f);

        public final String id;
        public final int defaultFuse;
        public final float throwSpeed;

        /** True if it sticks to the block or mob it hits. */
        public boolean sticks() {
            return this == STICKY || this == SHAPED_CHARGE;
        }

        /** True if it detonates the tick after hitting a mob or block. */
        public boolean impact() {
            return this == MOLOTOV || this == THROWING_KNIFE;
        }

        /** Use cooldown in ticks. */
        public int cooldown() {
            return this == THROWING_KNIFE ? 6 : 15;
        }

        GrenadeKind(String id, int defaultFuse, float throwSpeed) {
            this.id = id;
            this.defaultFuse = defaultFuse;
            this.throwSpeed = throwSpeed;
        }
    }

    private final GrenadeKind kind;

    public GrenadeItem(GrenadeKind kind, Properties properties) {
        super(properties.stacksTo(16));
        this.kind = kind;
    }

    public GrenadeKind getKind() {
        return kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.7f, 0.7f + level.random.nextFloat() * 0.2f);
        if (!level.isClientSide) {
            ThrownGrenadeEntity entity = new ThrownGrenadeEntity(level, player, kind);
            entity.setItem(stack.copyWithCount(1));
            entity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, kind.throwSpeed, 1.0f);
            level.addFreshEntity(entity);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        player.getCooldowns().addCooldown(this, kind.cooldown());
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes." + kind.id));
    }
}
