package com.more_recipes.even_more_recipes.pyro.demolition;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.pyro.PyroConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What every Pyro explosive shares (the Trench / Terrace Charge and the Dynamite Stick; the Quarry Charge keeps its own copy): only plain
 * blocks (no block entity, no fluid) up to {@link #MAX_HARDNESS} break, they drop what they normally drop (no fortune, nothing
 * multiplied), a Blast Blanket within {@link #BLANKET_RADIUS} blocks of a block protects it, and the {@code explosiveBlockDamage}
 * config switch turns the block damage off. Guide {@code pyro.md}, chat 4.
 */
public final class Blasting {

    /** Stone 1.5, deepslate 3, deepslate ores 4.5, obsidian 50. */
    public static final float MAX_HARDNESS = 5.0f;
    /** A Blast Blanket protects the blocks within this many blocks (a cube, 7x7x7 around it). */
    public static final int BLANKET_RADIUS = 3;
    /** The largest box (per axis) in which blankets are looked for; a blast bigger than this ignores them. */
    public static final int MAX_SCAN = 40;

    private Blasting() {}

    /** A plain block of at most the hardness cap. */
    public static boolean plain(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty() || level.getBlockEntity(pos) != null)
            return false;
        float hardness = state.getDestroySpeed(level, pos);
        return hardness >= 0 && hardness <= MAX_HARDNESS;
    }

    /** The positions of every Blast Blanket whose protection reaches the box {@code min..max} (empty when none or the box is too big). */
    public static List<BlockPos> blankets(Level level, BlockPos min, BlockPos max) {
        List<BlockPos> found = new ArrayList<>();
        if (max.getX() - min.getX() > MAX_SCAN || max.getY() - min.getY() > MAX_SCAN || max.getZ() - min.getZ() > MAX_SCAN)
            return found;
        int x0 = min.getX() - BLANKET_RADIUS, x1 = max.getX() + BLANKET_RADIUS, z0 = min.getZ() - BLANKET_RADIUS,
            z1 = max.getZ() + BLANKET_RADIUS;
        int y0 = Math.max(min.getY() - BLANKET_RADIUS, level.getMinBuildHeight()),
            y1 = Math.min(max.getY() + BLANKET_RADIUS, level.getMaxBuildHeight() - 1);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        // Every explosion in the world asks this, so whole 16x16x16 sections without a blanket are skipped by their palette.
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++)
            for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
                if (!level.isLoaded(cursor.set(cx << 4, y0, cz << 4)))
                    continue;
                LevelChunk chunk = level.getChunk(cx, cz);
                for (int sy = y0 >> 4; sy <= y1 >> 4; sy++) {
                    LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(sy));
                    if (section.hasOnlyAir() || !section.maybeHas(Blasting::isBlanket))
                        continue;
                    for (int x = Math.max(x0, cx << 4); x <= Math.min(x1, (cx << 4) + 15); x++)
                        for (int z = Math.max(z0, cz << 4); z <= Math.min(z1, (cz << 4) + 15); z++)
                            for (int y = Math.max(y0, sy << 4); y <= Math.min(y1, (sy << 4) + 15); y++)
                                if (isBlanket(section.getBlockState(x & 15, y & 15, z & 15)))
                                    found.add(new BlockPos(x, y, z));
                }
            }
        return found;
    }

    private static boolean isBlanket(BlockState state) {
        return state.getBlock() instanceof BlastBlanketBlock;
    }

    /** True when one of {@code blankets} protects {@code pos}. */
    public static boolean covered(List<BlockPos> blankets, BlockPos pos) {
        for (BlockPos blanket : blankets)
            if (Math.abs(blanket.getX() - pos.getX()) <= BLANKET_RADIUS && Math.abs(blanket.getY() - pos.getY()) <= BLANKET_RADIUS
                && Math.abs(blanket.getZ() - pos.getZ()) <= BLANKET_RADIUS)
                return true;
        return false;
    }

    /**
     * Breaks (with drops) every plain, unprotected block of the box {@code min..max} that {@code shape} accepts; nothing when the
     * config switch is off. Returns how many blocks broke.
     */
    public static int carve(ServerLevel level, BlockPos min, BlockPos max, Predicate<BlockPos> shape) {
        if (!PyroConfig.blockDamage())
            return 0;
        List<BlockPos> blankets = blankets(level, min, max);
        int broken = 0;
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (!shape.test(pos))
                continue;
            BlockState state = level.getBlockState(pos);
            if (plain(level, pos, state) && !covered(blankets, pos)) {
                level.destroyBlock(pos.immutable(), true);
                broken++;
            }
        }
        return broken;
    }

    /** Hurts every living entity within {@code radius} of the middle of {@code pos} (Sable-safe: measured in the world frame). */
    public static void hurt(ServerLevel level, BlockPos pos, double radius, float damage) {
        Vec3 centre = SableCompat.toGlobal(level, pos, Vec3.atCenterOf(pos));
        double reach = radius * radius;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(radius)))
            if (victim.distanceToSqr(centre) <= reach)
                victim.hurt(level.damageSources().explosion(null, null), damage);
    }

    /** The bang: sound and puffs. */
    public static void bang(ServerLevel level, BlockPos pos, int puffs, float pitch) {
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0f, pitch);
        level.sendParticles(ParticleTypes.EXPLOSION, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, puffs, 1.2, 0.8, 1.2, 0);
    }
}
