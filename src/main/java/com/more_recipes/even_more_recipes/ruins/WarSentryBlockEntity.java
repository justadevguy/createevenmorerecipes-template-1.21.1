package com.more_recipes.even_more_recipes.ruins;

import java.util.Comparator;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.util.device.SmartDevice;
import com.tacz.guns.api.item.IAmmo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.more_recipes.even_more_recipes.acts.Acts;

/** A deployable gun: eats TaCZ rounds and shoots the nearest hostile it can see. Never aims at players or animals. */
public class WarSentryBlockEntity extends SmartDevice {
    private static final int RANGE = 20, EVERY = 10;
    private final ItemStackHandler ammo;

    public WarSentryBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        ammo = parts.inputSlots("ammo", 3, stack -> damage(stack) > 0);
    }

    /** Damage of one round of this ammunition; 0 for what the sentry cannot fire. */
    private static float damage(ItemStack stack) {
        IAmmo round = IAmmo.getIAmmoOrNull(stack);
        if (round == null)
            return 0;
        String id = round.getAmmoId(stack).getPath();
        if (id.contains("rpg") || id.contains("rocket") || id.contains("40mm"))
            return 0;
        if (id.contains("338") || id.contains("50bmg") || id.contains("50ae"))
            return 12;
        return id.contains("308") || id.contains("762") || id.contains("12g") ? 8 : 5;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || (server.getGameTime() + worldPosition.hashCode()) % EVERY != 0)
            return;
        int slot = 0;
        while (slot < ammo.getSlots() && ammo.getStackInSlot(slot).isEmpty())
            slot++;
        if (slot == ammo.getSlots() || server.hasNeighborSignal(worldPosition))
            return;
        Vec3 muzzle = SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition).add(0, 0.7, 0));
        Mob target = server.getEntitiesOfClass(Mob.class, AABB.ofSize(muzzle, RANGE * 2, RANGE, RANGE * 2),
                mob -> mob instanceof Enemy && mob.isAlive() && SableCompat.distanceSqr(server, mob.position(), muzzle) <= RANGE * RANGE
                    && server.clip(new ClipContext(muzzle, mob.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                        CollisionContext.empty())).getType() == HitResult.Type.MISS)
            .stream().min(Comparator.comparingDouble(mob -> SableCompat.distanceSqr(server, mob.position(), muzzle))).orElse(null);
        if (target == null)
            return;
        float hurt = damage(ammo.getStackInSlot(slot));
        ammo.extractItem(slot, 1, false);
        DamageSource shot = new DamageSource(server.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.ARROW), muzzle);
        target.hurt(shot, hurt);
        if (getBlockState().is(Ruins.FLAME_SENTRY.block().get())) {
            for (Mob mob : server.getEntitiesOfClass(Mob.class, target.getBoundingBox().inflate(2), m -> m instanceof Enemy && m.isAlive()))
                mob.igniteForSeconds(5);
            server.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY() + 1, target.getZ(), 20, 0.8, 0.6, 0.8, 0.02);
        } else if (getBlockState().is(Ruins.ARC_SENTRY.block().get())) {
            Acts.arc(server, target, 6, hurt * 0.6F, 2);
        }
        Vec3 line = target.getEyePosition().subtract(muzzle);
        for (double along = 1; along < line.length(); along += 1.5) {
            Vec3 at = muzzle.add(line.normalize().scale(along));
            server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
        server.playSound(null, muzzle.x, muzzle.y, muzzle.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, 1.0F, 1.4F);
        parts.changed();
    }
}
