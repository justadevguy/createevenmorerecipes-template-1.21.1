package com.more_recipes.even_more_recipes.extension;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Extension Gauge. Every {@value #CHECK_TICKS} ticks it reads the machine behind it: the extension factor it receives
 * (what {@code MachineBuffs.extensionFactor} holds, an Extension's boost or a Bellows' fuel economy), the speed its buffs
 * add up to before the cap and the machine's speed cap. Comparator: {@code round(factor x 10 / 3)} (1.5 = 5, 2 = 7, 2.25 =
 * 8, 3 = 10, 4.5 = 15), 0 without an extension. {@code POWERED} while the uncapped speed is past the cap, so some boost is
 * wasted (never on a heater: its extension is fuel, not speed). Synced only when a reading changes.
 */
public class ExtensionGaugeBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_TICKS = 10;
    private static final String KEY = "createevenmorerecipes.extension_gauge.";

    private int signal;
    private float factor = 1;
    private float speed = 1;
    private float cap = MachineBuffs.BASE_CAP;
    private boolean onMachine;

    public ExtensionGaugeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public @Nullable BlockEntity machine() {
        if (level == null)
            return null;
        Direction facing = getBlockState().getValue(ExtensionGaugeBlock.FACING);
        BlockEntity machine = Lubrications.resolve(level.getBlockEntity(worldPosition.relative(facing.getOpposite())));
        return machine != null && Lubrications.isMachine(machine) ? machine : null;
    }

    public int comparatorSignal() {
        return signal;
    }

    public float factor() {
        return factor;
    }

    public float speed() {
        return speed;
    }

    public float cap() {
        return cap;
    }

    public boolean onMachine() {
        return onMachine;
    }

    /** What the factor means on {@code machine}: the speed factor, or a heater's fuel economy. */
    public float effect(BlockEntity machine) {
        return MachineBuffs.isHeater(machine) ? MachineBuffs.burnShare(factor) : factor;
    }

    /** The comparator signal for an extension factor: 0 when there is none. */
    public static int signalFor(float factor) {
        return factor <= 1 ? 0 : Math.max(1, Math.min(15, Math.round(factor * 10 / 3)));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % CHECK_TICKS != 0)
            return;
        BlockEntity machine = machine();
        boolean attached = machine != null;
        float newFactor = attached ? MachineBuffs.extensionFactor(machine) : 1;
        float newSpeed = attached ? MachineBuffs.uncappedSpeed(machine) : 1;
        float newCap = attached ? MachineBuffs.cap(machine) : MachineBuffs.BASE_CAP;
        boolean capped = attached && newFactor > 1 && !MachineBuffs.isHeater(machine) && newSpeed > newCap + 0.001f;
        if (attached != onMachine || newFactor != factor || newSpeed != speed || newCap != cap) {
            onMachine = attached;
            factor = newFactor;
            speed = newSpeed;
            cap = newCap;
            sendData();
        }
        int newSignal = signalFor(newFactor);
        if (newSignal != signal) {
            signal = newSignal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        BlockState state = getBlockState();
        if (state.getValue(ExtensionGaugeBlock.POWERED) != capped)
            level.setBlock(worldPosition, state.setValue(ExtensionGaugeBlock.POWERED, capped), 3);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Signal", signal);
        tag.putFloat("Factor", factor);
        tag.putFloat("Speed", speed);
        tag.putFloat("Cap", cap);
        tag.putBoolean("OnMachine", onMachine);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        signal = tag.getInt("Signal");
        factor = tag.contains("Factor") ? tag.getFloat("Factor") : 1;
        speed = tag.contains("Speed") ? tag.getFloat("Speed") : 1;
        cap = tag.contains("Cap") ? tag.getFloat("Cap") : MachineBuffs.BASE_CAP;
        onMachine = tag.getBoolean("OnMachine");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        BlockEntity machine = machine();
        if (machine == null || !onMachine) {
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "idle")).withStyle(ChatFormatting.DARK_GRAY));
            return true;
        }
        if (factor <= 1) {
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "none",
                machine.getBlockState().getBlock().getName())).withStyle(ChatFormatting.GRAY));
            return true;
        }
        boolean heater = MachineBuffs.isHeater(machine);
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + (heater ? "fuel" : "boost"),
            machine.getBlockState().getBlock().getName(), Lubrications.formatFactor(effect(machine)))).withStyle(ChatFormatting.GREEN));
        if (!heater) {
            boolean capped = speed > cap + 0.001f;
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + (capped ? "capped" : "speed"),
                Lubrications.formatFactor(Math.min(speed, cap)), Lubrications.formatFactor(cap)))
                .withStyle(capped ? ChatFormatting.RED : ChatFormatting.GRAY));
        }
        return true;
    }
}
