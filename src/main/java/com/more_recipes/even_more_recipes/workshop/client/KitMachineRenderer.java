package com.more_recipes.even_more_recipes.workshop.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.util.BottomShaftRenderer;
import com.more_recipes.even_more_recipes.workshop.machine.kit.KitMachineBlockEntity;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/**
 * Base of a {@link MachineKit} machine's own renderer: the shaft is drawn already (by Flywheel or here), {@link #renderParts} adds
 * moving parts, items or fluids of all three tiers. Set it with {@link MachineKitClient#renderer} in the holder's client init:
 * <pre>{@code
 * MachineKitClient.renderer(PlasticWorks.BLOW_MOULDER, BlowMoulderRenderer::new);
 * }</pre>
 */
public abstract class KitMachineRenderer extends BottomShaftRenderer<KitMachineBlockEntity> {

    protected KitMachineRenderer(BlockEntityRendererProvider.Context context, Direction shaftSide) {
        super(context, shaftSide);
    }

    @Override
    protected final void renderSafe(KitMachineBlockEntity machine, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light,
                                    int overlay) {
        super.renderSafe(machine, partialTicks, ms, buffer, light, overlay); // nothing with Flywheel, whose visual draws the shaft
        renderParts(machine, partialTicks, ms, buffer, light, overlay);
    }

    /** Called every frame, with and without Flywheel. {@code machine.clientState()} and {@code progressPercent()} say what it does. */
    protected abstract void renderParts(KitMachineBlockEntity machine, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light,
                                        int overlay);

    /** Draws a part turning with the machine's shaft about the middle of the block. */
    protected static void spin(PartialModel part, KitMachineBlockEntity machine, PoseStack ms, MultiBufferSource buffer, int light) {
        renderRotatingBuffer(machine, CachedBuffers.partial(part, machine.getBlockState()), ms, buffer.getBuffer(RenderType.cutoutMipped()),
            light);
    }
}
