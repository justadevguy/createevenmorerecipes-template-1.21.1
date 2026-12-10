package com.more_recipes.even_more_recipes.drivetrain.stage1;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A cogwheel with no axial shaft connections: meshes solely through its gear teeth.
 */
public class StubCogwheelBlock extends CogWheelBlock {

    public StubCogwheelBlock(Properties properties) {
        super(false, properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return DrivetrainStage1.STUB_COGWHEEL_BE.get();
    }
}
