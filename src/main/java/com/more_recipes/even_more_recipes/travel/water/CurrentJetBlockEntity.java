package com.more_recipes.even_more_recipes.travel.water;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Pushes the boats in a line ahead of the jet, up to the first full block. */
public class CurrentJetBlockEntity extends KineticBlockEntity {

    private int clear;

    public CurrentJetBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    @Override
    public void initialize() {
        super.initialize();
        scan();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        scan();
    }

    /** The jet may sit under the water, so the line is cut only where neither its level nor the one above is open. */
    private void scan() {
        if (!(getBlockState().getBlock() instanceof CurrentJetBlock jet))
            return;
        Direction facing = getBlockState().getValue(CurrentJetBlock.HORIZONTAL_FACING);
        int found = 0;
        while (found < jet.range) {
            BlockPos pos = worldPosition.relative(facing, found + 1);
            if (level.isLoaded(pos) && level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)
                && level.getBlockState(pos.above()).isCollisionShapeFullBlock(level, pos.above()))
                break;
            found++;
        }
        clear = found;
    }

    @Override
    public void tick() {
        super.tick();
        if (clear <= 0 || isOverStressed() || Math.abs(getSpeed()) < 16
            || !(getBlockState().getBlock() instanceof CurrentJetBlock jet))
            return;
        Direction facing = getBlockState().getValue(CurrentJetBlock.HORIZONTAL_FACING);
        double speed = Math.min(jet.cap, Math.abs(getSpeed()) / jet.perRpm);
        Vec3 from = Vec3.atCenterOf(worldPosition);
        Vec3 to = from.add(Vec3.atLowerCornerOf(facing.getNormal()).scale(clear));
        for (Boat boat : Boating.along(level, worldPosition, from, to, 1.2, 1, 2.5))
            Boating.steer(level, worldPosition, boat, from, to, speed);
    }
}
