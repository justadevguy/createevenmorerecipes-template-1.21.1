package com.more_recipes.even_more_recipes.compressed_kinetics.client;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Create's MillstoneRenderer with the recoloured cog (used when Flywheel is off). */
public class CompressedMillstoneRenderer extends KineticBlockEntityRenderer<MillstoneBlockEntity> {

    private final PartialModel cog;

    public CompressedMillstoneRenderer(BlockEntityRendererProvider.Context context) {
        this(context, CompressedKineticPartials.MILLSTONE_COG);
    }

    public CompressedMillstoneRenderer(BlockEntityRendererProvider.Context context, PartialModel cog) {
        super(context);
        this.cog = cog;
    }

    @Override
    protected SuperByteBuffer getRotatedModel(MillstoneBlockEntity be, BlockState state) {
        return CachedBuffers.partial(cog, state);
    }
}
