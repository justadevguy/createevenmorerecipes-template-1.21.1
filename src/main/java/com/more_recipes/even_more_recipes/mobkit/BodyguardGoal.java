package com.more_recipes.even_more_recipes.mobkit;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import net.minecraft.world.phys.Vec3;

/**
 * ("bodyguard", radius): stands between the nearest caster and whoever it fights, and lends that caster resistance. Once the
 * enemy is close to the caster it lets go, so the melee goal takes over.
 */
final class BodyguardGoal extends Goal {
    private static final double CLOSE = 6.0;
    private final Mob mob;
    private final double radius;
    private Mob ward;
    private int wait;

    BodyguardGoal(Mob mob, double radius) {
        this.mob = mob;
        this.radius = radius;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--wait > 0)
            return ward != null && holds();
        wait = 10;
        ward = mob.level().getEntitiesOfClass(SpellcasterIllager.class, mob.getBoundingBox().inflate(radius),
                other -> other != mob && other.isAlive()).stream()
            .min(Comparator.comparingDouble(other -> other.distanceToSqr(mob))).orElse(null);
        if (ward != null)
            ward.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40));
        return holds();
    }

    private boolean holds() {
        LivingEntity target = mob.getTarget();
        return ward != null && ward.isAlive() && target != null && target.isAlive()
            && SableCompat.distanceSqr(mob.level(), target.position(), ward.position()) > CLOSE * CLOSE;
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null || ward == null)
            return;
        mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (mob.tickCount % 5 == 0) {
            Vec3 spot = ward.position().add(target.position().subtract(ward.position()).multiply(1, 0, 1).normalize().scale(2));
            mob.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.15);
        }
    }
}
