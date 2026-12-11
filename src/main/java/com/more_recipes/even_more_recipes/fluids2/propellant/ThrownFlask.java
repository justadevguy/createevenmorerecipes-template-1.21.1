package com.more_recipes.even_more_recipes.fluids2.propellant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

/**
 * The entity thrown by a {@link FlaskItem}. On landing: Incendiary Flask and Fire Pot set the living entities around on
 * fire (5x5x3 for 8 s / 7x7x3 for 12 s) and place fire on the ground only while mob griefing is on; the Smoke Canister
 * leaves a 10 s smoke cloud ({@link SmokeClouds}); the Flare Cartridge lights a short-lived flare and makes the
 * entities around glow. It never explodes.
 */
public class ThrownFlask extends ThrowableItemProjectile {

    public ThrownFlask(EntityType<? extends ThrownFlask> type, Level level) {
        super(type, level);
    }

    public ThrownFlask(Level level, LivingEntity owner) {
        super(Propellants.FLASK.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Propellants.INCENDIARY_FLASK.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel server) || !(getItem().getItem() instanceof FlaskItem flask))
            return;
        BlockPos at = BlockPos.containing(result.getLocation());
        switch (flask.kind()) {
            case INCENDIARY -> burn(server, at, 2, 8);
            case FIRE_POT -> burn(server, at, 3, 12);
            case SMOKE -> smoke(server);
            case FLARE -> flare(server, at);
        }
        server.sendParticles(ParticleTypes.POOF, getX(), getY(), getZ(), 8, 0.2, 0.2, 0.2, 0.02);
        discard();
    }

    private void burn(ServerLevel server, BlockPos at, int radius, int seconds) {
        AABB box = new AABB(at).inflate(radius, 1.5, radius);
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, box))
            target.igniteForSeconds(seconds);
        if (!server.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))
            return;
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-radius, -1, -radius), at.offset(radius, 1, radius)))
            if (server.random.nextInt(3) == 0 && BaseFireBlock.canBePlacedAt(server, pos, net.minecraft.core.Direction.UP))
                server.setBlockAndUpdate(pos, BaseFireBlock.getState(server, pos));
    }

    private void smoke(ServerLevel server) {
        AreaEffectCloud cloud = new AreaEffectCloud(server, getX(), getY(), getZ());
        cloud.setRadius(3f);
        cloud.setDuration(200);
        cloud.setRadiusPerTick(0f);
        cloud.setParticle(ParticleTypes.LARGE_SMOKE);
        cloud.addTag(SmokeClouds.TAG);
        server.addFreshEntity(cloud);
    }

    private void flare(ServerLevel server, BlockPos at) {
        BlockPos spot = server.getBlockState(at).canBeReplaced() ? at : at.above();
        if (server.getBlockState(spot).canBeReplaced())
            server.setBlockAndUpdate(spot, Propellants.SIGNAL_FLARE.get().defaultBlockState()
                .setValue(SignalFlareBlock.LONG, false));
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, new AABB(at).inflate(2.5)))
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 400));
    }
}
