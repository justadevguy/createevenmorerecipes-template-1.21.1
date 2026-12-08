package com.more_recipes.even_more_recipes.millworks.instruments;

import java.util.List;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Anemometer, a wind generator. Speed {@code 4 + (y - 64) / 8} RPM (clamped to {@value #HEIGHT_CAP}, and 0 below y 64),
 * x{@value #RAIN_FACTOR} in rain, x{@value #THUNDER_FACTOR} in thunder, capped at {@value #MAX_RPM} RPM; it needs sky access
 * (checked every {@value #SKY_INTERVAL} ticks and cached). The height is the global one, so a sub-level counts as where it is.
 * The capacity is {@link MillInstruments#ANEMOMETER_CAPACITY_PER_RPM} SU per RPM, registered in {@code MillInstruments.commonSetup}.
 */
public class AnemometerBlockEntity extends GeneratingKineticBlockEntity {

    public static final int MAX_RPM = 48;
    public static final int HEIGHT_CAP = 32;
    public static final int BASE_RPM = 4, FLOOR_Y = 64, BLOCKS_PER_RPM = 8;
    public static final float RAIN_FACTOR = 1.5f, THUNDER_FACTOR = 2f;
    public static final int SKY_INTERVAL = 100, CHECK_INTERVAL = 20;

    private float genSpeed;
    private boolean sky;
    /** False until the first sky check after placing or loading. */
    private boolean skyKnown;

    public AnemometerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** RPM for a height, whether it rains here, whether it thunders and whether the sky is open. */
    public static int rpmFor(double y, boolean skyOpen, boolean rain, boolean thunder) {
        if (!skyOpen || y < FLOOR_Y)
            return 0;
        float rpm = Mth.clamp(BASE_RPM + ((float) y - FLOOR_Y) / BLOCKS_PER_RPM, 0, HEIGHT_CAP);
        if (thunder)
            rpm *= THUNDER_FACTOR;
        else if (rain)
            rpm *= RAIN_FACTOR;
        return Math.round(Math.min(rpm, MAX_RPM));
    }

    @Override
    public float getGeneratedSpeed() {
        return genSpeed;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (level != null && !level.isClientSide && genSpeed != 0 && !hasSource())
            updateGeneratedRotation();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long phase = level.getGameTime() + worldPosition.hashCode();
        if (Math.floorMod(phase, CHECK_INTERVAL) != 0)
            return;
        if (!skyKnown || Math.floorMod(phase, SKY_INTERVAL) == 0) {
            sky = level.canSeeSky(worldPosition.above());
            skyKnown = true;
        }
        BlockPos above = worldPosition.above();
        boolean rain = level.isRaining() && level.getBiome(above).value().hasPrecipitation();
        float target = rpmFor(InstrumentSable.global(level, worldPosition).y, sky, rain, rain && level.isThundering());
        if (target == genSpeed)
            return;
        genSpeed = target;
        reActivateSource = false;
        updateGeneratedRotation();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("GeneratedSpeed", genSpeed);
        compound.putBoolean("Sky", sky);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        genSpeed = compound.getFloat("GeneratedSpeed");
        sky = compound.getBoolean("Sky");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.anemometer.";
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "title")));
        tooltip.add(Component.literal("    ").append(sky
            ? Component.translatable(key + "wind", Component.literal(String.valueOf((int) genSpeed)).withStyle(ChatFormatting.AQUA))
                .withStyle(ChatFormatting.GRAY)
            : Component.translatable(key + "covered").withStyle(ChatFormatting.GOLD)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
