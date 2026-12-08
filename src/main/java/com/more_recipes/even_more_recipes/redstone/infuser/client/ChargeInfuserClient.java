package com.more_recipes.even_more_recipes.redstone.infuser.client;

import com.more_recipes.even_more_recipes.redstone.infuser.ChargeInfuserBlockEntity;
import com.more_recipes.even_more_recipes.redstone.infuser.ChargeInfusers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Charge Infuser's armature (a copper-wound rotor): Flywheel spins the Y-aligned partial and turns it to the block's
 * axis; without Flywheel the renderer picks the partial already aligned with the axis (X or Z), because Create's kinetic
 * transform only spins a model about its axis.
 */
public final class ChargeInfuserClient {

    public static final PartialModel ARMATURE = SpinningPartRenderer.partial("charge_infuser/armature");
    public static final PartialModel ARMATURE_X = SpinningPartRenderer.partial("charge_infuser/armature_x");
    public static final PartialModel ARMATURE_Z = SpinningPartRenderer.partial("charge_infuser/armature_z");

    private ChargeInfuserClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ChargeInfuserClient::registerRenderers);
        modEventBus.addListener(ChargeInfuserClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ChargeInfusers.INFUSER.type().get(), context -> new Renderer(context));
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(ChargeInfusers.INFUSER.type().get())
            .factory(SingleAxisRotatingVisual.of(ARMATURE))
            .skipVanillaRender(be -> true)
            .apply();
    }

    private static class Renderer extends KineticBlockEntityRenderer<ChargeInfuserBlockEntity> {

        Renderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(ChargeInfuserBlockEntity be, BlockState state) {
            return CachedBuffers.partial(getRotationAxisOf(be) == Axis.X ? ARMATURE_X : ARMATURE_Z, state);
        }
    }
}
