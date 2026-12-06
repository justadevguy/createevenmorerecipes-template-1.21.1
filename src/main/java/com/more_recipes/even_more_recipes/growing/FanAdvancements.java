package com.more_recipes.even_more_recipes.growing;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.bulk_processing.BulkFanTypes;
import com.more_recipes.even_more_recipes.drying.Drying;
import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.more_recipes.even_more_recipes.freezing.Freezing;
import com.more_recipes.even_more_recipes.sanding.Sanding;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Awards the advancements of the Encased Fan tree (`advancement/fan/`). They all use an impossible
 * criterion named {@code done}, so code grants them.
 */
public final class FanAdvancements {
    /** How far from the event a player still gets the advancement. */
    public static final double RANGE = 16;

    private FanAdvancements() {}

    /** Awards `createevenmorerecipes:<path>` (e.g. "fan/grow_up") to every non-spectator player within 16 blocks of pos. */
    public static void awardNear(ServerLevel level, Vec3 pos, String path) {
        AdvancementHolder advancement = level.getServer().getAdvancements()
            .get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path));
        if (advancement == null)
            return;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || player.distanceToSqr(pos) > RANGE * RANGE)
                continue;
            if (!player.getAdvancements().getOrStartProgress(advancement).isDone())
                player.getAdvancements().award(advancement, "done");
        }
    }

    /**
     * Called by FanProcessingMixin when a fan processing step produced a result. Awards the first-process
     * advancement of Bulk Growing and Bulk Sanding (and `fan/sand_gems` when Sanding polished a rough gem)
     * around the fan, or around the item when no air current is ticking.
     */
    public static void onProcessed(Level level, Vec3 itemPos, FanProcessingType type) {
        if (!(level instanceof ServerLevel server))
            return;
        if (FanBoost.fromNozzle() && FanBoost.origin() != null && (type == AllFanProcessingTypes.BLASTING
            || type == BulkFanTypes.MELTING.get() || type == BulkFanTypes.FLUXING.get()))
            awardNear(server, Vec3.atCenterOf(FanBoost.origin()), "fan/nozzle_blasting");
        boolean growing = type == Growing.FAN_TYPE.get();
        boolean sanding = type == Sanding.FAN_TYPE.get();
        boolean drying = type == Drying.FAN_TYPE.get();
        boolean freezing = type == Freezing.FAN_TYPE.get();
        if (!growing && !sanding && !drying && !freezing)
            return;
        BlockPos origin = FanBoost.origin();
        Vec3 pos = origin != null ? Vec3.atCenterOf(origin) : itemPos;
        if (growing) {
            awardNear(server, pos, "fan/growing");
        } else if (drying) {
            awardNear(server, pos, "fan/drying");
        } else if (freezing) {
            awardNear(server, pos, "fan/freezing");
        } else {
            awardNear(server, pos, "fan/sanding");
            if (Sanding.consumeGemSanded())
                awardNear(server, pos, "fan/sand_gems");
        }
    }
}
