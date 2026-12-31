package com.more_recipes.even_more_recipes.travel.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.travel.flight.FlightTank;
import com.more_recipes.even_more_recipes.travel.flight.JetpackItem;
import com.more_recipes.even_more_recipes.travel.flight.JetpackThrust;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Jetpack input and movement (the client owns the player's motion), the fuel readout and the glider wings. Thrust
 * starts after jump has been held for {@value #DELAY} ticks in the air, so a normal jump burns nothing.
 */
final class FlightClient {

    private static final int DELAY = 6;
    private static int heldInAir;
    private static byte sent = JetpackThrust.OFF;

    private FlightClient() {}

    static void init(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(FlightClient::tick);
        modEventBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "jetpack_fuel"), FlightClient::hud));
        modEventBus.addListener(FlightClient::addLayers);
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins())
            if (event.getSkin(skin) instanceof PlayerRenderer renderer)
                renderer.addLayer(new GliderLayer<>(renderer, event.getEntityModels()));
        if (event.getRenderer(EntityType.ARMOR_STAND) instanceof ArmorStandRenderer renderer)
            renderer.addLayer(new GliderLayer<>(renderer, event.getEntityModels()));
    }

    private static void tick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LocalPlayer player) || player != Minecraft.getInstance().player)
            return;
        ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
        byte mode = JetpackThrust.OFF;
        if (stack.getItem() instanceof JetpackItem jetpack && !player.onGround() && !player.isPassenger()
            && !player.isInWater() && !player.getAbilities().flying && !player.isFallFlying()
            && (player.hasInfiniteMaterials() || FlightTank.amount(stack) > 0)) {
            boolean jump = player.input.jumping;
            boolean hover = jetpack.tier().hovers && player.input.shiftKeyDown;
            heldInAir = jump ? heldInAir + 1 : 0;
            if (hover)
                mode = JetpackThrust.HOVER;
            else if (jump && heldInAir > DELAY)
                mode = JetpackThrust.CLIMB;
            if (mode != JetpackThrust.OFF)
                thrust(player, jetpack.tier(), mode);
        } else {
            heldInAir = 0;
        }
        if (mode != sent) {
            sent = mode;
            PacketDistributor.sendToServer(new JetpackThrust.Input(mode));
        }
    }

    private static void thrust(LocalPlayer player, JetpackItem.Tier tier, byte mode) {
        Vec3 motion = player.getDeltaMovement();
        double y = mode == JetpackThrust.HOVER ? 0 : Math.min(motion.y + tier.lift, tier.maxClimb);
        player.setDeltaMovement(motion.x, y, motion.z);
        player.moveRelative(tier.push, new Vec3(player.input.leftImpulse, 0, player.input.forwardImpulse));
        Vec3 pushed = player.getDeltaMovement();
        double speed = Math.sqrt(pushed.x * pushed.x + pushed.z * pushed.z);
        if (speed > tier.maxSpeed)
            player.setDeltaMovement(pushed.x * tier.maxSpeed / speed, pushed.y, pushed.z * tier.maxSpeed / speed);
    }

    private static void hud(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui)
            return;
        ItemStack stack = mc.player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(stack.getItem() instanceof JetpackItem jetpack))
            return;
        int percent = Math.round(100f * FlightTank.amount(stack) / jetpack.capacity());
        Component text = Component.translatable("createevenmorerecipes.flight.hud", percent);
        graphics.drawString(mc.font, text, graphics.guiWidth() - mc.font.width(text) - 4, graphics.guiHeight() - 12,
            percent < 15 ? 0xFF5555 : 0xE0A020);
    }
}
