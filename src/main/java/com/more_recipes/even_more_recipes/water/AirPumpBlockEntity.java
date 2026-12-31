package com.more_recipes.even_more_recipes.water;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.util.device.KineticDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Feeds air to every diver in the Surface Diving Helmet within reach, drawn as a trail of bubbles. */
public class AirPumpBlockEntity extends KineticDevice {
    public static final int RANGE = 32;
    public static final float MIN_RPM = 16;
    private static final ResourceLocation HELMET =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "surface_diving_helmet");

    public AirPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || server.getGameTime() % 10 != 0 || Math.abs(getSpeed()) < MIN_RPM)
            return;
        Vec3 pump = SableCompat.toGlobal(level, worldPosition, Vec3.atCenterOf(worldPosition));
        for (ServerPlayer player : server.players()) {
            if (!player.isUnderWater() || player.position().distanceToSqr(pump) > RANGE * RANGE
                || !BuiltInRegistries.ITEM.getKey(player.getItemBySlot(EquipmentSlot.HEAD).getItem()).equals(HELMET))
                continue;
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false, true));
            hose(server, player, pump);
        }
    }

    private void hose(ServerLevel server, ServerPlayer player, Vec3 pump) {
        Vec3 along = player.getEyePosition().subtract(pump);
        int bubbles = (int) along.length();
        for (int i = 1; i < bubbles; i++) {
            Vec3 at = pump.add(along.scale((double) i / bubbles));
            server.sendParticles(ParticleTypes.BUBBLE, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0);
        }
    }
}
