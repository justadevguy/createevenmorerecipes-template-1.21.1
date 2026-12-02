package com.more_recipes.even_more_recipes.compressed_pipes;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * Compressed Fluid Pipe. Behaves like Create's Fluid Pipe, but only joins other compressed pipe-network blocks
 * (see CompressedFluidBlock). Wrenching a straight piece turns it into a Compressed Glass Fluid Pipe and
 * copper casing turns it into an Encased Compressed Fluid Pipe, just like Create's pipe.
 */
public class CompressedFluidPipeBlock extends FluidPipeBlock implements CompressedFluidBlock {

    public static final MapCodec<CompressedFluidPipeBlock> CODEC = simpleCodec(CompressedFluidPipeBlock::new);

    public CompressedFluidPipeBlock(Properties properties) {
        super(properties);
    }

    /** Create's version, except it turns into our glass pipe. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (tryRemoveBracket(context))
            return InteractionResult.SUCCESS;

        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();

        Axis axis = FluidPropagator.getStraightPipeAxis(state);
        if (axis == null) {
            // Not straight: use the axis closest to where the pipe was clicked.
            Vec3 clickLocation = context.getClickLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
            double closest = Float.MAX_VALUE;
            Direction argClosest = Direction.UP;
            for (Direction direction : Iterate.directions) {
                if (clickedFace.getAxis() == direction.getAxis())
                    continue;
                double distance = Vec3.atCenterOf(direction.getNormal()).distanceToSqr(clickLocation);
                if (distance < closest) {
                    closest = distance;
                    argClosest = direction;
                }
            }
            axis = argClosest.getAxis();
        }

        if (clickedFace.getAxis() == axis)
            return InteractionResult.PASS;
        if (!world.isClientSide) {
            FluidTransportBehaviour.cacheFlows(world, pos);
            world.setBlockAndUpdate(pos, CreateEvenMoreRecipes.COMPRESSED_GLASS_FLUID_PIPE.get().defaultBlockState()
                .setValue(GlassFluidPipeBlock.AXIS, axis)
                .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)));
            FluidTransportBehaviour.loadFlows(world, pos);
        }
        return InteractionResult.SUCCESS;
    }

    /** Create's version only re-shapes its own pipe after a bracket is removed; do the same for ours. */
    @Override
    public boolean tryRemoveBracket(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        var bracket = removeBracket(world, pos, false);
        if (bracket.isEmpty())
            return false;

        var player = context.getPlayer();
        if (!world.isClientSide && player != null && !player.isCreative())
            player.getInventory().placeItemBackInInventory(bracket.get());
        BlockState blockState = world.getBlockState(pos);
        if (!world.isClientSide && blockState.getBlock() == this) {
            Axis preferred = FluidPropagator.getStraightPipeAxis(blockState);
            Direction preferredDirection =
                preferred == null ? Direction.UP : Direction.get(AxisDirection.POSITIVE, preferred);
            BlockState updated = updateBlockState(blockState, preferredDirection, null, world, pos);
            if (updated != blockState)
                world.setBlockAndUpdate(pos, updated);
        }
        return true;
    }

    @Override
    public BlockEntityType<? extends FluidPipeBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_FLUID_PIPE_BE.get();
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return CODEC;
    }
}
