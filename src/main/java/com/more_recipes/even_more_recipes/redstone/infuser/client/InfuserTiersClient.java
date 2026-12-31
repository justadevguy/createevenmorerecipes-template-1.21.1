package com.more_recipes.even_more_recipes.redstone.infuser.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.redstone.infuser.ChargeInfuserBlockEntity;
import com.more_recipes.even_more_recipes.redstone.infuser.InfuserTiers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of the Compressed, Parallel and Routed Charge Infusers: each tier's armature (a Y-authored partial for
 * Flywheel, X and Z ones for the renderer used without it, as on the plain infuser). The lanes draw their own armature
 * with the master's tier partials and turn at the master's speed.
 */
public final class InfuserTiersClient {

    /** One tier's partials. */
    private record Armature(PartialModel y, PartialModel x, PartialModel z) {
        static Armature of(String id) {
            return new Armature(SpinningPartRenderer.partial(id + "/armature"), SpinningPartRenderer.partial(id + "/armature_x"),
                SpinningPartRenderer.partial(id + "/armature_z"));
        }
    }

    private static final Armature COMPRESSED = Armature.of("compressed_charge_infuser");
    private static final Armature SUPER = Armature.of("supercompressed_charge_infuser");
    private static final Armature PARALLEL = Armature.of("parallel_charge_infuser");
    private static final Armature ROUTED = Armature.of("routed_charge_infuser");

    private InfuserTiersClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(InfuserTiersClient::registerRenderers);
        modEventBus.addListener(InfuserTiersClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        renderer(event, InfuserTiers.COMPRESSED.type().get(), COMPRESSED);
        renderer(event, SupercompressedMachines.CHARGE_INFUSER.type().get(), SUPER);
        renderer(event, InfuserTiers.PARALLEL.type().get(), PARALLEL);
        renderer(event, InfuserTiers.PARALLEL_LANE.type().get(), PARALLEL);
        renderer(event, InfuserTiers.ROUTED.type().get(), ROUTED);
        renderer(event, InfuserTiers.ROUTED_LANE.type().get(), ROUTED);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        visual(InfuserTiers.COMPRESSED.type().get(), COMPRESSED);
        visual(SupercompressedMachines.CHARGE_INFUSER.type().get(), SUPER);
        visual(InfuserTiers.PARALLEL.type().get(), PARALLEL);
        visual(InfuserTiers.PARALLEL_LANE.type().get(), PARALLEL);
        visual(InfuserTiers.ROUTED.type().get(), ROUTED);
        visual(InfuserTiers.ROUTED_LANE.type().get(), ROUTED);
    }

    private static <BE extends ChargeInfuserBlockEntity> void renderer(EntityRenderersEvent.RegisterRenderers event,
                                                                       BlockEntityType<BE> type, Armature armature) {
        event.registerBlockEntityRenderer(type, context -> new Renderer<>(context, armature));
    }

    private static <BE extends ChargeInfuserBlockEntity> void visual(BlockEntityType<BE> type, Armature armature) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory(SingleAxisRotatingVisual.of(armature.y()))
            .skipVanillaRender(be -> true)
            .apply();
    }

    private static class Renderer<BE extends ChargeInfuserBlockEntity> extends KineticBlockEntityRenderer<BE> {

        private final Armature armature;

        Renderer(BlockEntityRendererProvider.Context context, Armature armature) {
            super(context);
            this.armature = armature;
        }

        @Override
        protected SuperByteBuffer getRotatedModel(BE be, BlockState state) {
            return CachedBuffers.partial(getRotationAxisOf(be) == Axis.X ? armature.x() : armature.z(), state);
        }
    }
}
