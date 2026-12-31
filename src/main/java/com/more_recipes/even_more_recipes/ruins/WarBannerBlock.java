package com.more_recipes.even_more_recipes.ruins;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Players and tamed animals within 12 blocks hit harder and take less. */
public class WarBannerBlock extends Block {
    private static final int RANGE = 12, EVERY = 40, LASTS = 120;

    public WarBannerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(2, 0, 6, 14, 16, 10);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(7, 0, 7, 9, 16, 9);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        level.scheduleTick(pos, this, EVERY);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) { // perf-ok: every 2 s
        Vec3 centre = SableCompat.toGlobal(level, pos, Vec3.atCenterOf(pos));
        for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(centre, RANGE * 2, RANGE * 2, RANGE * 2),
                e -> e instanceof Player || e instanceof TamableAnimal pet && pet.isTame())) {
            if (SableCompat.distanceSqr(level, ally.position(), centre) > RANGE * RANGE)
                continue;
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, LASTS, 0, true, false, true));
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, LASTS, 0, true, false, true));
        }
        level.scheduleTick(pos, this, EVERY);
    }
}
