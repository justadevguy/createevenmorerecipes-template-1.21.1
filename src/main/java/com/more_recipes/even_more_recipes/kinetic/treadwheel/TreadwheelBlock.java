package com.more_recipes.even_more_recipes.kinetic.treadwheel;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Treadwheel: a horizontal drum with its shaft along {@code HORIZONTAL_AXIS} and a walking surface on top.
 * Whatever walks on it turns it (see {@link TreadwheelBlockEntity}).
 * <p>
 * While the wheel turns, its top surface moves like a belt: animals standing on it are pushed back and set walking
 * forward at about the speed that cancels it, so they keep pace on the spot. Players are not pushed (their movement
 * belongs to their client, and a push would make standing still look like walking).
 */
public class TreadwheelBlock extends HorizontalAxisKineticBlock implements IBE<TreadwheelBlockEntity> {

    /** Height of the walking surface, in 1/16 blocks. */
    public static final int HEIGHT = 15;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, HEIGHT, 16);
    /** Velocity added per tick, in blocks per tick, at 16 RPM: about 0.044 blocks per tick once drag settles. */
    private static final double PUSH = 0.02;
    /** Extra push per block an animal strays forward of the centre, and its pull back when behind. */
    private static final double CENTERING = 0.1;

    public TreadwheelBlock(Properties properties) {
        super(properties);
    }

    /**
     * The direction a walker walks to turn the wheel at its positive speed: the top surface moves the other way.
     * A right-handed spin around +X carries the top toward +Z (so walkers go north), around +Z toward -X (east).
     */
    public static Direction walkDirection(BlockState state) {
        return state.getValue(HORIZONTAL_AXIS) == Axis.X ? Direction.NORTH : Direction.EAST;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!(entity instanceof LivingEntity living) || entity instanceof Player || living.isSpectator() || living.isPassenger())
            return;
        if (!(level.getBlockEntity(pos) instanceof TreadwheelBlockEntity wheel) || wheel.getSpeed() == 0)
            return;

        Direction walk = walkDirection(state);
        double sign = Math.signum(wheel.getSpeed());
        double ahead = (entity.getX() - (pos.getX() + .5)) * walk.getStepX() + (entity.getZ() - (pos.getZ() + .5)) * walk.getStepZ();
        // Carried against the walking direction, harder the further forward it is.
        double push = -(PUSH * Math.min(2, Math.abs(wheel.getSpeed()) / TreadwheelBlockEntity.RPM) * sign + CENTERING * ahead);
        Vec3 delta = entity.getDeltaMovement();
        entity.setDeltaMovement(delta.x + walk.getStepX() * push, delta.y, delta.z + walk.getStepZ() * push);

        // Animals walk forward at a speed that roughly matches the belt: a walking animal covers about 2.2x its speed
        // attribute per tick times the modifier, and the belt carries about 2.2x PUSH.
        if (!level.isClientSide && entity instanceof Mob mob && !mob.isNoAi() && !mob.isLeashed()) {
            double attribute = Math.max(0.01, mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
            double modifier = Math.max(0.03, Math.min(1.0, PUSH / attribute));
            mob.getNavigation().stop();
            mob.getMoveControl().setWantedPosition(entity.getX() + walk.getStepX() * 3, entity.getY(),
                entity.getZ() + walk.getStepZ() * 3, modifier);
        }
    }

    @Override
    public Class<TreadwheelBlockEntity> getBlockEntityClass() {
        return TreadwheelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TreadwheelBlockEntity> getBlockEntityType() {
        return KineticTier.TREADWHEEL_BE.get();
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
