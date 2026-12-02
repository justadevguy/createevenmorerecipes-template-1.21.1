package com.more_recipes.even_more_recipes.compressed_kinetics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlock;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperBufferFactory;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferCache;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's water wheel renderer (used when Flywheel is off), built from our recoloured wheel instead of Create's.
 * The wheel still takes the planks it was given, through Create's generateModel.
 */
public class CompressedWaterWheelRenderer extends WaterWheelRenderer<WaterWheelBlockEntity> {

    public CompressedWaterWheelRenderer(BlockEntityRendererProvider.Context context) {
        super(context, false);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(WaterWheelBlockEntity be, BlockState state) {
        // Create's cache compartment; the key holds our block state, so it never matches Create's own entries.
        ModelKey key = new ModelKey(false, state, be.material);
        return SuperByteBufferCache.getInstance().get(WATER_WHEEL, key, () -> {
            BakedModel model = WaterWheelRenderer.generateModel(CompressedKineticPartials.WATER_WHEEL.get(), key.material());
            PoseStack transform = CachedBuffers.rotateToFaceVertical(key.state().getValue(WaterWheelBlock.FACING)).get();
            return SuperBufferFactory.getInstance().createForBlock(model, Blocks.AIR.defaultBlockState(), transform);
        });
    }
}
