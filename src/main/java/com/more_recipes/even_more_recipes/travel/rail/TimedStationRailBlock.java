package com.more_recipes.even_more_recipes.travel.rail;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Holds a ridden cart for a while, then sends it on the way it came. Empty carts and a powered rail pass straight through. */
public class TimedStationRailBlock extends StraightRailBlock {

    public static final MapCodec<TimedStationRailBlock> CODEC = simpleCodec(TimedStationRailBlock::new);
    public static final IntegerProperty DELAY = IntegerProperty.create("delay", 0, 3);
    public static final int[] SECONDS = {2, 5, 10, 20};
    private static final String KEY = "cemr_station";

    private final int[] seconds;

    public TimedStationRailBlock(Properties properties) {
        this(properties, SECONDS);
    }

    public TimedStationRailBlock(Properties properties, int[] seconds) {
        super(properties);
        this.seconds = seconds;
        registerDefaultState(defaultBlockState().setValue(DELAY, 1));
    }

    @Override
    protected MapCodec<? extends BaseRailBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DELAY);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockState next = state.cycle(DELAY);
            level.setBlock(pos, next, UPDATE_ALL);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.rail.station_delay",
                seconds[next.getValue(DELAY)]), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onMinecartPass(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
        if (level.isClientSide || state.getValue(POWERED) || !cart.isVehicle())
            return;
        long now = level.getGameTime();
        CompoundTag data = cart.getPersistentData().getCompound(KEY);
        // A visit is new on another station, or once the cart has been away for a moment.
        if (data.getLong("Pos") != pos.asLong() || now - data.getLong("Seen") > 5) {
            Vec3 way = cart.getDeltaMovement();
            if (way.horizontalDistanceSqr() < 1.0E-4)
                way = cart.getFirstPassenger().getLookAngle();
            RailShape shape = state.getValue(SHAPE);
            boolean alongX = shape == RailShape.EAST_WEST || shape == RailShape.ASCENDING_EAST
                || shape == RailShape.ASCENDING_WEST;
            double sign = Math.signum(alongX ? way.x : way.z);
            data = new CompoundTag();
            data.putLong("Pos", pos.asLong());
            data.putLong("Until", now + seconds[state.getValue(DELAY)] * 20L);
            data.putDouble("X", alongX ? sign * 0.4 : 0);
            data.putDouble("Z", alongX ? 0 : sign * 0.4);
        }
        data.putLong("Seen", now);
        if (now < data.getLong("Until")) {
            hold(pos, cart);
        } else if (!data.getBoolean("Gone")) {
            cart.setDeltaMovement(data.getDouble("X"), 0, data.getDouble("Z"));
            data.putBoolean("Gone", true);
        }
        cart.getPersistentData().put(KEY, data);
    }
}
