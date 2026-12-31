package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The experience level of the nearest player, with progress to the next on the dial. One box query a second. */
public class XpMeterBlockEntity extends PanelBlockEntity {

    public static final int RANGE = 8, MARK = 30;

    private int xpLevel = -1;
    private float progress;
    private long scanned = Long.MIN_VALUE;

    public XpMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0);
    }

    private void scan() {
        Vec3 centre = SableCompat.toGlobal(level, worldPosition, Vec3.atCenterOf(worldPosition));
        AABB box = AABB.ofSize(centre, 1, 1, 1).inflate(RANGE);
        Player nearest = null;
        for (Player player : level.getEntitiesOfClass(Player.class, box, p -> p.isAlive() && !p.isSpectator()))
            if (nearest == null || player.distanceToSqr(centre) < nearest.distanceToSqr(centre))
                nearest = player;
        xpLevel = nearest == null ? -1 : nearest.experienceLevel;
        progress = nearest == null ? 0 : Math.round(nearest.experienceProgress * 50) / 50f;
    }

    @Override
    protected Reading measure() {
        long time = level.getGameTime();
        if (scanned == Long.MIN_VALUE || time - scanned >= 20) {
            scan();
            scanned = time;
        }
        if (xpLevel < 0)
            return new Reading(0, "--", 0, false, false, List.of(line("xp_nobody", RANGE)));
        boolean reached = xpLevel >= MARK;
        return new Reading(progress, String.valueOf(xpLevel), Math.min(15, xpLevel), reached, reached,
            List.of(line("xp_level", xpLevel), line("xp_progress", Math.round(progress * 100))));
    }
}
