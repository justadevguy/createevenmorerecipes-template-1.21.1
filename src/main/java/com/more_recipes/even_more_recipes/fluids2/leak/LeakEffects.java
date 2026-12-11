package com.more_recipes.even_more_recipes.fluids2.leak;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.fluids2.Fluids2;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Fluid Expansion II X5 (Line 10): the leak effects of Ender Vapor and Dragon's Breath. {@code FluidDecay.vent} (the
 * existing gas leak code) calls {@link #apply} for every escaping gas; this map says what the fluid does. No mixin, no
 * block damage.
 * <ul>
 *   <li><b>Ender Vapor</b>: living entities within {@value #RADIUS} blocks teleport up to {@value #HOP} blocks to a safe
 *       spot (the chorus fruit rule), each at most once per 5 s.</li>
 *   <li><b>Dragon's Breath</b>: a lingering cloud (radius 3, 10 s, Instant Damage I every 2 s) with purple particles; one
 *       cloud per spot.</li>
 * </ul>
 */
public final class LeakEffects {

    public static final double RADIUS = 3;
    public static final int HOP = 6;
    public static final int COOLDOWN_TICKS = 100;
    public static final String CLOUD_TAG = "createevenmorerecipes_dragon_leak";
    private static final String HOP_KEY = "createevenmorerecipes_ender_hop";

    /** What a fluid does where it leaks. */
    @FunctionalInterface
    public interface LeakEffect {
        void leak(ServerLevel level, BlockPos pos);
    }

    private static final Map<Fluid, LeakEffect> EFFECTS = new HashMap<>();

    private LeakEffects() {}

    /** In {@code commonSetup}'s {@code enqueueWork}, when the fluids exist. */
    public static void init() {
        EFFECTS.put(Fluids2.ENDER_VAPOR.source().get(), LeakEffects::enderVapor);
        EFFECTS.put(Fluids2.ENDER_VAPOR.flowing().get(), LeakEffects::enderVapor);
        EFFECTS.put(Fluids2.DRAGONS_BREATH.source().get(), LeakEffects::dragonsBreath);
        EFFECTS.put(Fluids2.DRAGONS_BREATH.flowing().get(), LeakEffects::dragonsBreath);
    }

    /** Called from {@code FluidDecay.vent}. */
    public static void apply(ServerLevel level, BlockPos pos, FluidStack fluid) {
        if (EFFECTS.isEmpty())
            return;
        LeakEffect effect = EFFECTS.get(fluid.getFluid());
        if (effect != null)
            effect.leak(level, pos);
    }

    private static void enderVapor(ServerLevel level, BlockPos pos) {
        Vec3 centre = Vec3.atCenterOf(pos);
        level.sendParticles(ParticleTypes.PORTAL, centre.x, centre.y, centre.z, 12, 0.4, 0.4, 0.4, 0.3);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(RADIUS));
        long now = level.getGameTime();
        for (LivingEntity entity : entities) {
            if (SableCompat.distanceSqr(level, centre, entity.position()) > RADIUS * RADIUS)
                continue;
            long last = entity.getPersistentData().getLong(HOP_KEY);
            if (last != 0 && now - last < COOLDOWN_TICKS)
                continue;
            entity.getPersistentData().putLong(HOP_KEY, now);
            for (int attempt = 0; attempt < 16; attempt++) {
                double x = entity.getX() + (entity.getRandom().nextDouble() - 0.5) * 2 * HOP;
                double y = entity.getY() + entity.getRandom().nextInt(2 * HOP / 2 + 1) - HOP / 2;
                double z = entity.getZ() + (entity.getRandom().nextDouble() - 0.5) * 2 * HOP;
                if (entity.randomTeleport(x, y, z, true))
                    break;
            }
        }
    }

    private static void dragonsBreath(ServerLevel level, BlockPos pos) {
        AABB box = new AABB(pos).inflate(RADIUS);
        for (AreaEffectCloud cloud : level.getEntitiesOfClass(AreaEffectCloud.class, box))
            if (cloud.getTags().contains(CLOUD_TAG))
                return;
        AreaEffectCloud cloud = new AreaEffectCloud(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5);
        cloud.addTag(CLOUD_TAG);
        cloud.setParticle(ParticleTypes.DRAGON_BREATH);
        cloud.setRadius((float) RADIUS);
        cloud.setDuration(200);
        cloud.setWaitTime(0);
        cloud.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 0));
        net.minecraft.nbt.CompoundTag data = new net.minecraft.nbt.CompoundTag();
        cloud.saveWithoutId(data);
        data.putInt("ReapplicationDelay", 40);
        cloud.load(data);
        level.addFreshEntity(cloud);
    }
}
