package com.more_recipes.even_more_recipes.transport.client;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.transport.router.RouterBlockEntity;
import com.simibubi.create.content.logistics.FlapStuffs;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;

/** Flywheel drawing of a router's flap strips: one {@link FlapStuffs.Visual} per output face, like Create's belt tunnel. */
public class RouterVisual extends AbstractBlockEntityVisual<RouterBlockEntity> implements SimpleDynamicVisual {
    private final Map<Direction, FlapStuffs.Visual> flaps = new EnumMap<>(Direction.class);
    private int light;

    public RouterVisual(VisualizationContext context, RouterBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        createFlaps();
        updateFlaps(partialTick);
    }

    private void createFlaps() {
        for (Direction side : blockEntity.flapSides()) {
            var flap = new FlapStuffs.Visual(instancerProvider(), FlapStuffs.commonTransform(visualPos, side, 0), RouterPartials.PIVOT,
                Models.partial(RouterPartials.FLAP));
            flap.updateLight(light);
            flaps.put(side, flap);
        }
    }

    @Override
    public void update(float partialTick) {
        super.update(partialTick);
        _delete();
        createFlaps();
        updateFlaps(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        // the block was turned in place: the output faces moved
        List<Direction> sides = blockEntity.flapSides();
        if (sides.size() != flaps.size() || !flaps.keySet().containsAll(sides)) {
            _delete();
            createFlaps();
        }
        updateFlaps(ctx.partialTick());
    }

    private void updateFlaps(float partialTicks) {
        flaps.forEach((side, flap) -> flap.update(blockEntity.flapValue(side, partialTicks)));
    }

    @Override
    public void updateLight(float partialTick) {
        light = computePackedLight(); // kept in case the instances are recreated
        flaps.values().forEach(flap -> flap.updateLight(light));
    }

    @Override
    protected void _delete() {
        flaps.values().forEach(FlapStuffs.Visual::delete);
        flaps.clear();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        flaps.values().forEach(flap -> flap.collectCrumblingInstances(consumer));
    }
}
