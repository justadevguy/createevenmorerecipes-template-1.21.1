package com.more_recipes.even_more_recipes.tiered_fluids.client;

import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.fluids.pump.PumpRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Create's pump renderer (used when Flywheel is off) with a tier's recoloured cog. */
public class TieredPumpRenderer extends PumpRenderer {

    private final TieredFluidPartials partials;

    public TieredPumpRenderer(BlockEntityRendererProvider.Context context, TieredFluidPartials partials) {
        super(context);
        this.partials = partials;
    }

    @Override
    protected SuperByteBuffer getRotatedModel(PumpBlockEntity be, BlockState state) {
        return CachedBuffers.partialFacing(partials.pumpCog, state);
    }
}
