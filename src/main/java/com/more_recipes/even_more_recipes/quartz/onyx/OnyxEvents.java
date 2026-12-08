package com.more_recipes.even_more_recipes.quartz.onyx;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Server-side effects of the Onyx stage: the Onyx Ward's spawn denial and the Null Field Generator's blast shield. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class OnyxEvents {

    /** Hostile natural spawns are denied this close to a loaded Onyx Ward. */
    public static final double WARD_RADIUS = 16;

    private OnyxEvents() {}

    /** Natural and chunk-generation spawns only: spawners, spawn eggs, commands, breeding and so on are other types. */
    private static boolean naturalSpawn(MobSpawnType type) {
        return type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION;
    }

    /** The cheap early check, before a mob even exists. */
    @SubscribeEvent
    public static void onPlacementCheck(MobSpawnEvent.SpawnPlacementCheck event) {
        if (event.getEntityType().getCategory() != MobCategory.MONSTER || !naturalSpawn(event.getSpawnType()))
            return;
        Level level = event.getLevel().getLevel();
        if (Onyx.WARDS.isEmpty(level))
            return;
        if (Onyx.WARDS.anyWithin(level, Vec3.atCenterOf(event.getPos()), WARD_RADIUS))
            event.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.FAIL);
    }

    /** The same rule for the mob's final position (a spawner's own checks come with a spawner and are left alone). */
    @SubscribeEvent
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getSpawner() != null || !naturalSpawn(event.getSpawnType())
            || event.getEntity().getType().getCategory() != MobCategory.MONSTER)
            return;
        Level level = event.getLevel().getLevel();
        if (Onyx.WARDS.isEmpty(level))
            return;
        if (Onyx.WARDS.anyWithin(level, new Vec3(event.getX(), event.getY(), event.getZ()), WARD_RADIUS))
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
    }

    /** An explosion centred within range of a running Null Field Generator breaks nothing (entities still take damage). */
    @SubscribeEvent
    public static void onDetonate(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (level.isClientSide || Onyx.NULL_FIELDS.isEmpty(level) || event.getAffectedBlocks().isEmpty())
            return;
        if (Onyx.NULL_FIELDS.anyWithin(level, event.getExplosion().center(), NullFieldGeneratorBlockEntity.RADIUS))
            event.getAffectedBlocks().clear();
    }
}
