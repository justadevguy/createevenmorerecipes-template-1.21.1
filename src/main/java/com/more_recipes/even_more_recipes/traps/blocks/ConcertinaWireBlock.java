package com.more_recipes.even_more_recipes.traps.blocks;

import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
import com.more_recipes.even_more_recipes.traps.TrapDamageHelper;
import com.more_recipes.even_more_recipes.traps.TrapTier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Tall double-coil Concertina Wire across all 7 tiers: blocks jumping over and inflicts heavy bleed.
 */
public class ConcertinaWireBlock extends BarbedWireBlock {

    private static final VoxelShape TALL_COLLISION = Block.box(2, 0, 2, 14, 22, 14);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16, 16);

    public ConcertinaWireBlock(TrapTier tier, Properties properties) {
        super(tier, false, properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return TALL_COLLISION;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!TrapBlockHelper.shouldTrigger(level, pos, entity)) {
            return;
        }
        entity.makeStuckInBlock(state, new Vec3(0.2, 0.2, 0.2));
        if (level instanceof ServerLevel server && entity instanceof LivingEntity living
                && TrapDamageHelper.checkAndSetCooldown(entity, level.getGameTime(), 12)) {
            TrapDamageHelper.dealTrapDamage(server, pos, living, tier.wireDamage * 1.75f, tier,
                    TrapBlockHelper.isExecutioner(level, pos));
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0));
        }
    }
}
