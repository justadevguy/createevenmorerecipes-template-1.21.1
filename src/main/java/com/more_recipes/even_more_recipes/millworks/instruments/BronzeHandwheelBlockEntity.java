package com.more_recipes.even_more_recipes.millworks.instruments;

import com.more_recipes.even_more_recipes.millworks.instruments.client.MillInstrumentsClient;
import com.simibubi.create.content.kinetics.crank.HandCrankBlock;
import com.simibubi.create.content.kinetics.crank.HandCrankBlockEntity;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** The Handwheel's block entity: Create's crank logic, its own stress key and its own wheel. */
public class BronzeHandwheelBlockEntity extends HandCrankBlockEntity {

    public BronzeHandwheelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected Block getStressConfigKey() {
        return MillInstruments.BRONZE_HANDWHEEL.get();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public SuperByteBuffer getRenderedHandle() {
        BlockState blockState = getBlockState();
        Direction facing = blockState.getOptionalValue(HandCrankBlock.FACING).orElse(Direction.UP);
        return CachedBuffers.partialFacing(MillInstrumentsClient.HANDWHEEL_WHEEL, blockState, facing.getOpposite());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void tickAudio() {
        // No cranking sound: Create's is tied to its own block.
    }
}
