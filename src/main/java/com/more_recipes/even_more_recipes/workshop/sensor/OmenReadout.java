package com.more_recipes.even_more_recipes.workshop.sensor;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;

import net.neoforged.neoforge.registries.DeferredHolder;

import com.more_recipes.even_more_recipes.util.DisplayKit;

/** What the Omen Sensor and the Raid Siren read, for redstone and Display Links. Positions go through Sable. */
public final class OmenReadout {

    private static final String KEY = "createevenmorerecipes.omen_readout.";
    private static final List<Holder<MobEffect>> OMENS = List.of(MobEffects.BAD_OMEN, MobEffects.RAID_OMEN, MobEffects.TRIAL_OMEN);

    public static final DeferredHolder<DisplaySource, DisplaySource> OMEN = DisplayKit.blockSource("omen_sensor",
        DisplayKit.mode("omen", OmenReadout::omenLines), DisplayKit.mode("raid", OmenReadout::raidLines));
    public static final DeferredHolder<DisplaySource, DisplaySource> RAID = DisplayKit.blockSource("raid_siren",
        DisplayKit.mode("raid", OmenReadout::raidLines));

    private OmenReadout() {}

    private static Vec3 centre(ServerLevel level, BlockPos pos) {
        return SableCompat.toGlobal(level, pos, Vec3.atCenterOf(pos));
    }

    static List<Player> players(ServerLevel level, BlockPos pos, int range) {
        return level.getEntitiesOfClass(Player.class, AABB.ofSize(centre(level, pos), 1, 1, 1).inflate(range), p -> !p.isSpectator());
    }

    /** Level 1 to 5 of the player's strongest omen, 0 without one. */
    static int level(Player player) {
        int strongest = 0;
        for (Holder<MobEffect> omen : OMENS) {
            MobEffectInstance held = player.getEffect(omen);
            if (held != null)
                strongest = Math.max(strongest, held.getAmplifier() + 1);
        }
        return strongest;
    }

    /** The raid going on where the block is, or null. */
    static Raid raid(ServerLevel level, BlockPos pos) {
        Raid raid = level.getRaidAt(BlockPos.containing(centre(level, pos)));
        return raid == null || raid.isStopped() || raid.isVictory() || raid.isLoss() ? null : raid;
    }

    private static List<MutableComponent> omenLines(DisplayLinkContext context) {
        List<MutableComponent> lines = new ArrayList<>();
        if (context.level() instanceof ServerLevel level)
            for (Player player : players(level, context.getSourcePos(), 16)) {
                int omen = level(player);
                if (omen > 0)
                    lines.add(Component.translatable(KEY + "omen", player.getDisplayName(), omen));
            }
        if (lines.isEmpty())
            lines.add(Component.translatable(KEY + "no_omen"));
        return lines;
    }

    private static List<MutableComponent> raidLines(DisplayLinkContext context) {
        Raid raid = context.level() instanceof ServerLevel level ? raid(level, context.getSourcePos()) : null;
        if (raid == null)
            return List.of(Component.translatable(KEY + "no_raid"));
        return List.of(Component.translatable(KEY + "wave", raid.getGroupsSpawned(), raid.getNumGroups(context.level().getDifficulty())),
            Component.translatable(KEY + "raiders", raid.getTotalRaidersAlive()));
    }
}
