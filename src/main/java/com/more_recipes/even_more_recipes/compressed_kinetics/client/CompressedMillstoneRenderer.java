package com.more_recipes.even_more_recipes.compressed_kinetics.client;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Create's MillstoneRenderer with the recoloured cog (used when Flywheel is off). */
public class CompressedMillstoneRenderer extends KineticBlockEntityRenderer<MillstoneBlockEntity> {

    public CompressedMillstoneRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(MillstoneBlockEntity be, BlockState state) {
        return CachedBuffers.partial(CompressedKineticPartials.MILLSTONE_COG, state);
    }
}
