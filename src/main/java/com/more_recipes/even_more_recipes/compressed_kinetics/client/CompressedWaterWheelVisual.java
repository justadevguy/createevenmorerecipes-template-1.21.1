package com.more_recipes.even_more_recipes.compressed_kinetics.client;

import java.util.function.Consumer;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelRenderer;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.baked.BakedModelBuilder;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.world.level.block.state.BlockState;

/** Create's WaterWheelVisual, built from our recoloured wheel (one model per planks material). */
public class CompressedWaterWheelVisual extends KineticBlockEntityVisual<WaterWheelBlockEntity> {

    private static final RendererReloadCache<BlockState, Model> MODEL_CACHE = new RendererReloadCache<>(
        material -> new BakedModelBuilder(
            WaterWheelRenderer.generateModel(CompressedKineticPartials.WATER_WHEEL.get(), material)).build());

    private BlockState lastMaterial;
    private RotatingInstance rotatingModel;

    public CompressedWaterWheelVisual(VisualizationContext context, WaterWheelBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        setupInstance();
    }

    private void setupInstance() {
        lastMaterial = blockEntity.material;
        rotatingModel = instancerProvider().instancer(AllInstanceTypes.ROTATING, MODEL_CACHE.get(blockEntity.material))
            .createInstance();
        rotatingModel.setup(blockEntity)
            .setPosition(getVisualPosition())
            .rotateToFace(rotationAxis())
            .setChanged();
    }

    @Override
    public void update(float pt) {
        if (lastMaterial != blockEntity.material) {
            rotatingModel.delete();
            setupInstance();
        } else {
            rotatingModel.setup(blockEntity)
                .setChanged();
        }
    }

    @Override
    public void updateLight(float partialTick) {
        relight(rotatingModel);
    }

    @Override
    protected void _delete() {
        rotatingModel.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(rotatingModel);
    }
}
