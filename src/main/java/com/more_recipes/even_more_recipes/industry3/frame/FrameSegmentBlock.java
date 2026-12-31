package com.more_recipes.even_more_recipes.industry3.frame;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A stackable segment of a framework multiblock. It has no block entity (so hundreds cost nothing); the controller
 * scans them. A neighbour change asks every adjacent controller for a new scan.
 */
public class FrameSegmentBlock extends Block {

    public enum Role { BODY, SPECIAL, RELIEF, /** Zero weight: only joins the structure so it can be wrapped (Insulated Casing, Glass Roof). */ CASING }

    private final @Nullable FrameMachine machine;
    private final Role role;
    private final FrameTier tier;

    public FrameSegmentBlock(Properties properties, @Nullable FrameMachine machine, Role role, FrameTier tier) {
        super(properties);
        this.machine = machine;
        this.role = role;
        this.tier = tier;
    }

    /** The machine this segment belongs to; null for the Relief Hatch, which joins any structure. */
    public @Nullable FrameMachine machine() {
        return machine;
    }

    public Role role() {
        return role;
    }

    public FrameTier tier() {
        return tier;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        notifyControllers(level, pos);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        notifyControllers(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
        if (!state.is(newState.getBlock()))
            notifyControllers(level, pos);
    }

    /** Controllers re-scan on their own every second; this just makes a change show up quickly for the near ones. */
    private static void notifyControllers(Level level, BlockPos pos) {
        if (level.isClientSide)
            return;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values())
            if (level.getBlockEntity(pos.relative(dir)) instanceof FrameControllerBlockEntity controller)
                controller.requestScan();
    }
}
