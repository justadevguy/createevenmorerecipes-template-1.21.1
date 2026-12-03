package com.more_recipes.even_more_recipes.compressed_packager.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_packager.PackagerDriveBlockEntity;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Packager Drive's moving parts: the half shaft at the back (as {@link BackShaftRenderer}) and a small cog on
 * it, seen through the see-through cage sides. Both are modelled pointing south and turned to the block's facing.
 * The renderer is the fallback when Flywheel is off; {@link Visual} is the normal path.
 */
public class PackagerDriveRenderer extends BackShaftRenderer<PackagerDriveBlockEntity> {

    public static final PartialModel COG =
        PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/packager_drive/cog"));

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public PackagerDriveRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(PackagerDriveBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        BlockState state = be.getBlockState();
        renderRotatingBuffer(be, CachedBuffers.partialFacing(COG, state, facing(state)), ms,
            buffer.getBuffer(getRenderType(be, state)), light);
    }

    private static Direction facing(BlockState state) {
        return state.getValue(DirectionalKineticBlock.FACING);
    }

    public static class Visual extends KineticBlockEntityVisual<PackagerDriveBlockEntity> {

        private final RotatingInstance shaft;
        private final RotatingInstance cog;

        public Visual(VisualizationContext context, PackagerDriveBlockEntity be, float partialTick) {
            super(context, be, partialTick);
            Direction facing = facing(be.getBlockState());
            shaft = part(be, AllPartialModels.SHAFT_HALF, facing.getOpposite());
            cog = part(be, COG, facing);
        }

        private RotatingInstance part(PackagerDriveBlockEntity be, PartialModel model, Direction towards) {
            RotatingInstance instance = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(model))
                .createInstance()
                .rotateToFace(Direction.SOUTH, towards)
                .setup(be)
                .setPosition(getVisualPosition());
            instance.setChanged();
            return instance;
        }

        @Override
        public void update(float partialTick) {
            shaft.setup(blockEntity).setChanged();
            cog.setup(blockEntity).setChanged();
        }

        @Override
        public void updateLight(float partialTick) {
            relight(shaft, cog);
        }

        @Override
        protected void _delete() {
            shaft.delete();
            cog.delete();
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            consumer.accept(shaft);
            consumer.accept(cog);
        }
    }
}
