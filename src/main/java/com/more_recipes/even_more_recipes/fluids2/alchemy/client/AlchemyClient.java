package com.more_recipes.even_more_recipes.fluids2.alchemy.client;

import com.more_recipes.even_more_recipes.fluids2.brewing.client.BrewingClient;
import com.more_recipes.even_more_recipes.fluids2.pharmacy.Pharmacy;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.fluids2.charge.ChargeLoading;
import com.more_recipes.even_more_recipes.fluids2.mending.Mending;
import com.more_recipes.even_more_recipes.fluids2.mending.MendingBathBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.nitrator.Nitrating;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import com.more_recipes.even_more_recipes.fluids2.propellant.Propellants;
import com.more_recipes.even_more_recipes.fluids2.propellant.PropellantMixing;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of stage X5: Kettle shafts of the shaft-driven machines and the thrown flask's renderer. */
public final class AlchemyClient {

    private AlchemyClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AlchemyClient::registerRenderers);
        modEventBus.addListener(AlchemyClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        BrewingClient.registerRenderer(event, Nitrating.NITRATOR_BE.get());
        BrewingClient.registerRenderer(event, PropellantMixing.PROPELLANT_MIXER_BE.get());
        BrewingClient.registerRenderer(event, ChargeLoading.CHARGE_LOADER_BE.get());
        for (var type : Pharmacy.shaftTypes())
            BrewingClient.registerRenderer(event, type);
        event.registerBlockEntityRenderer(Mending.MENDING_BATH_BE.get(), MendingRenderer::new);
        event.registerEntityRenderer(Propellants.FLASK.get(), ThrownItemRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            BrewingClient.visual(Nitrating.NITRATOR_BE.get());
            BrewingClient.visual(PropellantMixing.PROPELLANT_MIXER_BE.get());
            BrewingClient.visual(ChargeLoading.CHARGE_LOADER_BE.get());
            for (var type : Pharmacy.shaftTypes())
                BrewingClient.visual(type);
        });
    }

    /** The Mending Bath's Liquid Experience and the item floating in it. */
    public static class MendingRenderer extends SafeBlockEntityRenderer<MendingBathBlockEntity> {

        private static final float FLOOR = 5 / 16f;
        private static final float TOP = 13 / 16f;
        private static final float WALL = 2 / 16f + 1 / 256f;

        public MendingRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(MendingBathBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            float surface = FLOOR;
            FluidStack fluid = be.tank.getFluid();
            if (!fluid.isEmpty()) {
                float level = Mth.clamp(be.fluidLevel.getValue(partialTicks), 0, 1);
                surface = FLOOR + Math.max(1 / 32f, level * (TOP - FLOOR));
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, FLOOR, WALL, 1 - WALL, surface, 1 - WALL,
                    buffer, ms, light, false, true);
            }
            ItemStack stack = be.workInv.getStackInSlot(0);
            if (stack.isEmpty())
                return;
            float bob = Mth.sin((be.getLevel().getGameTime() + partialTicks) / 10f) / 64f;
            ms.pushPose();
            ms.translate(0.5, surface + 1 / 16f + bob, 0.5);
            ms.mulPose(Axis.XP.rotationDegrees(90));
            ms.scale(0.5f, 0.5f, 0.5f);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light,
                OverlayTexture.NO_OVERLAY, ms, buffer, be.getLevel(), 0);
            ms.popPose();
        }
    }
}
