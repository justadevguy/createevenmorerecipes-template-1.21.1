package com.more_recipes.even_more_recipes.travel.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A Powered Rail with a higher speed cap (NeoForge's getRailMaxSpeed) and a stronger boost. Unpowered it brakes. */
public class SpeedRailBlock extends PoweredRailBlock {

    private final float maxSpeed;
    private final double boost;

    public SpeedRailBlock(Properties properties, float maxSpeed, double boost) {
        super(properties, true);
        this.maxSpeed = maxSpeed;
        this.boost = boost;
    }

    @Override
    public float getRailMaxSpeed(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
        return cart.isInWater() ? maxSpeed / 2 : maxSpeed;
    }

    @Override
    public void onMinecartPass(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
        if (level.isClientSide || !state.getValue(POWERED))
            return;
        Vec3 motion = cart.getDeltaMovement();
        double speed = motion.horizontalDistance();
        if (speed > 0.01 && speed < maxSpeed) {
            double factor = Math.min(speed + boost, maxSpeed) / speed;
            cart.setDeltaMovement(motion.x * factor, motion.y, motion.z * factor);
        }
    }
}
