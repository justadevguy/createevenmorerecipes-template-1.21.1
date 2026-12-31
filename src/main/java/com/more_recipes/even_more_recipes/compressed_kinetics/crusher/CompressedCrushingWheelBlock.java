package com.more_recipes.even_more_recipes.compressed_kinetics.crusher;

import static com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlock.VALID;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlock;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlock;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Create's crushing wheel, paired only with other Compressed Crushing Wheels. Between a pair it places a
 * {@link CompressedCrushingWheelControllerBlock} instead of Create's controller. The methods below are Create's, with
 * its wheel and controller blocks swapped for ours.
 */
public class CompressedCrushingWheelBlock extends CrushingWheelBlock {

    /** Stress per RPM compared to Create's crushing wheel. */
    public static final double STRESS_MULTIPLIER = 8;

    public CompressedCrushingWheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends CrushingWheelBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL_BE.get();
    }

    /** The wheel block this one pairs with (itself: the Supercompressed wheel overrides these three). */
    protected Block wheelBlock() {
        return CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL.get();
    }

    /** The invisible controller placed between a pair. */
    protected CompressedCrushingWheelControllerBlock controllerBlock() {
        return CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL_CONTROLLER.get();
    }

    private boolean isWheel(BlockState state) {
        return state.is(wheelBlock());
    }

    private boolean isController(BlockState state) {
        return state.is(controllerBlock());
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        for (Direction d : Iterate.directions) {
            if (d.getAxis() == state.getValue(AXIS))
                continue;
            if (isController(level.getBlockState(pos.relative(d))))
                level.removeBlock(pos.relative(d), isMoving);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public void updateControllers(BlockState state, Level world, BlockPos pos, Direction side) {
        if (side.getAxis() == state.getValue(AXIS))
            return;
        if (world == null)
            return;

        BlockPos controllerPos = pos.relative(side);
        BlockPos otherWheelPos = pos.relative(side, 2);

        BlockState controllerState = world.getBlockState(controllerPos);
        boolean controllerExists = isController(controllerState);
        boolean controllerIsValid = controllerExists && controllerState.getValue(VALID);
        Direction controllerOldDirection = controllerExists ? controllerState.getValue(CrushingWheelControllerBlock.FACING) : null;

        boolean controllerShouldExist = false;
        boolean controllerShouldBeValid = false;
        Direction controllerNewDirection = Direction.DOWN;

        BlockState otherState = world.getBlockState(otherWheelPos);
        if (isWheel(otherState)) {
            controllerShouldExist = true;

            CrushingWheelBlockEntity be = getBlockEntity(world, pos);
            CrushingWheelBlockEntity otherBE = getBlockEntity(world, otherWheelPos);

            if (be != null && otherBE != null && (be.getSpeed() > 0) != (otherBE.getSpeed() > 0)
                && be.getSpeed() != 0 && otherBE.getSpeed() != 0) {
                Axis wheelAxis = state.getValue(AXIS);
                Axis sideAxis = side.getAxis();
                int controllerADO = Math.round(Math.signum(be.getSpeed())) * side.getAxisDirection().getStep();
                Vec3 controllerDirVec = new Vec3(wheelAxis == Axis.X ? 1 : 0, wheelAxis == Axis.Y ? 1 : 0,
                    wheelAxis == Axis.Z ? 1 : 0).cross(
                    new Vec3(sideAxis == Axis.X ? 1 : 0, sideAxis == Axis.Y ? 1 : 0, sideAxis == Axis.Z ? 1 : 0));

                controllerNewDirection = Direction.getNearest(controllerDirVec.x * controllerADO,
                    controllerDirVec.y * controllerADO, controllerDirVec.z * controllerADO);
                controllerShouldBeValid = true;
            }
            if (otherState.getValue(AXIS) != state.getValue(AXIS))
                controllerShouldExist = false;
        }

        if (!controllerShouldExist) {
            if (controllerExists)
                world.setBlockAndUpdate(controllerPos, Blocks.AIR.defaultBlockState());
            return;
        }

        CompressedCrushingWheelControllerBlock controller = controllerBlock();
        if (!controllerExists) {
            if (!controllerState.canBeReplaced())
                return;
            world.setBlockAndUpdate(controllerPos, controller.defaultBlockState()
                .setValue(VALID, controllerShouldBeValid)
                .setValue(CrushingWheelControllerBlock.FACING, controllerNewDirection));
        } else if (controllerIsValid != controllerShouldBeValid || controllerOldDirection != controllerNewDirection) {
            world.setBlockAndUpdate(controllerPos, controllerState
                .setValue(VALID, controllerShouldBeValid)
                .setValue(CrushingWheelControllerBlock.FACING, controllerNewDirection));
        }

        controller.updateSpeed(world.getBlockState(controllerPos), world, controllerPos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction direction : Iterate.directions) {
            BlockState neighbour = level.getBlockState(pos.relative(direction));
            Axis axis = state.getValue(AXIS);
            if (isController(neighbour) && direction.getAxis() != axis)
                return false;
            if (!isWheel(neighbour))
                continue;
            if (neighbour.getValue(AXIS) != axis || axis != direction.getAxis())
                return false;
        }
        return true;
    }
}
