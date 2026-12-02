package com.more_recipes.even_more_recipes.compressed_pipes;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

/** Encased Compressed Fluid Pipe: a Compressed Fluid Pipe covered with Copper Casing. Wrench to remove the casing. */
public class CompressedEncasedPipeBlock extends EncasedPipeBlock implements CompressedFluidBlock {

    public CompressedEncasedPipeBlock(Properties properties) {
        super(properties, AllBlocks.COPPER_CASING::get);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        return new ItemStack(CreateEvenMoreRecipes.COMPRESSED_FLUID_PIPE.get());
    }

    /** Create's version, except it turns back into our pipe. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (world.isClientSide)
            return InteractionResult.SUCCESS;

        world.levelEvent(2001, pos, Block.getId(state)); // block break particles
        CompressedFluidPipeBlock pipe = CreateEvenMoreRecipes.COMPRESSED_FLUID_PIPE.get();
        BlockState equivalentPipe = transferSixWayProperties(state, pipe.defaultBlockState());

        Direction firstFound = Direction.UP;
        for (Direction d : Iterate.directions)
            if (state.getValue(FACING_TO_PROPERTY_MAP.get(d))) {
                firstFound = d;
                break;
            }

        FluidTransportBehaviour.cacheFlows(world, pos);
        world.setBlockAndUpdate(pos, pipe.updateBlockState(equivalentPipe, firstFound, null, world, pos));
        FluidTransportBehaviour.loadFlows(world, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, BlockEntity be) {
        return ItemRequirement.of(CreateEvenMoreRecipes.COMPRESSED_FLUID_PIPE.get().defaultBlockState(), be);
    }

    @Override
    public BlockEntityType<? extends FluidPipeBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_ENCASED_FLUID_PIPE_BE.get();
    }
}
