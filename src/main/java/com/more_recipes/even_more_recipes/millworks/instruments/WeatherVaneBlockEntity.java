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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Weather Vane. Every {@value #INTERVAL} ticks the server reads the weather over it (0 without sky access): clear, rain
 * (comparator {@value #RAIN_SIGNAL}) or thunder ({@value #THUNDER_SIGNAL}). The client turns the rooster slowly in rain and
 * faster in thunder, from an angle it accumulates here; a clear sky leaves it pointing in a direction picked from its position.
 */
public class WeatherVaneBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 40;
    public static final int RAIN_SIGNAL = 8, THUNDER_SIGNAL = 15;
    /** Degrees per tick of the rooster in rain and in thunder. */
    public static final float RAIN_SPEED = 1.0f, THUNDER_SPEED = 3.0f;

    /** 0 clear, 1 rain, 2 thunder. */
    private int weather;
    public float angle, prevAngle;

    public WeatherVaneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        angle = prevAngle = Math.floorMod(pos.hashCode() * 31L, 360);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int weather() {
        return weather;
    }

    public int signal() {
        return weather == 2 ? THUNDER_SIGNAL : weather == 1 ? RAIN_SIGNAL : 0;
    }

    private int measure() {
        if (!level.canSeeSky(worldPosition.above()))
            return 0;
        if (!level.isRaining() || !level.getBiome(worldPosition).value().hasPrecipitation())
            return 0;
        return level.isThundering() ? 2 : 1;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            prevAngle = angle;
            if (weather != 0)
                angle = (angle + (weather == 2 ? THUNDER_SPEED : RAIN_SPEED)) % 360;
            return;
        }
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), INTERVAL) != 0)
            return;
        int now = measure();
        if (now == weather)
            return;
        weather = now;
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Weather", weather);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        weather = tag.getInt("Weather");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.weather_vane.";
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "title")));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "weather",
            Component.translatable(key + "weather." + weather).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
