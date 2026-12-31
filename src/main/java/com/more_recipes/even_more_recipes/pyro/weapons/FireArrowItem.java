package com.more_recipes.even_more_recipes.pyro.weapons;

import java.util.List;

import com.more_recipes.even_more_recipes.pyro.Ignition;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

/**
 * A vanilla {@link Arrow} that is already burning when it leaves (so it sets what it hits alight and lights TNT and campfires). The Fire
 * Arrow also sets targets alight for longer and lights whatever {@link Ignition} can where it lands. Water puts both out.
 */
public class FireArrowItem extends ArrowItem {

    public static final int FIRE_ARROW_SECONDS = 8;
    private static final float ALIGHT_SECONDS = 100;

    public final boolean fire;

    public FireArrowItem(Properties properties, boolean fire) {
        super(properties);
        this.fire = fire;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, ItemStack weapon) {
        AbstractArrow arrow = super.createArrow(level, ammo, shooter, weapon);
        arrow.igniteForSeconds(ALIGHT_SECONDS);
        return arrow;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        Projectile projectile = super.asProjectile(level, pos, stack, direction);
        projectile.igniteForSeconds(ALIGHT_SECONDS);
        return projectile;
    }

    @Override
    public boolean isInfinite(ItemStack ammo, ItemStack bow, LivingEntity livingEntity) {
        return false;
    }

    public static void onImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof Arrow arrow) || arrow.level().isClientSide || !arrow.isOnFire()
            || !(arrow.getPickupItemStackOrigin().getItem() instanceof FireArrowItem item) || !item.fire)
            return;
        if (event.getRayTraceResult() instanceof EntityHitResult hit) {
            hit.getEntity().igniteForSeconds(FIRE_ARROW_SECONDS);
        } else if (event.getRayTraceResult() instanceof BlockHitResult hit
            && (arrow.getOwner() instanceof Player || arrow.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) {
            Player player = arrow.getOwner() instanceof Player p ? p : null;
            if ((player == null || player.mayBuild()) && Ignition.canLight(arrow.level(), hit.getBlockPos(), hit.getDirection(), player))
                Ignition.light(arrow.level(), hit.getBlockPos(), hit.getDirection(), player, 1.0f);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("createevenmorerecipes.pyro." + (fire ? "fire_arrow_hint" : "pitch_arrow_hint"))
            .withStyle(ChatFormatting.DARK_GREEN));
    }
}
