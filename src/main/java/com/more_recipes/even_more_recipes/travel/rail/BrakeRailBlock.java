package com.more_recipes.even_more_recipes.travel.rail;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Slows every cart to a gentle roll without stopping it. A redstone signal switches it off. */
public class BrakeRailBlock extends StraightRailBlock {

    public static final MapCodec<BrakeRailBlock> CODEC = simpleCodec(BrakeRailBlock::new);
    public static final double CRAWL = 0.15;

    private final double crawl;

    public BrakeRailBlock(Properties properties) {
        this(properties, CRAWL);
    }

    public BrakeRailBlock(Properties properties, double crawl) {
        super(properties);
        this.crawl = crawl;
    }

    @Override
    protected MapCodec<? extends BaseRailBlock> codec() {
        return CODEC;
    }

    @Override
    public void onMinecartPass(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
        if (level.isClientSide || state.getValue(POWERED))
            return;
        Vec3 motion = cart.getDeltaMovement();
        double speed = motion.horizontalDistance();
        if (speed > crawl)
            cart.setDeltaMovement(motion.x * crawl / speed, motion.y, motion.z * crawl / speed);
    }
}
