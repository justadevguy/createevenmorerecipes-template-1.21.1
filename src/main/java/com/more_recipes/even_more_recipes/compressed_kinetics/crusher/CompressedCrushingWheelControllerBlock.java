package com.more_recipes.even_more_recipes.compressed_kinetics.crusher;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlock;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Create's invisible crushing controller, driven by Compressed Crushing Wheels instead of Create's. */
public class CompressedCrushingWheelControllerBlock extends CrushingWheelControllerBlock {

    public static final MapCodec<CompressedCrushingWheelControllerBlock> CODEC =
        simpleCodec(CompressedCrushingWheelControllerBlock::new);

    public CompressedCrushingWheelControllerBlock(Properties properties) {
        super(properties);
    }

    /** Create's updateSpeed, looking for our wheels. */
    @Override
    public void updateSpeed(BlockState state, LevelAccessor world, BlockPos pos) {
        withBlockEntityDo(world, pos, be -> {
            if (!state.getValue(VALID)) {
                if (be.crushingspeed != 0) {
                    be.crushingspeed = 0;
                    be.sendData();
                }
                return;
            }

            for (Direction d : Iterate.directions) {
                BlockState neighbour = world.getBlockState(pos.relative(d));
                if (!neighbour.is(wheelBlock()))
                    continue;
                if (neighbour.getValue(BlockStateProperties.AXIS) == d.getAxis())
                    continue;
                BlockEntity adjBE = world.getBlockEntity(pos.relative(d));
                if (!(adjBE instanceof CrushingWheelBlockEntity wheel))
                    continue;
                be.crushingspeed = Math.abs(wheel.getSpeed() / 50f);
                be.sendData();

                wheel.award(AllAdvancements.CRUSHING_WHEEL);
                if (Math.abs(wheel.getSpeed()) > AllConfigs.server().kinetics.maxRotationSpeed.get() - 1)
                    wheel.award(AllAdvancements.CRUSHER_MAXED);
                break;
            }
        });
    }

    /** The wheels that drive this controller. */
    protected Block wheelBlock() {
        return CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL.get();
    }

    @Override
    public BlockEntityType<? extends CrushingWheelControllerBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL_CONTROLLER_BE.get();
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }
}
