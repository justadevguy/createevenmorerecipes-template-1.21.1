package com.more_recipes.even_more_recipes.millworks.steam;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.api.SteamConsumers;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.more_recipes.even_more_recipes.industry5.RotorHost;
import com.more_recipes.even_more_recipes.industry5.RotorSlot;

/**
 * The Steam Turbine's generator. While the boiler it sits on gives steam power ({@link SteamConsumers#boilerPower}) it
 * spins its shaft at {@value #RPM} RPM (Compressed {@value #COMPRESSED_RPM}) with a stress capacity of
 * {@value #CAPACITY_PER_POWER} su per RPM per point of power (512 su x power at 128 RPM; Compressed 1,024 su x power at
 * 256 RPM). The Compressed one needs power {@value #COMPRESSED_MIN_POWER} or more. Power is re-read every
 * {@value #REFRESH} ticks.
 */
public class SteamTurbineBlockEntity extends GeneratingKineticBlockEntity implements SteamConsumerInfo, RotorHost {

    public static final int RPM = 128;
    public static final int COMPRESSED_RPM = 256;
    /** su per RPM per point of steam power (512 / 128 = 1,024 / 256). */
    public static final float CAPACITY_PER_POWER = 4f;
    public static final float COMPRESSED_MIN_POWER = 9f;
    public static final int REFRESH = 10;
    /** The boiler's top power (18) gives the highest capacity per RPM, the value the item tooltip shows. */
    public static final float MAX_POWER = 18f;

    // Assigned after super(): Create's constructor runs before this class's fields exist.
    private final boolean compressed;
    private float power;
    private boolean reversed;
    private final RotorSlot rotor = new RotorSlot();

    public SteamTurbineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    public int rpm() {
        return compressed ? COMPRESSED_RPM : RPM;
    }

    @Override
    public float steamPower() {
        return power;
    }

    @Override
    public int output() {
        return Math.round(CAPACITY_PER_POWER * power * rotor.factor() * rpm());
    }

    @Override
    public boolean isHammer() {
        return false;
    }

    public boolean isReversed() {
        return reversed;
    }

    public void reverse() {
        reversed = !reversed;
        updateGeneratedRotation();
        sendData();
    }

    @Override
    public float getGeneratedSpeed() {
        if (!(getBlockState().getBlock() instanceof SteamTurbineBlock) || power <= 0)
            return 0;
        return convertToDirection(reversed ? -rpm() : rpm(), SteamConsumerBlock.outward(getBlockState()));
    }

    @Override
    public float calculateAddedStressCapacity() {
        float capacity = CAPACITY_PER_POWER * power * rotor.factor();
        lastCapacityProvided = capacity;
        return capacity;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed())
            updateGeneratedRotation();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (power > 0 && rotor.wear(level, worldPosition)) {
            updateGeneratedRotation();
            sendData();
        }
        if ((level.getGameTime() + worldPosition.hashCode()) % REFRESH != 0)
            return;
        float now = SteamConsumers.boilerPower(level, worldPosition, getBlockState());
        if (compressed && now < COMPRESSED_MIN_POWER)
            now = 0;
        if (Math.abs(now - power) > 0.01f) {
            power = now;
            updateGeneratedRotation();
            sendData();
        }
    }

    @Override
    public RotorSlot rotor() {
        return rotor;
    }

    @Override
    public void rotorChanged() {
        updateGeneratedRotation();
        setChanged();
        sendData();
    }

    @Override
    public void destroy() {
        super.destroy();
        rotor.drop(level, worldPosition);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Power", power);
        compound.putBoolean("Reversed", reversed);
        rotor.write(compound, registries);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        power = compound.getFloat("Power");
        reversed = compound.getBoolean("Reversed");
        rotor.read(compound, registries);
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.steam_turbine.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "power",
            Component.literal(VerticalBoilerBlockEntity.trim(power)).withStyle(ChatFormatting.AQUA))).withStyle(ChatFormatting.GRAY));
        if (power > 0) {
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "rpm",
                Component.literal(String.valueOf(rpm())).withStyle(ChatFormatting.AQUA))).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "capacity",
                Component.literal(String.valueOf(output())).withStyle(ChatFormatting.AQUA))).withStyle(ChatFormatting.GRAY));
        } else if (compressed) {
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "needs_power")).withStyle(ChatFormatting.DARK_GRAY));
        }
        if (reversed)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "reversed")).withStyle(ChatFormatting.GRAY));
        rotor.addGoggleLine(tooltip);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
