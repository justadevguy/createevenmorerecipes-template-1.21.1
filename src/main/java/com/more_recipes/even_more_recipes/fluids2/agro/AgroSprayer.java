package com.more_recipes.even_more_recipes.fluids2.agro;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.fluids.sprayer.SprayerModes;

import com.more_recipes.even_more_recipes.millworks.water.fountain.FountainSable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Agro Liquid Sprayer modes (Fluid Expansion II X4, Line 5), registered in {@link Agro#commonSetup}:
 * <ul>
 * <li>NPK Solution (50 mB): bone meal on the 3x3 around the target.</li>
 * <li>Growth Hormone (100 mB): two bone meals on every plant of the 5x5.</li>
 * <li>Herbicide (50 mB): clears grass, ferns, flowers, saplings and dead bushes from the 5x5; crops and everything else stay.</li>
 * <li>Pesticide (100 mB): 6 magic damage to every arthropod (spiders, silverfish, endermites) in a 5x3x5 box around the
 * target, and to bees too unless the sprayer is "bee safe" (the wrench toggle on its back face; contraption sprayers are
 * always bee safe).</li>
 * </ul>
 */
public final class AgroSprayer {

    public static final int NPK_COST = 50;
    public static final int HORMONE_COST = 100;
    public static final int HERBICIDE_COST = 50;
    public static final int PESTICIDE_COST = 100;
    public static final float PESTICIDE_DAMAGE = 6;

    private AgroSprayer() {}

    public static void register() {
        SprayerModes.register("npk_solution", new Mode(NPK_COST, (level, target) -> bonemeal(level, target, 1, 1)));
        SprayerModes.register("growth_hormone", new Mode(HORMONE_COST, (level, target) -> bonemeal(level, target, 2, 2)));
        SprayerModes.register("herbicide", new Mode(HERBICIDE_COST, AgroSprayer::herbicide));
        SprayerModes.register("pesticide", new SprayerModes.Mode() {
            @Override
            public int cost() {
                return PESTICIDE_COST;
            }

            @Override
            public boolean apply(Level level, BlockPos target, Direction facing, boolean contraption) {
                return pesticide(level, target, contraption || SprayerModes.beeSafe);
            }
        });
    }

    private interface Operation {
        boolean run(ServerLevel level, BlockPos target);
    }

    /** A mode that runs one operation on the server (stationary and contraption sprayers alike). */
    private record Mode(int cost, Operation operation) implements SprayerModes.Mode {
        @Override
        public boolean apply(Level level, BlockPos target, Direction facing, boolean contraption) {
            return level instanceof ServerLevel server && operation.run(server, target);
        }
    }

    /** Bone meals every plant within {@code radius} of the target on its own level; {@code rolls} bone meals each. */
    private static boolean bonemeal(ServerLevel level, BlockPos target, int radius, int rolls) {
        boolean applied = false;
        for (int dx = -radius; dx <= radius; dx++)
            for (int dz = -radius; dz <= radius; dz++) {
                BlockPos p = target.offset(dx, 0, dz);
                for (int roll = 0; roll < rolls; roll++) {
                    BlockState s = level.getBlockState(p);
                    if (!(s.getBlock() instanceof BonemealableBlock b) || !b.isValidBonemealTarget(level, p, s))
                        break;
                    if (b.isBonemealSuccess(level, level.random, p, s))
                        b.performBonemeal(level, level.random, p, s);
                    applied = true;
                }
            }
        return applied;
    }

    private static boolean herbicide(ServerLevel level, BlockPos target) {
        boolean cleared = false;
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos p = target.offset(dx, 0, dz);
                BlockState s = level.getBlockState(p);
                if (isWeed(s)) {
                    level.destroyBlock(p, false);
                    cleared = true;
                }
            }
        return cleared;
    }

    private static boolean isWeed(BlockState s) {
        return s.is(BlockTags.FLOWERS) || s.is(BlockTags.SAPLINGS) || s.is(Blocks.SHORT_GRASS) || s.is(Blocks.TALL_GRASS)
            || s.is(Blocks.FERN) || s.is(Blocks.LARGE_FERN) || s.is(Blocks.DEAD_BUSH);
    }

    private static boolean pesticide(Level level, BlockPos target, boolean beeSafe) {
        if (!(level instanceof ServerLevel server))
            return false;
        Vec3 centre = Vec3.atCenterOf(target);
        AABB box = new AABB(target).inflate(2, 1, 2);
        // the box is in the block's frame (a Sable sub-level's plot): FountainSable queries the global box and filters in that frame
        List<LivingEntity> pests = FountainSable.entitiesIn(server, target, box, LivingEntity.class).stream()
            .filter(e -> e.isAlive() && e.getType().is(EntityTypeTags.ARTHROPOD) && !(beeSafe && e.getType() == EntityType.BEE)
                && SableCompat.distanceSqr(server, e.position(), centre) <= 12.25)
            .toList();
        for (LivingEntity pest : pests)
            pest.hurt(server.damageSources().magic(), PESTICIDE_DAMAGE);
        return !pests.isEmpty();
    }
}
