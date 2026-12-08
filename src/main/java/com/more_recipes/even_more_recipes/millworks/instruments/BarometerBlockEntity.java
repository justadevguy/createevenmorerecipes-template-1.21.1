package com.more_recipes.even_more_recipes.millworks.instruments;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ServerLevelData;

/**
 * The Barometer. It predicts the next weather change from the server's weather timers (clear weather, rain and thunder):
 * output {@code 15 - minutes / 1.33}, clamped 0 to 15, so 0 when the change is {@value #HORIZON_MINUTES} or more minutes
 * away (and in a dimension without a sky). Re-evaluated every {@value #INTERVAL} ticks; the needle shows the value.
 */
public class BarometerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 40;
    public static final int HORIZON_MINUTES = 20;
    private static final float MINUTES_PER_STEP = 1.33f;

    private int signal;
    private int minutes = -1;
    /** Client: needle value now and last tick. */
    public float needle, prevNeedle;

    public BarometerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int signal() {
        return signal;
    }

    /** Ticks until the next weather change according to the level data, or -1 when none is due. */
    static long ticksToChange(ServerLevelData data) {
        if (data.getClearWeatherTime() > 0)
            return data.getClearWeatherTime();
        long best = Long.MAX_VALUE;
        if (data.getRainTime() > 0)
            best = data.getRainTime();
        if (data.getThunderTime() > 0)
            best = Math.min(best, data.getThunderTime());
        return best == Long.MAX_VALUE ? -1 : best;
    }

    /** Output for a number of ticks to the next change (-1: unknown). */
    static int signalFor(long ticks) {
        if (ticks < 0)
            return 0;
        float minutes = ticks / 1200f;
        return Mth.clamp((int) Math.floor(15 - minutes / MINUTES_PER_STEP), 0, 15);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            prevNeedle = needle;
            needle += (signal - needle) * .2f;
            return;
        }
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), INTERVAL) != 0)
            return;
        int now = 0;
        int mins = -1;
        if (level.dimensionType().hasSkyLight() && level.getLevelData() instanceof ServerLevelData data) {
            long ticks = ticksToChange(data);
            now = signalFor(ticks);
            mins = ticks < 0 ? -1 : (int) (ticks / 1200);
        }
        if (now == signal && mins == minutes)
            return;
        boolean signalChanged = now != signal;
        signal = now;
        minutes = mins;
        if (signalChanged)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Signal", signal);
        tag.putInt("Minutes", minutes);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        signal = tag.getInt("Signal");
        minutes = tag.contains("Minutes") ? tag.getInt("Minutes") : -1;
        if (!clientPacket)
            needle = prevNeedle = signal;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.barometer.";
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "title")));
        tooltip.add(Component.literal("    ").append(minutes < 0 || signal == 0
            ? Component.translatable(key + "calm").withStyle(ChatFormatting.GRAY)
            : Component.translatable(key + "change", Component.literal(String.valueOf(minutes)).withStyle(ChatFormatting.AQUA))
                .withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
