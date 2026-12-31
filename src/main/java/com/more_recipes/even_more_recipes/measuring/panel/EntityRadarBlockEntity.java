package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Counts monsters, players or animals in a cube around it, with one box query a second. An empty hand picks what is
 * counted, sneaking the radius. */
public class EntityRadarBlockEntity extends PanelBlockEntity {

    public static final int[] RADII = { 8, 16, 32 };
    private static final String[] MODES = { "monsters", "players", "animals" };

    private int mode, radius = 1, count;
    private long scanned = Long.MIN_VALUE;

    public EntityRadarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0);
    }

    protected int[] radii() {
        return RADII;
    }

    @Override
    public boolean onEmptyHandUse(Player player) {
        if (level != null && !level.isClientSide) {
            if (player.isShiftKeyDown())
                radius = (radius + 1) % radii().length;
            else
                mode = (mode + 1) % MODES.length;
            scanned = Long.MIN_VALUE;
            setChanged();
            refresh();
        }
        return true;
    }

    private int scan() {
        Vec3 centre = SableCompat.toGlobal(level, worldPosition, Vec3.atCenterOf(worldPosition));
        AABB box = AABB.ofSize(centre, 1, 1, 1).inflate(radii()[radius]);
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && switch (mode) {
            case 0 -> e instanceof Enemy;
            case 1 -> e instanceof Player p && !p.isSpectator();
            default -> e instanceof Animal;
        }).size();
    }

    @Override
    protected Reading measure() {
        long time = level.getGameTime();
        if (scanned == Long.MIN_VALUE || time - scanned >= 20) {
            count = scan();
            scanned = time;
        }
        return new Reading(Math.min(1f, count / 15f), String.valueOf(count), Math.min(15, count), count > 0, false,
            List.of(line("radar." + MODES[mode], count), line("radar_radius", radii()[radius])));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Mode", mode);
        compound.putInt("Radius", radius);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        mode = Math.floorMod(compound.getInt("Mode"), MODES.length);
        radius = compound.contains("Radius") ? Math.floorMod(compound.getInt("Radius"), RADII.length) : 1;
        super.read(compound, registries, clientPacket);
    }
}
