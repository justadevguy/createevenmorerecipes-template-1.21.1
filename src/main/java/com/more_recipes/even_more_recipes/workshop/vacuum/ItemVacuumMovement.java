package com.more_recipes.even_more_recipes.workshop.vacuum;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.quartz.ender.EnderLens;
import com.more_recipes.even_more_recipes.workshop.vacuum.client.VacuumClient;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import com.simibubi.create.infrastructure.config.AllConfigs;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * An Item Vacuum ({@link VacuumTier}) on a moving contraption. It has no shaft there, so it works at the constant
 * {@link VacuumTier#MOVING_RPM}: a sphere of {@link VacuumTier#radiusFor} that number plus up to
 * {@link VacuumTier#MOVING_BONUS_MAX} blocks for how fast the contraption moves, reaching
 * {@link VacuumTier#FORWARD_FACTOR} times further in a cone straight ahead of its motion; a fitted Ender Lens adds
 * {@link EnderLens#EXTRA_RADIUS} blocks.
 * <p>
 * Everything goes into the contraption's mounted storage (chests, barrels, Vaults) and nothing is swallowed while it
 * has no room for the item (or while it has no storage at all, or Create's {@code moveItemsToStorage} is off), so
 * nothing drops back into the world only to be picked up again. Orbs become Experience Nuggets there too; the 0-2 leftover
 * points ride in the actor data and are written back to the block when the contraption stops. The vacuum's own
 * buffer is left alone and comes back with the block. The filter is the block's (Brass, Galvanized, Compressed), and
 * Contraption Controls can switch the vacuum off ({@link #canBeDisabledVia} is its own item).
 */
public class ItemVacuumMovement implements MovementBehaviour {

    private static final ResourceLocation ADVANCEMENT =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "workshop/vacuum_contraption");
    private static final String XP = "Xp";

    private final VacuumTier tier;

    public ItemVacuumMovement(VacuumTier tier) {
        this.tier = tier;
    }

    /** Per-actor scratch state (never saved): scan pacing. */
    private static final class State {
        int phase;
        int idle;
        boolean awarded;
    }

    /** The radius at a contraption speed (blocks per tick), with the Ender Lens saved in the block data. */
    public static double radius(VacuumTier tier, double speed, boolean enderLens) {
        return tier.movingRadius(speed) + (enderLens ? EnderLens.EXTRA_RADIUS : 0);
    }

    @Override
    public void startMoving(MovementContext context) {
        if (!context.data.contains(XP))
            context.data.putInt(XP, context.blockEntityData.getInt(XP));
    }

    @Override
    public void writeExtraData(MovementContext context) {
        context.blockEntityData.putInt(XP, context.data.getInt(XP));
    }

    @Override
    public void tick(MovementContext context) {
        Level level = context.world;
        Vec3 position = context.position;
        if (level == null || position == null)
            return;
        double speed = context.motion.length();
        boolean lens = context.blockEntityData.getBoolean("EnderLens");
        double radius = radius(tier, speed, lens);
        if (level.isClientSide) {
            clientTick(context, level.random, position, radius);
            return;
        }
        if (!AllConfigs.server().kinetics.moveItemsToStorage.get())
            return;
        IItemHandler storage = context.contraption.getStorage().getAllItems();
        if (storage.getSlots() == 0)
            return;
        State state = context.temporaryData instanceof State existing ? existing : new State();
        context.temporaryData = state;
        // Every other tick, and an empty scan backs off for a few more, so an idle vacuum is cheap.
        if ((state.phase++ & 1) != 0)
            return;
        if (state.idle > 0) {
            state.idle--;
            return;
        }

        FilterItemStack filter = tier.filter ? context.getFilterFromBE() : null;
        Vec3 forward = speed > 0.01 ? context.motion.normalize() : null;
        VacuumPull.Result result = new VacuumPull(level, position, pos -> pos.distanceToSqr(position), tier, radius, forward,
            stack -> filter == null || filter.test(level, stack), storage, () -> context.data.getInt(XP),
            points -> context.data.putInt(XP, points), VacuumTier.MOVING_RPM).run();
        if (result == VacuumPull.Result.NOTHING) {
            state.idle = 3;
        } else if (result == VacuumPull.Result.ABSORBED) {
            if (level.getGameTime() % 3 == 0)
                level.playSound(null, BlockPos.containing(position), SoundEvents.ITEM_PICKUP,
                    SoundSource.BLOCKS, 0.12f, 0.8f + level.random.nextFloat() * 0.6f);
            if (!state.awarded) {
                state.awarded = true;
                award((ServerLevel) level, position);
            }
        }
    }

    /** Glyphs drift in from the edge of the reach, as on a placed vacuum but fewer. */
    private static void clientTick(MovementContext context, RandomSource random, Vec3 position, double radius) {
        if (context.disabled || context.world.getGameTime() % 2 != 0)
            return;
        double dx = random.nextGaussian(), dy = random.nextGaussian(), dz = random.nextGaussian();
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0E-3)
            return;
        double reach = radius * (0.35 + 0.65 * random.nextDouble());
        context.world.addParticle(ParticleTypes.ENCHANT, position.x, position.y, position.z,
            dx / length * reach, dy / length * reach, dz / length * reach);
    }

    /** The first swallowed item or orb: awards both vacuum advancements to players within 16 blocks. */
    private static void award(ServerLevel level, Vec3 position) {
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || player.position().distanceToSqr(position) > 16 * 16)
                continue;
            for (ResourceLocation id : new ResourceLocation[] { ADVANCEMENT,
                ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "workshop/item_vacuum") }) {
                AdvancementHolder advancement = level.getServer().getAdvancements().get(id);
                if (advancement != null && !player.getAdvancements().getOrStartProgress(advancement).isDone())
                    player.getAdvancements().award(advancement, "done");
            }
        }
    }

    // ---- Rendering: Create's kinetic blocks do not turn on their own on a contraption ----------------------------

    @Override
    public boolean disableBlockEntityRendering() {
        return true;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderInContraption(MovementContext context, VirtualRenderWorld renderWorld,
        ContraptionMatrices matrices, MultiBufferSource buffer) {
        if (!VisualizationManager.supportsVisualization(context.world))
            VacuumClient.renderFanInContraption(tier, context, renderWorld, matrices, buffer);
    }

    @Nullable
    @Override
    @OnlyIn(Dist.CLIENT)
    public ActorVisual createVisual(VisualizationContext visualizationContext, VirtualRenderWorld simulationWorld,
        MovementContext movementContext) {
        return VacuumClient.fanVisual(tier, visualizationContext, simulationWorld, movementContext);
    }
}
