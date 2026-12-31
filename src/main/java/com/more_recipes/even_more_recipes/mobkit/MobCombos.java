package com.more_recipes.even_more_recipes.mobkit;

import com.more_recipes.even_more_recipes.acts.Acts;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The composed attacks of the enemy table: the shape is marked on the ground for the warning, then everyone still in it gets
 * the action list. A mob does one at a time; the state is in its persistent data.
 */
public final class MobCombos {
    private static final String KEY = "createevenmorerecipes:";
    private static final ParticleOptions MARK = new DustParticleOptions(new Vector3f(1.0F, 0.4F, 0.05F), 1.2F);

    private MobCombos() {
    }

    public static void tick(ServerLevel level, Mob mob, AttackSpec attack) {
        CompoundTag data = mob.getPersistentData();
        String id = KEY + "atk" + Integer.toHexString(attack.hashCode());
        int cooldown = data.getInt(id);
        if (cooldown > 0)
            data.putInt(id, cooldown - 1);
        String running = data.getString(KEY + "attacking");
        if (running.equals(id)) {
            warn(level, mob, attack, data, id);
            return;
        }
        LivingEntity target = mob.getTarget();
        if (!running.isEmpty() || cooldown > 0 || target == null || !target.isAlive() || !mob.hasLineOfSight(target))
            return;
        double d = SableCompat.distanceSqr(level, mob.position(), target.position());
        if (d > attack.range() * attack.range() || d < attack.min() * attack.min())
            return;
        data.putString(KEY + "attacking", id);
        data.putInt(id, attack.every());
        data.putInt(id + "left", Math.max(1, attack.warn()));
        Vec3 facing = target.position().subtract(mob.position()).multiply(1, 0, 1).normalize();
        ListTag spots = new ListTag();
        switch (attack.shape()) {
            case "target" -> add(spots, target.position());
            case "behind" -> add(spots, target.position().subtract(Vec3.directionFromRotation(0, target.getYRot()).scale(2.5)));
            case "rain" -> {
                add(spots, target.position());
                for (int i = 1; i < attack.count(); i++) {
                    double a = level.getRandom().nextDouble() * Math.PI * 2;
                    double r = 1.5 + level.getRandom().nextDouble() * attack.spread();
                    add(spots, target.position().add(Math.cos(a) * r, 0, Math.sin(a) * r));
                }
            }
            default -> {
                add(spots, mob.position());
                add(spots, facing);
            }
        }
        data.put(id + "spots", spots);
        if (!attack.warnSound().isEmpty())
            level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), Acts.sound(attack.warnSound()), SoundSource.HOSTILE, 2.0F, 1.0F);
    }

    private static void add(ListTag list, Vec3 v) {
        list.add(DoubleTag.valueOf(v.x));
        list.add(DoubleTag.valueOf(v.y));
        list.add(DoubleTag.valueOf(v.z));
    }

    private static List<Vec3> read(CompoundTag data, String id) {
        ListTag list = data.getList(id + "spots", Tag.TAG_DOUBLE);
        List<Vec3> spots = new ArrayList<>();
        for (int i = 0; i + 2 < list.size(); i += 3)
            spots.add(new Vec3(list.getDouble(i), list.getDouble(i + 1), list.getDouble(i + 2)));
        return spots;
    }

    private static void warn(ServerLevel level, Mob mob, AttackSpec attack, CompoundTag data, String id) {
        if (attack.hold()) {
            mob.getNavigation().stop();
            LivingEntity target = mob.getTarget();
            if (target != null)
                mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        List<Vec3> spots = read(data, id);
        int left = data.getInt(id + "left") - 1;
        data.putInt(id + "left", left);
        if (left % 5 == 0)
            outline(level, attack, spots);
        if (left > 0)
            return;
        data.remove(KEY + "attacking");
        data.remove(id + "spots");
        strike(level, mob, attack, spots);
    }

    private static boolean centred(AttackSpec attack) {
        return !attack.shape().equals("cone") && !attack.shape().equals("line");
    }

    private static void strike(ServerLevel level, Mob mob, AttackSpec attack, List<Vec3> spots) {
        if (spots.isEmpty())
            return;
        List<ServerPlayer> hit = new ArrayList<>();
        for (ServerPlayer player : level.players())
            if (!player.isCreative() && !player.isSpectator() && player.isAlive() && inside(level, attack, spots, player.position()))
                hit.add(player);
        for (Vec3 spot : centred(attack) ? spots : spots.subList(0, 1)) {
            if (!attack.particle().isEmpty())
                Acts.particles(level, spot.add(0, 0.5, 0), attack.particle(), 20, attack.size() / 3);
            if (!attack.sound().isEmpty())
                level.playSound(null, spot.x, spot.y, spot.z, Acts.sound(attack.sound()), SoundSource.HOSTILE, 1.5F, 1.0F);
        }
        Vec3 at = switch (attack.shape()) {
            case "target", "behind", "rain" -> spots.get(0);
            default -> mob.position();
        };
        Acts.run(new Acts.Ctx(level, at, BlockPos.containing(at), mob, hit), attack.hit());
    }

    /** Whether a position is in the shape: flat distance, within 3 blocks up or down. */
    private static boolean inside(ServerLevel level, AttackSpec attack, List<Vec3> spots, Vec3 pos) {
        if (centred(attack)) {
            for (Vec3 spot : spots) {
                double flat = SableCompat.distanceSqr(level, spot, new Vec3(pos.x, spot.y, pos.z));
                if (Math.abs(pos.y - spot.y) <= 3 && flat <= attack.size() * attack.size()
                    && (!attack.shape().equals("ring") || flat > attack.inner() * attack.inner()))
                    return true;
                if (attack.shape().equals("circle") || attack.shape().equals("ring"))
                    break; // spots[1] is the facing
            }
            return false;
        }
        Vec3 from = spots.get(0), facing = spots.get(1), to = pos.subtract(from);
        double along = to.x * facing.x + to.z * facing.z, side = Math.abs(to.x * facing.z - to.z * facing.x);
        if (Math.abs(to.y) > 3 || along < 0)
            return false;
        if (attack.shape().equals("line"))
            return along <= attack.size() && side <= attack.width() / 2;
        return along * along + side * side <= attack.size() * attack.size()
            && Math.atan2(side, along) <= Math.toRadians(attack.angle() / 2);
    }

    private static void dot(ServerLevel level, Vec3 at) {
        level.sendParticles(MARK, at.x, at.y + 0.15, at.z, 1, 0, 0, 0, 0);
    }

    private static void circle(ServerLevel level, Vec3 c, double radius, Vec3 facing, double half) {
        int points = Math.max(12, (int) (radius * 5));
        double middle = facing == null ? 0 : Math.atan2(facing.z, facing.x);
        for (int i = 0; i <= points; i++) {
            double a = middle - half + 2 * half * i / points;
            dot(level, c.add(Math.cos(a) * radius, 0, Math.sin(a) * radius));
        }
    }

    private static void line(ServerLevel level, Vec3 from, Vec3 to) {
        int points = Math.max(2, (int) (from.distanceTo(to) * 2));
        for (int i = 0; i <= points; i++)
            dot(level, from.lerp(to, (double) i / points));
    }

    private static void outline(ServerLevel level, AttackSpec attack, List<Vec3> spots) {
        if (spots.isEmpty())
            return;
        switch (attack.shape()) {
            case "cone" -> {
                Vec3 from = spots.get(0), facing = spots.get(1);
                double half = Math.toRadians(attack.angle() / 2), middle = Math.atan2(facing.z, facing.x);
                circle(level, from, attack.size(), facing, half);
                for (int s = -1; s <= 1; s += 2)
                    line(level, from, from.add(Math.cos(middle + s * half) * attack.size(), 0, Math.sin(middle + s * half) * attack.size()));
            }
            case "line" -> {
                Vec3 from = spots.get(0), facing = spots.get(1);
                Vec3 side = new Vec3(-facing.z, 0, facing.x).scale(attack.width() / 2), end = from.add(facing.scale(attack.size()));
                line(level, from.add(side), end.add(side));
                line(level, from.subtract(side), end.subtract(side));
            }
            case "circle", "ring" -> {
                circle(level, spots.get(0), attack.size(), null, Math.PI);
                if (attack.shape().equals("ring"))
                    circle(level, spots.get(0), attack.inner(), null, Math.PI);
            }
            default -> spots.forEach(spot -> circle(level, spot, attack.size(), null, Math.PI));
        }
    }
}
