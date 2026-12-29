package com.more_recipes.even_more_recipes.court;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EvokerFangs;

/** What the relic staves do (the "fangs" and "ward" actions of gear_table.py). */
public final class CourtMagic {

    /** The Court, casters and vexes: what Hexbane and salt hit harder. */
    public static final TagKey<EntityType<?>> HEXBANE = TagKey.create(Registries.ENTITY_TYPE,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "hexbane"));

    private CourtMagic() {}

    public static void fangs(ServerLevel level, LivingEntity user, int length) {
        float yaw = user.getYRot() * Mth.DEG_TO_RAD;
        double x = -Mth.sin(yaw), z = Mth.cos(yaw);
        for (int i = 0; i < length; i++) {
            double far = 1.25 * (i + 1);
            BlockPos ground = ground(level, BlockPos.containing(user.getX() + x * far, user.getY() + 1, user.getZ() + z * far));
            if (ground != null)
                level.addFreshEntity(new EvokerFangs(level, user.getX() + x * far, ground.getY(), user.getZ() + z * far,
                    (float) Math.atan2(z, x), i, user));
        }
        level.playSound(null, user.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1f, 1f);
    }

    /** The first place to stand at or below {@code from}, up to three blocks down. */
    private static BlockPos ground(ServerLevel level, BlockPos from) {
        for (int i = 0; i < 5; i++) {
            BlockPos pos = from.below(i);
            if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)
                && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty())
                return pos;
        }
        return null;
    }

    public static void ward(ServerLevel level, LivingEntity user, int radius) {
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, user.getBoundingBox().inflate(radius),
                other -> other != user && other.isAlive() && !(other instanceof Player) && !BoundVex.isBound(other))) {
            other.knockback(1.4, user.getX() - other.getX(), user.getZ() - other.getZ());
            other.hurtMarked = true;
        }
        user.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 8 * 20, 1));
        user.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 20, 1));
        level.sendParticles(ParticleTypes.ENCHANT, user.getX(), user.getY(0.6), user.getZ(), 80, radius / 2.0, 0.8, radius / 2.0, 0.2);
        level.playSound(null, user.blockPosition(), SoundEvents.EVOKER_PREPARE_WOLOLO, SoundSource.PLAYERS, 1f, 1.3f);
    }
}
