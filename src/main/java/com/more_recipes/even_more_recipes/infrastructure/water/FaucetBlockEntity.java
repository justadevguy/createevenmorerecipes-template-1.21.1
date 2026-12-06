package com.more_recipes.even_more_recipes.infrastructure.water;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Pours while the faucet is open or powered: every {@value #INTERVAL} ticks up to {@value #PER_RUN} mB (250 mB/s) from the
 * host into the fluid handler one or two blocks below, or 1000 mB into a vanilla cauldron right below (water, lava).
 */
public class FaucetBlockEntity extends SmartBlockEntity {

    public static final int INTERVAL = 4;
    public static final int PER_RUN = 50;

    public FaucetBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % INTERVAL != 0)
            return;
        BlockState state = getBlockState();
        if (!state.getValue(FaucetBlock.OPEN) && !state.getValue(FaucetBlock.POWERED))
            return;
        IFluidHandler host = FaucetBlock.hostOf(level, worldPosition, state.getValue(FaucetBlock.FACING));
        if (host == null)
            return;
        if (fillCauldron(level, host))
            return;
        for (int i = 1; i <= 2; i++) {
            IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.below(i), Direction.UP);
            if (target != null && !FluidUtil.tryFluidTransfer(target, host, PER_RUN, true).isEmpty())
                return;
        }
    }

    private boolean fillCauldron(Level level, IFluidHandler host) {
        BlockPos below = worldPosition.below();
        BlockState cauldron = level.getBlockState(below);
        boolean empty = cauldron.is(Blocks.CAULDRON);
        boolean partWater = cauldron.is(Blocks.WATER_CAULDRON) && cauldron.getValue(LayeredCauldronBlock.LEVEL) < 3;
        if (!empty && !partWater)
            return false;
        FluidStack stack = host.drain(1000, IFluidHandler.FluidAction.SIMULATE);
        if (stack.getAmount() < 1000)
            return true;
        BlockState filled;
        if (stack.getFluid().isSame(Fluids.WATER))
            filled = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
        else if (empty && stack.getFluid().isSame(Fluids.LAVA))
            filled = Blocks.LAVA_CAULDRON.defaultBlockState();
        else
            return false;
        host.drain(1000, IFluidHandler.FluidAction.EXECUTE);
        level.setBlockAndUpdate(below, filled);
        level.playSound(null, below, stack.is(FluidTags.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY,
            SoundSource.BLOCKS, 1f, 1f);
        return true;
    }
}
