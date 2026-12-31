package com.more_recipes.even_more_recipes.travel.flight;

import java.util.Map;
import java.util.WeakHashMap;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.mixin.ServerGamePacketListenerAccessor;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * The server half of jetpack flight. The client moves itself and reports when its thrust starts and stops; the server
 * burns the fuel, spares the fall and keeps vanilla's "floating too long" kick from firing.
 */
public final class JetpackThrust {

    public static final byte OFF = 0, CLIMB = 1, HOVER = 2;

    private static final Map<ServerPlayer, Byte> ACTIVE = new WeakHashMap<>();

    private JetpackThrust() {}

    public record Input(byte mode) implements CustomPacketPayload {
        public static final Type<Input> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "jetpack_input"));
        static final StreamCodec<ByteBuf, Input> CODEC = ByteBufCodecs.BYTE.map(Input::new, Input::mode);

        @Override
        public Type<Input> type() {
            return TYPE;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Input.TYPE, Input.CODEC, JetpackThrust::handle);
    }

    private static void handle(Input input, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player)
            set(player, input.mode());
    }

    public static void set(ServerPlayer player, byte mode) {
        if (mode == OFF)
            ACTIVE.remove(player);
        else
            ACTIVE.put(player, mode);
    }

    static void tick(PlayerTickEvent.Post event) {
        if (ACTIVE.isEmpty() || !(event.getEntity() instanceof ServerPlayer player) || !ACTIVE.containsKey(player))
            return;
        ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean free = player.hasInfiniteMaterials();
        if (!(stack.getItem() instanceof JetpackItem) || player.isSpectator() || player.isPassenger()
            || !free && FlightTank.amount(stack) <= 0) {
            ACTIVE.remove(player);
            return;
        }
        if (!free)
            FlightTank.burn(stack, FlightTank.cost(stack, JetpackItem.BURN));
        player.resetFallDistance();
        ((ServerGamePacketListenerAccessor) player.connection).createevenmorerecipes$setAboveGroundTickCount(0);
        ServerLevel level = player.serverLevel();
        Vec3 back = Vec3.directionFromRotation(0, player.yBodyRot).scale(-0.35).add(player.position());
        level.sendParticles(ParticleTypes.SMOKE, back.x, back.y + 0.8, back.z, 2, 0.1, 0.05, 0.1, 0.01);
        level.sendParticles(ParticleTypes.FLAME, back.x, back.y + 0.7, back.z, 1, 0.08, 0.02, 0.08, 0.01);
        if (player.tickCount % 6 == 0)
            level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.25f, 0.6f);
    }
}
