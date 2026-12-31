package com.more_recipes.even_more_recipes.ownedkit;

import com.more_recipes.even_more_recipes.acts.Acts;
import com.more_recipes.even_more_recipes.arsenal.WarShell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import com.more_recipes.even_more_recipes.skywar.SkyWar;

/** A table gun's round in flight; where it lands, its actions run on the hostile mobs in its radius. */
public class KitShell extends ThrowableItemProjectile {
    private String gun = "";
    private boolean lobbed;

    public KitShell(EntityType<? extends KitShell> type, Level level) {
        super(type, level);
    }

    public KitShell(Level level, double x, double y, double z, String gun, boolean lobbed) {
        super(OwnedKit.SHELL.get(), x, y, z, level);
        this.gun = gun;
        this.lobbed = lobbed;
    }

    @Override
    protected double getDefaultGravity() {
        return WarShell.gravity(lobbed);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.FIRE_CHARGE;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("gun", gun);
        tag.putBoolean("lobbed", lobbed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        gun = tag.getString("gun");
        lobbed = tag.getBoolean("lobbed");
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return target instanceof Enemy && super.canHitEntity(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
            if (tickCount > 200)
                discard();
            else if (tickCount > 2 && !SkyWar.flyers(server, position(), 2.5).isEmpty())
                burst(server, position()); // a proximity fuse, so a near miss in the air still counts
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel server))
            return;
        burst(server, result.getLocation());
    }

    private void burst(ServerLevel server, Vec3 at) {
        OwnedSpec spec = OwnedKit.spec(gun);
        OwnedSpec.Ammo ammo = spec == null ? null : spec.ammo().get(BuiltInRegistries.ITEM.getKey(getItem().getItem()).toString());
        if (ammo != null) {
            List<LivingEntity> hit = List.copyOf(Acts.hostiles(server, at, ammo.radius()).stream()
                .filter(m -> m.distanceToSqr(at) <= ammo.radius() * ammo.radius() + 1).toList());
            Acts.particles(server, at.add(0, 0.3, 0), ammo.particle(), 20, ammo.radius() / 2);
            Acts.run(new Acts.Ctx(server, at, BlockPos.containing(at), getOwner() instanceof LivingEntity owner ? owner : null, hit),
                ammo.does());
        }
        discard();
    }
}
