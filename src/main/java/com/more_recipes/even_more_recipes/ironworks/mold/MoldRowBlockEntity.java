package com.more_recipes.even_more_recipes.ironworks.mold;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasterBlockEntity;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity for the master and side lanes of a Parallel or Routed Mold Row.
 * Each lane is a full {@link SandCasterBlockEntity} whose speed comes from the master.
 */
public class MoldRowBlockEntity extends SandCasterBlockEntity implements RoutedMachine {

    private final ParallelTier tier;
    private LaneRoutes routes;

    public MoldRowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state);
        this.tier = tier;
        if (isMaster() && tier.routed())
            routes = new LaneRoutes(3);
    }

    public boolean isMaster() {
        return getBlockState().getBlock() instanceof MoldRowBlock;
    }

    @Override
    public float getSpeed() {
        if (isMaster())
            return super.getSpeed();
        MoldRowBlockEntity master = master();
        return master != null ? master.getSpeed() : 0f;
    }

    public @Nullable MoldRowBlockEntity master() {
        if (isMaster())
            return this;
        if (level == null)
            return null;
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof MoldRowLaneBlock))
            return null;
        Axis axis = state.getValue(MoldRowLaneBlock.HORIZONTAL_AXIS);
        Direction toMaster = Direction.fromAxisAndDirection(axis,
            state.getValue(MoldRowLaneBlock.POSITIVE) ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
        return level.getBlockEntity(worldPosition.relative(toMaster)) instanceof MoldRowBlockEntity m && m.isMaster() ? m : null;
    }

    public int laneIndex() {
        if (isMaster())
            return 1;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof MoldRowLaneBlock)
            return state.getValue(MoldRowLaneBlock.POSITIVE) ? 2 : 0;
        return 1;
    }

    public @Nullable LaneRoutes routes() {
        MoldRowBlockEntity m = master();
        return m != null ? m.routes : null;
    }

    @Override
    public boolean isRouted() {
        return tier.routed();
    }

    @Override
    public int routeCount() {
        return 3;
    }

    @Override
    public LaneRoute route(int lane) {
        MoldRowBlockEntity m = master();
        return m != null && m.routes != null ? m.routes.get(lane) : LaneRoute.EMPTY;
    }

    @Override
    public void setRoute(int lane, LaneRoute route) {
        MoldRowBlockEntity m = master();
        if (m != null && m.routes != null) {
            m.routes.set(lane, route);
            m.setChanged();
            m.sendData();
        }
    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (routes != null)
            routes.write(tag);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (routes != null)
            routes.read(tag);
    }
}
