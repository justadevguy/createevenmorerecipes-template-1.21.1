package com.more_recipes.even_more_recipes.workshop.sifter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Both sifters without Flywheel: the spinning sieve (the base renderer draws it) plus the tray of the fitted mesh at
 * the same rotation. The Blazesteel tray is drawn at full brightness. With Flywheel on, {@link SifterVisual} does this.
 */
public class SifterRenderer extends KineticBlockEntityRenderer<SifterBlockEntity> {

    private final PartialModel sieve;

    public SifterRenderer(BlockEntityRendererProvider.Context context, PartialModel sieve) {
        super(context);
        this.sieve = sieve;
    }

    @Override
    protected SuperByteBuffer getRotatedModel(SifterBlockEntity be, BlockState state) {
        return CachedBuffers.partial(sieve, state);
    }

    @Override
    protected void renderSafe(SifterBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        ItemStack mesh = be.inputInv.getStackInSlot(SifterBlockEntity.MESH_SLOT);
        PartialModel tray = SifterClient.trayFor(mesh);
        if (tray == null)
            return;
        BlockState state = getRenderedBlockState(be);
        renderRotatingBuffer(be, CachedBuffers.partial(tray, state), ms, buffer.getBuffer(getRenderType(be, state)),
            SifterClient.glows(mesh) ? LightTexture.FULL_BRIGHT : light);
    }
}
