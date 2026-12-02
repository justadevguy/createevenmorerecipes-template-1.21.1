package com.more_recipes.even_more_recipes.compressed_pipes;

import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Compressed Glass Fluid Pipe: a straight Compressed Fluid Pipe with a window, made by wrenching one. */
public class CompressedGlassFluidPipeBlock extends GlassFluidPipeBlock implements CompressedFluidBlock {

    public CompressedGlassFluidPipeBlock(Properties properties) {
        super(properties);
    }

    /** Copper casing on the glass pipe makes an Encased Compressed Fluid Pipe (Create's version makes its own). */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!AllBlocks.COPPER_CASING.isIn(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        BlockState newState = CreateEvenMoreRecipes.COMPRESSED_ENCASED_FLUID_PIPE.get().defaultBlockState();
        for (Direction d : Iterate.directionsInAxis(getAxis(state)))
            newState = newState.setValue(EncasedPipeBlock.FACING_TO_PROPERTY_MAP.get(d), true);
        FluidTransportBehaviour.cacheFlows(level, pos);
        level.setBlockAndUpdate(pos, newState);
        FluidTransportBehaviour.loadFlows(level, pos);
        return ItemInteractionResult.SUCCESS;
    }

    /** Wrenching turns it back into a Compressed Fluid Pipe. */
    @Override
    public BlockState toRegularPipe(LevelAccessor world, BlockPos pos, BlockState state) {
        Direction side = Direction.get(AxisDirection.POSITIVE, state.getValue(AXIS));
        Map<Direction, BooleanProperty> properties = FluidPipeBlock.PROPERTY_BY_DIRECTION;
        CompressedFluidPipeBlock pipe = CreateEvenMoreRecipes.COMPRESSED_FLUID_PIPE.get();
        return pipe.updateBlockState(pipe.defaultBlockState()
            .setValue(properties.get(side), true)
            .setValue(properties.get(side.getOpposite()), true), side, null, world, pos);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        return new ItemStack(CreateEvenMoreRecipes.COMPRESSED_FLUID_PIPE.get());
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, BlockEntity be) {
        return ItemRequirement.of(CreateEvenMoreRecipes.COMPRESSED_FLUID_PIPE.get().defaultBlockState(), be);
    }

    @Override
    public BlockEntityType<? extends StraightPipeBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_GLASS_FLUID_PIPE_BE.get();
    }
}
