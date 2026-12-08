package com.more_recipes.even_more_recipes.millworks.water.fountain;

import java.util.List;
import java.util.Locale;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Water Propeller: while the block in front is water, pushes everything in a 3 x 3 x range box in front of it
 * ({@code range = min(12, |RPM| / 8)}), {@code .02 x |RPM| / 16} velocity per tick along the facing (negative RPM
 * pulls), up to {@link #MAX_SPEED} along that axis. One entity query per tick; the water test is cached for 10 ticks.
 */
public class WaterPropellerBlockEntity extends KineticBlockEntity {

    /** Stress impact in SU per RPM. */
    public static final double STRESS_IMPACT = 4;
    /** Blocks of reach per RPM is 1 / RPM_PER_BLOCK (|RPM| / 8). */
    public static final float RPM_PER_BLOCK = 8;
    public static final float MAX_RANGE = 12;
    /** Velocity added per tick at 16 RPM, scaled by |RPM| / 16. */
    public static final double PUSH_PER_TICK = .02;
    /** Cap on the entity's speed along the facing axis, blocks per tick. */
    public static final double MAX_SPEED = .6;
    /** Ticks between water checks. */
    private static final int WATER_CHECK = 10;

    private boolean inWater;
    private int waterCooldown;

    public WaterPropellerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Direction facing() {
        return getBlockState().getValue(DirectionalKineticBlock.FACING);
    }

    /** Reach in blocks at the current speed (0 below 8 RPM). */
    public float range() {
        return Math.min(MAX_RANGE, Math.abs(getSpeed()) / RPM_PER_BLOCK);
    }

    /** The push box in the block's own frame. */
    public AABB pushBox() {
        Direction d = facing();
        BlockPos p = worldPosition;
        float r = range();
        double[] min = {p.getX() - 1, p.getY() - 1, p.getZ() - 1};
        double[] max = {p.getX() + 2, p.getY() + 2, p.getZ() + 2};
        int a = d.getAxis().ordinal();
        int c = d.getAxis().choose(p.getX(), p.getY(), p.getZ());
        if (d.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            min[a] = c + 1;
            max[a] = c + 1 + r;
        } else {
            min[a] = c - r;
            max[a] = c;
        }
        return new AABB(min[0], min[1], min[2], max[0], max[1], max[2]);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        float speed = getSpeed();
        if (Math.abs(speed) < RPM_PER_BLOCK)
            return;
        if (--waterCooldown <= 0) {
            waterCooldown = WATER_CHECK;
            inWater = server.getFluidState(worldPosition.relative(facing())).is(FluidTags.WATER);
        }
        if (!inWater)
            return;

        Direction d = facing();
        double sign = speed > 0 ? 1 : -1;
        Vec3 push = FountainSable.toGlobalNormal(server, worldPosition,
            new Vec3(d.getStepX(), d.getStepY(), d.getStepZ())).scale(sign);
        double add = PUSH_PER_TICK * Math.abs(speed) / 16;
        for (Entity entity : FountainSable.entitiesIn(server, worldPosition, pushBox(), Entity.class)) {
            if (entity.isSpectator() || entity.isPassenger())
                continue;
            Vec3 motion = entity.getDeltaMovement();
            double along = motion.dot(push);
            if (along >= MAX_SPEED)
                continue;
            entity.setDeltaMovement(motion.add(push.scale(Math.min(add, MAX_SPEED - along))));
            entity.hurtMarked = true;
            entity.resetFallDistance();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        boolean spinning = Math.abs(getSpeed()) >= RPM_PER_BLOCK;
        Component line;
        if (!spinning)
            line = Component.translatable("createevenmorerecipes.millworks.water_propeller.too_slow", (int) RPM_PER_BLOCK)
                .withStyle(ChatFormatting.GOLD);
        else if (level != null && !level.getFluidState(worldPosition.relative(facing())).is(FluidTags.WATER))
            line = Component.translatable("createevenmorerecipes.millworks.water_propeller.dry").withStyle(ChatFormatting.GOLD);
        else
            line = Component.translatable("createevenmorerecipes.millworks.water_propeller.range",
                String.format(Locale.ROOT, "%.1f", range()), Component.translatable("createevenmorerecipes.millworks.water_propeller." + (getSpeed() > 0 ? "push" : "pull")))
                .withStyle(ChatFormatting.GREEN);
        tooltip.add(Component.literal("    ").append(line));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
