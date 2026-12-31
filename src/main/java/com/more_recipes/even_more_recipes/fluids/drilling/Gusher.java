package com.more_recipes.even_more_recipes.fluids.drilling;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.crude.WellClaims;
import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.OilWorksConfig;
import com.more_recipes.even_more_recipes.oilworks.safety.VapourField;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/**
 * A well that got away: every {@value #INTERVAL} ticks it wastes {@value #LOSS_PER_INTERVAL} mB of the deep reservoir,
 * leaves flammable gas over the Wellhead and, unless the config says otherwise, puts up to {@value #MAX_SPILLS} Oil Slicks
 * around it. A Capping Stack stops it; so does the reservoir's pressure falling too low to flow. No blocks are broken.
 */
public final class Gusher {

    public static final int INTERVAL = 10;
    public static final int LOSS_PER_INTERVAL = 200;
    public static final int MAX_SPILLS = 8;
    private static final int SPILL_EVERY = 100;
    private static final int RADIUS = 5;
    private static final float GAS = 2f;
    private static final String KEY = "createevenmorerecipes.fluids.gusher.";

    private Gusher() {}

    /** Called by the Rotary Table when its bit breaks into the reservoir with nothing to hold it. */
    public static void start(ServerLevel level, LevelChunk chunk, WellheadBlockEntity well) {
        DeepReservoirs.set(chunk, DeepReservoirs.get(level, chunk).withGushing(true));
        well.setSpills(0);
        well.reportGushing(true);
        BlockPos pos = well.getBlockPos();
        Component warning = Component.translatable(KEY + "start", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.RED);
        for (ServerPlayer player : level.players()) {
            if (SableCompat.distanceSqr(level, player.position(), pos.getCenter()) <= 64 * 64)
                player.sendSystemMessage(warning);
        }
    }

    public static void tick(ServerLevel level, WellheadBlockEntity well) {
        ChunkPos chunkPos = well.depositChunk();
        LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);
        DeepReservoir reservoir = DeepReservoirs.get(level, chunk);
        if (!reservoir.gushing()) {
            well.reportGushing(false);
            return;
        }
        if (!reservoir.flows()) {
            // It has blown itself down.
            DeepReservoirs.set(chunk, reservoir.withGushing(false));
            well.reportGushing(false);
            return;
        }
        BlockPos pos = well.getBlockPos();
        if (!WellClaims.claim(level, pos, chunkPos))
            return;
        well.reportGushing(true);
        DeepReservoirs.drain(level, chunk, LOSS_PER_INTERVAL);
        VapourField.get(level).add(VapourField.Kind.GAS, pos.above(), GAS);
        Vec3 top = Vec3.atBottomCenterOf(pos.above());
        for (int up = 0; up < 8; up += 2)
            level.sendParticles(ParticleTypes.SQUID_INK, top.x, top.y + up, top.z, 6, 0.15 + up * 0.08, 0.5, 0.15 + up * 0.08, 0.02);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, top.x, top.y + 8, top.z, 4, 0.8, 0.4, 0.8, 0.01);
        if (level.getGameTime() % (INTERVAL * 4) < INTERVAL)
            level.playSound(null, pos, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 2f, 0.6f);
        if (OilWorksConfig.gusherSpills() && well.spills() < MAX_SPILLS && level.getGameTime() % SPILL_EVERY < INTERVAL)
            spill(level, well);
    }

    /** One Oil Slick source on some open ground (or water) near the well. Only air is replaced. */
    private static void spill(ServerLevel level, WellheadBlockEntity well) {
        BlockPos pos = well.getBlockPos();
        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = level.random.nextInt(RADIUS * 2 + 1) - RADIUS;
            int dz = level.random.nextInt(RADIUS * 2 + 1) - RADIUS;
            if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1)
                continue;
            for (int y = 2; y >= -3; y--) {
                BlockPos target = pos.offset(dx, y, dz);
                if (!level.getBlockState(target).isAir() || level.getBlockState(target.below()).isAir())
                    continue;
                BlockState slick = ExpansionFluids.OIL_SLICK.block().get().defaultBlockState();
                level.setBlockAndUpdate(target, slick);
                level.scheduleTick(target, slick.getFluidState().getType(), 0);
                well.setSpills(well.spills() + 1);
                return;
            }
        }
    }
}
