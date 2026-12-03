package com.more_recipes.even_more_recipes.tiered_fluids;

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

/** A tiered Encased Fluid Pipe: the tier's Fluid Pipe covered with Copper Casing. Wrench to remove the casing. */
public class TieredEncasedPipeBlock extends EncasedPipeBlock implements TieredFluidBlock {

    private final FluidTier tier;

    public TieredEncasedPipeBlock(Properties properties, FluidTier tier) {
        super(properties, AllBlocks.COPPER_CASING::get);
        this.tier = tier;
    }

    @Override
    public FluidTier tier() {
        return tier;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        return new ItemStack(FluidSet.of(tier).pipe.get());
    }

    /** Create's version, except it turns back into our pipe. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (world.isClientSide)
            return InteractionResult.SUCCESS;

        world.levelEvent(2001, pos, Block.getId(state)); // block break particles
        TieredFluidPipeBlock pipe = FluidSet.of(tier).pipe.get();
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
        return ItemRequirement.of(FluidSet.of(tier).pipe.get().defaultBlockState(), be);
    }

    @Override
    public BlockEntityType<? extends FluidPipeBlockEntity> getBlockEntityType() {
        return FluidSet.of(tier).encasedPipeBe.get();
    }
}
