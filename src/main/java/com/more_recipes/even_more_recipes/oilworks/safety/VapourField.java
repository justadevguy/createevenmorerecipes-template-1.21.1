package com.more_recipes.even_more_recipes.oilworks.safety;

import java.util.HashMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;

import it.unimi.dsi.fastutil.longs.Long2FloatMap;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Transient, server-side clouds of vapour that leaks and open pipe ends add to (not saved: a cloud lives for seconds).
 * Three kinds: flammable gas, flammable liquid vapour and toxic gas. Every 20 ticks each cloud decays by a quarter;
 * every 10 ticks a flammable cloud above its threshold that has a fire source within 3 blocks ignites (Flash Fire).
 * One field per level; the map is capped so a leaking factory cannot grow it without bound.
 */
public final class VapourField {
    public enum Kind { GAS, LIQUID, TOXIC }

    public static final float GAS_THRESHOLD = 3f;
    public static final float LIQUID_THRESHOLD = 2f;
    public static final int FIRE_RADIUS = 3;
    public static final int CAP = 2048;
    private static final float DECAY = 0.75f;

    private static final Map<ResourceKey<Level>, VapourField> FIELDS = new HashMap<>();

    private final Long2FloatOpenHashMap gas = new Long2FloatOpenHashMap();
    private final Long2FloatOpenHashMap liquid = new Long2FloatOpenHashMap();
    private final Long2FloatOpenHashMap toxic = new Long2FloatOpenHashMap();

    public static VapourField get(Level level) {
        return FIELDS.computeIfAbsent(level.dimension(), k -> new VapourField());
    }

    public static void clearAll() {
        FIELDS.clear();
    }

    private Long2FloatOpenHashMap map(Kind kind) {
        return switch (kind) {
            case GAS -> gas;
            case LIQUID -> liquid;
            case TOXIC -> toxic;
        };
    }

    public void add(Kind kind, BlockPos pos, float amount) {
        Long2FloatOpenHashMap m = map(kind);
        long key = pos.asLong();
        if (m.size() >= CAP && !m.containsKey(key))
            return;
        m.addTo(key, amount);
    }

    /** Total vapour of the given kinds within {@code radius} blocks (cube) of the position. */
    public float level(BlockPos pos, int radius, boolean flammable, boolean toxicToo) {
        float sum = 0;
        if (flammable) {
            sum += sumNear(gas, pos, radius);
            sum += sumNear(liquid, pos, radius);
        }
        if (toxicToo)
            sum += sumNear(toxic, pos, radius);
        return sum;
    }

    private static float sumNear(Long2FloatOpenHashMap m, BlockPos pos, int r) {
        if (m.isEmpty())
            return 0;
        float sum = 0;
        for (Long2FloatMap.Entry e : m.long2FloatEntrySet()) {
            BlockPos p = BlockPos.of(e.getLongKey());
            if (Math.abs(p.getX() - pos.getX()) <= r && Math.abs(p.getY() - pos.getY()) <= r
                && Math.abs(p.getZ() - pos.getZ()) <= r)
                sum += e.getFloatValue();
        }
        return sum;
    }

    /** NeoForge level tick (post). */
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.isClientSide)
            return;
        VapourField field = FIELDS.get(level.dimension());
        if (field == null)
            return;
        long t = level.getGameTime();
        if (t % 10 == 0 && SafetyConfig.flashFire())
            field.ignite(level);
        if (t % 20 == 0)
            field.decay();
    }

    private void decay() {
        for (Long2FloatOpenHashMap m : new Long2FloatOpenHashMap[] {gas, liquid, toxic}) {
            m.replaceAll((k, v) -> v * DECAY);
            m.values().removeIf(v -> v < 0.25f);
        }
    }

    private void ignite(ServerLevel level) {
        if (gas.isEmpty() && liquid.isEmpty())
            return;
        BlockPos hit = null;
        boolean explosive = false;
        for (Long2FloatMap.Entry e : gas.long2FloatEntrySet()) {
            if (e.getFloatValue() >= GAS_THRESHOLD && level.isLoaded(BlockPos.of(e.getLongKey()))
                && fireNear(level, BlockPos.of(e.getLongKey()))) {
                hit = BlockPos.of(e.getLongKey());
                explosive = true;
                break;
            }
        }
        if (hit == null) {
            for (Long2FloatMap.Entry e : liquid.long2FloatEntrySet()) {
                if (e.getFloatValue() >= LIQUID_THRESHOLD && level.isLoaded(BlockPos.of(e.getLongKey()))
                    && fireNear(level, BlockPos.of(e.getLongKey()))) {
                    hit = BlockPos.of(e.getLongKey());
                    break;
                }
            }
        }
        if (hit == null)
            return;
        float power = Math.min(3f, 1f + level(hit, FIRE_RADIUS, true, false) * 0.2f);
        clearAround(hit, FIRE_RADIUS);
        flash(level, hit, explosive, power);
    }

    /** Removes the vapour of a cube around the centre (Flash Fire uses it; Fire Foam too). */
    public void clearAround(BlockPos centre, int r) {
        for (Long2FloatOpenHashMap m : new Long2FloatOpenHashMap[] {gas, liquid}) {
            m.keySet().removeIf(k -> {
                BlockPos p = BlockPos.of(k);
                return Math.abs(p.getX() - centre.getX()) <= r && Math.abs(p.getY() - centre.getY()) <= r
                    && Math.abs(p.getZ() - centre.getZ()) <= r;
            });
        }
    }

    /** Flames over the cloud, a small explosion for gas, and burning entities close by. */
    private static void flash(ServerLevel level, BlockPos pos, boolean explosive, float power) {
        int placed = 0;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
            if (placed >= 8)
                break;
            if (level.getBlockState(p).isAir() && BaseFireBlock.canBePlacedAt(level, p, Direction.DOWN)) {
                level.setBlockAndUpdate(p.immutable(), BaseFireBlock.getState(level, p));
                placed++;
            }
        }
        Vec3 centre = Vec3.atCenterOf(pos);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(FIRE_RADIUS))) {
            if (SableCompat.distanceSqr(level, centre, entity.position()) <= FIRE_RADIUS * FIRE_RADIUS)
                entity.igniteForSeconds(4);
        }
        if (explosive) {
            level.explode(null, centre.x, centre.y, centre.z, power, true,
                SafetyConfig.blockDamage() ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE);
        }
    }

    /** Fire, lava, a lit furnace-like block or a Blaze Burner of at least Kindled heat within {@link #FIRE_RADIUS}. */
    private static boolean fireNear(ServerLevel level, BlockPos centre) {
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-FIRE_RADIUS, -FIRE_RADIUS, -FIRE_RADIUS),
            centre.offset(FIRE_RADIUS, FIRE_RADIUS, FIRE_RADIUS))) {
            if (!level.isLoaded(p))
                continue;
            BlockState s = level.getBlockState(p);
            if (s.is(BlockTags.FIRE) || s.getFluidState().is(FluidTags.LAVA))
                return true;
            if (s.hasProperty(BlockStateProperties.LIT) && s.getValue(BlockStateProperties.LIT))
                return true;
            if (s.hasProperty(BlazeBurnerBlock.HEAT_LEVEL)
                && s.getValue(BlazeBurnerBlock.HEAT_LEVEL).isAtLeast(BlazeBurnerBlock.HeatLevel.KINDLED))
                return true;
        }
        return false;
    }
}
