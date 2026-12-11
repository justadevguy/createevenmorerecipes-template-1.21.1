package com.more_recipes.even_more_recipes.fluids2.hydraulics.press;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.hydraulics.HydraulicGoggles;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.HydraulicNetwork;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.HydraulicNetworks;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Hydrostatic Press's block entity: a Mechanical Press whose speed is virtual. Every {@value #SAMPLE_TICKS} ticks it
 * asks its network for the press speed ({@link HydraulicNetwork#pressRpm}), multiplies it by the block's multiplier
 * (3 or 6) and stores the result (at most {@value #MAX_SPEED}, Create's press-speed ceiling) as the speed Create's
 * pressing code reads through {@link #getSpeed}. The speed is synced so the head animates at the right rate.
 * <p>
 * A press counts as one of the network's consumers for {@value HydraulicNetwork#PRESS_ACTIVE_TICKS} ticks after it last
 * moved; an idle press computes its speed as if it already did, so starting one does not change the others' share.
 */
public class HydrostaticPressBlockEntity extends MechanicalPressBlockEntity implements IHaveGoggleInformation {

    public static final int SAMPLE_TICKS = 5;
    public static final int MAX_SPEED = 512;

    private int timer;
    private int virtualSpeed;
    private long activeUntil = -1;
    private boolean linked;

    public HydrostaticPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        timer = Math.floorMod(pos.hashCode(), SAMPLE_TICKS);
    }

    public int multiplier() {
        return ((HydrostaticPressBlock) getBlockState().getBlock()).multiplier();
    }

    /** The network counts this press as a consumer while it works and for 5 seconds after. */
    public boolean isCounted(long now) {
        return now <= activeUntil;
    }

    @Override
    public float getSpeed() {
        return virtualSpeed;
    }

    @Override
    public float getTheoreticalSpeed() {
        return virtualSpeed;
    }

    @Override
    protected boolean isNoisy() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        if (pressingBehaviour.running)
            activeUntil = now + HydraulicNetwork.PRESS_ACTIVE_TICKS;
        if (++timer < SAMPLE_TICKS)
            return;
        timer = 0;
        HydraulicNetwork net = HydraulicNetworks.get(level, worldPosition);
        int speed = 0;
        if (net != null) {
            net.update(now);
            speed = Math.round(Mth.clamp(multiplier() * net.pressRpm(this, now), 0, MAX_SPEED));
        }
        boolean isLinked = net != null && net.lineCount() > 0;
        if (speed != virtualSpeed || isLinked != linked) {
            virtualSpeed = speed;
            linked = isLinked;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("VirtualSpeed", virtualSpeed);
        compound.putBoolean("Linked", linked);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        virtualSpeed = compound.getInt("VirtualSpeed");
        linked = compound.getBoolean("Linked");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        HydraulicGoggles.title(tooltip, getBlockState());
        if (!linked)
            HydraulicGoggles.line(tooltip, "state.no_line", ChatFormatting.DARK_GRAY);
        else if (virtualSpeed == 0)
            HydraulicGoggles.line(tooltip, "state.no_drive", ChatFormatting.GOLD);
        else
            HydraulicGoggles.line(tooltip, "press.speed", ChatFormatting.AQUA, virtualSpeed, multiplier());
        return true;
    }
}
