package com.more_recipes.even_more_recipes.quartz.storm;

import java.util.Comparator;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Tesla Coil's work: while its shaft turns at {@value #MIN_RPM} RPM or more (and the network is not
 * overstressed), once every {@value #INTERVAL} ticks it zaps up to {@value #MAX_TARGETS} hostile mobs
 * ({@link Enemy}) within {@value #RANGE} blocks for {@value #DAMAGE} damage. One box query per zap, staggered by
 * position, and nothing at all while it is too slow. Mobs are found in world space: on a Sable sub-level the coil's
 * own position is projected out of the plot ({@link SableCompat}).
 */
public class TeslaCoilBlockEntity extends KineticBlockEntity {

    /** SU per RPM it adds to the network's load: 8 (512 SU at 64 RPM). */
    public static final int IMPACT = 8;
    public static final int MIN_RPM = 64;
    public static final int INTERVAL = 20;
    public static final int RANGE = 8;
    public static final int MAX_TARGETS = 3;
    public static final float DAMAGE = 4f;

    public TeslaCoilBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || (level.getGameTime() + worldPosition.asLong()) % INTERVAL != 0)
            return;
        if (Math.abs(getSpeed()) < MIN_RPM || overStressed)
            return;
        zap((ServerLevel) level);
    }

    private void zap(ServerLevel server) {
        Vec3 centre = Vec3.atCenterOf(worldPosition);
        // Entities live in world space; on a sub-level the block's own coordinates are in a far-away plot.
        Vec3 world = SableCompanion.INSTANCE.projectOutOfSubLevel(server, centre);
        double rangeSqr = (double) RANGE * RANGE;
        List<LivingEntity> targets = server.getEntitiesOfClass(LivingEntity.class, new AABB(world, world).inflate(RANGE),
            e -> e instanceof Enemy && e.isAlive() && SableCompat.distanceSqr(server, centre, e.position()) <= rangeSqr);
        if (targets.isEmpty())
            return;
        targets.sort(Comparator.comparingDouble(e -> e.position().distanceToSqr(world)));
        for (int i = 0; i < Math.min(MAX_TARGETS, targets.size()); i++) {
            LivingEntity target = targets.get(i);
            target.hurt(server.damageSources().lightningBolt(), DAMAGE);
            arc(server, world, target.position().add(0, target.getBbHeight() * 0.5, 0));
        }
        server.playSound(null, world.x, world.y, world.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.4f, 1.6f);
    }

    /** A line of sparks from the coil to the target. */
    private static void arc(ServerLevel server, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        int steps = Math.max(2, (int) (d.length() * 1.5));
        for (int s = 0; s <= steps; s++) {
            Vec3 p = from.add(d.scale(s / (double) steps));
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, 0.12, 0.12, 0.12, 0.05);
        }
        server.sendParticles(ParticleTypes.END_ROD, to.x, to.y, to.z, 3, 0.2, 0.2, 0.2, 0.02);
    }
}
