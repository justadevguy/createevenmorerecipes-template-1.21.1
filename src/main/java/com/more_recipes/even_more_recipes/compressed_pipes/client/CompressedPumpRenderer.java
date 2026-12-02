package com.more_recipes.even_more_recipes.compressed_pipes.client;

import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.fluids.pump.PumpRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Create's pump renderer (used when Flywheel is off) with the recoloured cog. */
public class CompressedPumpRenderer extends PumpRenderer {

    public CompressedPumpRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(PumpBlockEntity be, BlockState state) {
        return CachedBuffers.partialFacing(CompressedPipePartials.PUMP_COG, state);
    }
}
