package com.more_recipes.even_more_recipes.millworks.steam.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.millworks.steam.SteamConsumerBlock;
import com.more_recipes.even_more_recipes.millworks.steam.SteamHammerBlockEntity;
import com.more_recipes.even_more_recipes.millworks.steam.SteamTurbineBlockEntity;
import com.more_recipes.even_more_recipes.millworks.steam.SteamWorks;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of Millworks stage M1: the Steam Hammer's moving head (a plain block entity renderer: the hammer is no
 * kinetic block, so Flywheel never takes it over) and the Steam Turbine's rotor (renderer without Flywheel, visual with
 * it). The partial models are created here, in the static fields, when the client mod constructor loads this class.
 */
public final class SteamWorksClient {

    private static ResourceLocation model(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path);
    }

    /** The turbine rotors, Y-aligned (turned to the block's axis and spun by Create's rotating visuals). */
    public static final PartialModel ROTOR = PartialModel.of(model("steam_turbine/rotor"));
    public static final PartialModel COMPRESSED_ROTOR = PartialModel.of(model("compressed_steam_turbine/rotor"));

    /** The hammer's parts, written for a hammer whose head hangs to the south (turned to the real direction). */
    public static final PartialModel HAMMER_ARM = PartialModel.of(model("steam_hammer/arm"));
    public static final PartialModel HAMMER_HEAD = PartialModel.of(model("steam_hammer/head"));
    public static final PartialModel HAMMER_PISTON = PartialModel.of(model("steam_hammer/piston"));
    public static final PartialModel COMPRESSED_HAMMER_ARM = PartialModel.of(model("compressed_steam_hammer/arm"));
    public static final PartialModel COMPRESSED_HAMMER_HEAD = PartialModel.of(model("compressed_steam_hammer/head"));
    public static final PartialModel COMPRESSED_HAMMER_PISTON = PartialModel.of(model("compressed_steam_hammer/piston"));

    private SteamWorksClient() {}

    /** From {@code MillworksClient.init}: the model partials above exist once this class is loaded. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SteamWorksClient::registerRenderers);
        modEventBus.addListener(SteamWorksClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(SteamWorks.STEAM_HAMMER_BE.get(),
            c -> new HammerRenderer(HAMMER_ARM, HAMMER_HEAD, HAMMER_PISTON));
        event.registerBlockEntityRenderer(SteamWorks.COMPRESSED_STEAM_HAMMER_BE.get(),
            c -> new HammerRenderer(COMPRESSED_HAMMER_ARM, COMPRESSED_HAMMER_HEAD, COMPRESSED_HAMMER_PISTON));
        event.registerBlockEntityRenderer(SteamWorks.STEAM_TURBINE_BE.get(), c -> new RotorRenderer(c, ROTOR));
        event.registerBlockEntityRenderer(SteamWorks.COMPRESSED_STEAM_TURBINE_BE.get(), c -> new RotorRenderer(c, COMPRESSED_ROTOR));
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        rotorVisual(SteamWorks.STEAM_TURBINE_BE.get(), ROTOR);
        rotorVisual(SteamWorks.COMPRESSED_STEAM_TURBINE_BE.get(), COMPRESSED_ROTOR);
    }

    private static void rotorVisual(BlockEntityType<SteamTurbineBlockEntity> type, PartialModel rotor) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory((context, be, partialTick) -> new SingleAxisRotatingVisual<>(context, be, partialTick, Direction.UP,
                Models.partial(rotor)))
            .skipVanillaRender(be -> true)
            .apply();
    }

    /** The rotor, Flywheel off. */
    private static class RotorRenderer extends KineticBlockEntityRenderer<SteamTurbineBlockEntity> {
        private final PartialModel rotor;

        RotorRenderer(BlockEntityRendererProvider.Context context, PartialModel rotor) {
            super(context);
            this.rotor = rotor;
        }

        @Override
        protected SuperByteBuffer getRotatedModel(SteamTurbineBlockEntity be, BlockState state) {
            Axis axis = ((IRotate) state.getBlock()).getRotationAxis(state);
            return CachedBuffers.partialFacingVertical(rotor, state, Direction.fromAxisAndDirection(axis, AxisDirection.POSITIVE));
        }
    }

    /** The hammer's arm, and the head and piston rod that drop and rise with the stroke. */
    private static class HammerRenderer implements BlockEntityRenderer<SteamHammerBlockEntity> {
        /** Height of the head's top at rest, in blocks (the arm's underside). */
        private static final float REST = 12 / 16f;

        private final PartialModel arm;
        private final PartialModel head;
        private final PartialModel piston;

        HammerRenderer(PartialModel arm, PartialModel head, PartialModel piston) {
            this.arm = arm;
            this.head = head;
            this.piston = piston;
        }

        @Override
        public void render(SteamHammerBlockEntity be, float partialTick, PoseStack ms, MultiBufferSource buffer, int light,
                           int overlay) {
            BlockState state = be.getBlockState();
            Direction out = SteamConsumerBlock.outward(state);
            var builder = buffer.getBuffer(RenderType.solid());
            CachedBuffers.partialFacing(arm, state, out).light(light).renderInto(ms, builder);
            float drop = be.headDrop(partialTick);
            CachedBuffers.partialFacing(head, state, out).translate(0, -drop, 0).light(light).renderInto(ms, builder);
            if (drop > 0.01f)
                CachedBuffers.partialFacing(piston, state, out).translate(0, REST - drop, 0).scale(1, drop, 1)
                    .light(light).renderInto(ms, builder);
        }

        @Override
        public AABB getRenderBoundingBox(SteamHammerBlockEntity be) {
            return new AABB(be.getBlockPos()).inflate(2);
        }
    }
}
