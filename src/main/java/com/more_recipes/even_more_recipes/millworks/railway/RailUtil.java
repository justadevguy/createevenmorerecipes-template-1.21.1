package com.more_recipes.even_more_recipes.millworks.railway;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Cheap train lookups shared by the Railway blocks. Callers query one small AABB on a timer, never the whole world. */
public final class RailUtil {

    private RailUtil() {}

    /** Carriage entities whose bounding box touches {@code box} (a block position's frame; blocks on a Sable sub-level find none). */
    public static List<CarriageContraptionEntity> carriages(Level level, AABB box) {
        return level.getEntitiesOfClass(CarriageContraptionEntity.class, box);
    }

    @Nullable
    public static Train train(CarriageContraptionEntity entity) {
        return entity.trainId == null ? null : Create.RAILWAYS.sided(entity.level()).trains.get(entity.trainId);
    }

    public static boolean isStopped(@Nullable Train train) {
        return train != null && Math.abs(train.speed) < 1e-4;
    }
}
