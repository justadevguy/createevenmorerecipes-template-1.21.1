package com.more_recipes.even_more_recipes.deepfreeze;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Magnetic Collector: a Superconducting Magnet in a housing that drags dropped items to itself. Once every
 * {@value #PERIOD} ticks (a scheduled tick, no block entity, nothing saved) it takes up to {@value #MAX_ITEMS} item entities within
 * {@value #RANGE} blocks that it can "see" (a collision ray is clear) and moves each {@value #HOP} blocks nearer; items within
 * {@value #CATCH} blocks go into any inventory touching the Collector (hopper, chest, barrel, belt funnel...). A redstone signal
 * pauses it. Positions are converted with {@link SableCompat} (the block is in its sub-level's frame, items are global).
 */
public class MagneticCollectorBlock extends Block {
    public static final MapCodec<MagneticCollectorBlock> CODEC = simpleCodec(MagneticCollectorBlock::new);

    public static final int PERIOD = 20;
    public static final int RANGE = 8;
    public static final int MAX_ITEMS = 32;
    public static final double HOP = 2.0;
    public static final double CATCH = 1.6;

    public MagneticCollectorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide && !oldState.is(this))
            level.scheduleTick(pos, this, PERIOD);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.hasNeighborSignal(pos))
            pulse(level, pos);
        level.scheduleTick(pos, this, PERIOD);
    }

    private void pulse(ServerLevel level, BlockPos pos) {
        Vec3 center = SableCompat.toGlobal(level, pos, Vec3.atCenterOf(pos));
        AABB box = new AABB(center, center).inflate(RANGE);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box, e -> e.isAlive() && !e.getItem().isEmpty());
        if (items.isEmpty())
            return;
        int moved = 0;
        for (ItemEntity item : items) {
            if (moved >= MAX_ITEMS)
                break;
            Vec3 from = item.position();
            Vec3 toCenter = center.subtract(from);
            double dist = toCenter.length();
            if (dist <= CATCH) {
                if (insert(level, pos, item))
                    moved++; // an item with nowhere to go does not use up the pulse
                continue;
            }
            Vec3 target = from.add(toCenter.scale(Math.min(HOP, dist - CATCH * 0.5) / dist));
            if (level.clip(new ClipContext(from, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, item)).getType() != HitResult.Type.MISS)
                continue;
            item.setPos(target);
            item.setDeltaMovement(Vec3.ZERO);
            item.hasImpulse = true;
            moved++;
        }
        if (moved > 0)
            level.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y + 0.6, center.z, 3, 0.25, 0.1, 0.25, 0.01);
    }

    private static boolean insert(ServerLevel level, BlockPos pos, ItemEntity item) {
        ItemStack stack = item.getItem();
        int before = stack.getCount();
        for (Direction dir : Direction.values()) {
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(dir), dir.getOpposite());
            if (handler == null)
                continue;
            stack = ItemHandlerHelper.insertItem(handler, stack, false);
            if (stack.isEmpty())
                break;
        }
        if (stack.isEmpty())
            item.discard();
        else
            item.setItem(stack);
        return stack.getCount() < before;
    }
}
