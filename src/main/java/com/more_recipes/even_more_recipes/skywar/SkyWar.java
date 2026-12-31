package com.more_recipes.even_more_recipes.skywar;

import java.util.Comparator;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.acts.Acts;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** War in the Air: what counts as a flyer, and the pull that drags one out of the sky. */
public final class SkyWar {

    /** Everything that flies and fights; later chats add their mobs to the tag file. */
    public static final TagKey<EntityType<?>> FLYERS =
        TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "flyers"));

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MobEffect, MobEffect> GROUNDED = EFFECTS.register("grounded", Grounded::new);

    public static void register(IEventBus bus) {
        EFFECTS.register(bus);
    }

    public static List<Mob> flyers(ServerLevel level, Vec3 at, double radius) {
        return Acts.hostiles(level, at, radius).stream().filter(mob -> mob.getType().is(FLYERS)).toList();
    }

    /** "North", "south east" ...: the side of `from` that `to` is on. */
    public static String side(Vec3 from, Vec3 to) {
        double x = to.x - from.x, z = to.z - from.z;
        String ns = Math.abs(z) * 2 < Math.abs(x) ? "" : z < 0 ? "north" : "south";
        String ew = Math.abs(x) * 2 < Math.abs(z) ? "" : x < 0 ? "west" : "east";
        return ns.isEmpty() ? ew : ew.isEmpty() ? ns : ns + "_" + ew;
    }

    /** Tells the players near a siren which side the nearest flyer is on. */
    public static void warn(ServerLevel level, BlockPos siren, int range) {
        Vec3 at = Vec3.atCenterOf(siren);
        flyers(level, at, range).stream().min(Comparator.comparingDouble(mob -> mob.distanceToSqr(at))).ifPresent(flyer -> {
            Component text = Component.translatable("createevenmorerecipes.air_raid." + side(at, flyer.position()));
            for (ServerPlayer player : level.players())
                if (SableCompat.distanceSqr(level, player.position(), at) <= 64 * 64)
                    player.displayClientMessage(text, true);
        });
    }

    /** Pulls a flyer down, whatever its own movement wants: it is moved by hand each tick. */
    private static final class Grounded extends MobEffect {
        Grounded() {
            super(MobEffectCategory.HARMFUL, 0x8a6a3a);
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return true;
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (!entity.level().isClientSide) {
                Vec3 motion = entity.getDeltaMovement();
                entity.setDeltaMovement(motion.x * 0.5, Math.min(motion.y, 0), motion.z * 0.5);
                if (!entity.onGround())
                    entity.move(MoverType.SELF, new Vec3(0, -0.6, 0));
                entity.fallDistance = 0;
            }
            return true;
        }
    }

    private SkyWar() {
    }
}
