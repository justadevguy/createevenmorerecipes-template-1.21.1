package com.more_recipes.even_more_recipes.pyro.weapons;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
import com.more_recipes.even_more_recipes.traps.TrapDamageHelper;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.more_recipes.even_more_recipes.traps.blocks.FluidSprayerTrapBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * While powered, burns {@link #COST} mB of fuel every {@link #INTERVAL} ticks as a cone of flame {@link #reach} blocks long: targets the
 * filter accepts take damage and burn. It damages mobs only and never places fire blocks.
 */
public class FlameJetTrapBlock extends FluidSprayerTrapBlock {

    public static final int COST = 25;
    public static final int INTERVAL = 10;
    public static final int BURN_SECONDS = 5;

    public FlameJetTrapBlock(TrapTier tier, Properties properties) {
        super(tier, properties);
    }

    /** Iron 4, Bronze 5, Steel 6, Blazesteel 8 blocks. */
    public static int reach(TrapTier tier) {
        return tier == TrapTier.BLAZESTEEL ? 8 : tier == TrapTier.STEEL ? 6 : tier == TrapTier.BRONZE ? 5 : 4;
    }

    /** Damage per burst: 2 plus the tier grade. */
    public static float damage(TrapTier tier) {
        return 2.0f + tier.grade;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FlameJetBlockEntity(PyroWeapons.FLAME_JET_BE.get(), pos, state);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FlameJetBlockEntity be
            ? (int) Math.ceil(15.0 * be.tank.getFluidAmount() / be.tank.getCapacity()) : 0;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(POWERED) || !(level.getBlockEntity(pos) instanceof FlameJetBlockEntity be))
            return;
        if (!be.tank.drain(COST, IFluidHandler.FluidAction.EXECUTE).isEmpty())
            jet(level, pos, state.getValue(HorizontalDirectionalBlock.FACING));
        level.scheduleTick(pos, this, INTERVAL);
    }

    private void jet(ServerLevel level, BlockPos pos, Direction facing) {
        int reach = reach(tier);
        Vec3 origin = Vec3.atCenterOf(pos);
        Vec3 dir = new Vec3(facing.getStepX(), 0, facing.getStepZ());
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.5f, 0.8f);
        // Stop at the first solid block, so the flame does not burn through walls.
        int clear = 0;
        while (clear < reach && level.getBlockState(pos.relative(facing, clear + 1)).getCollisionShape(level, pos.relative(facing, clear + 1)).isEmpty())
            clear++;
        for (int i = 1; i <= clear; i++)
            level.sendParticles(ParticleTypes.FLAME, origin.x + dir.x * i, origin.y, origin.z + dir.z * i, 4 + i, 0.08 * i, 0.08 * i,
                0.08 * i, 0.01);
        if (clear == 0)
            return;
        Vec3 centre = SableCompat.toGlobal(level, pos, origin);
        boolean exec = TrapBlockHelper.isExecutioner(level, pos);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(clear + 1))) {
            if (!TrapBlockHelper.shouldTrigger(level, pos, living))
                continue;
            Vec3 to = SableCompat.toFrameOf(level, pos, living.position()).add(0, living.getBbHeight() * 0.5, 0).subtract(origin);
            double along = to.dot(dir);
            if (along > 0.3 && along <= clear + 0.5 && to.subtract(dir.scale(along)).length() <= 0.6 + along * 0.25) {
                TrapDamageHelper.dealTrapDamage(level, pos, living, damage(tier), tier, exec);
                living.igniteForSeconds(BURN_SECONDS);
            }
        }
    }
}
