package com.more_recipes.even_more_recipes.pyro.fireworks;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The programme of a Firing Board: when started it emits redstone strength 1, then 2, ... up to {@code steps}, each for {@code tempo}
 * ticks, then goes quiet. Strength N next to a Mortar Rack fires its slot N; a Mortar Tube fires on every step. Started by a rising
 * redstone signal on any side or by a right-click. Ticks only while running.
 */
public class FiringBoardBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int MAX_STEPS = 14;
    /** The tempo choices, in ticks per step. */
    public static final int[] TEMPOS = {4, 6, 10, 15, 20, 40};

    private int steps = 4;
    private int tempoIndex = 2;
    private int step;
    private int delay;
    private boolean powered;

    public FiringBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int steps() { return steps; }
    public int tempo() { return TEMPOS[tempoIndex]; }
    public boolean running() { return step > 0; }

    public void cycleSteps() {
        steps = steps % MAX_STEPS + 1;
        sync();
    }

    public void cycleTempo() {
        tempoIndex = (tempoIndex + 1) % TEMPOS.length;
        sync();
    }

    /** Starts the programme (or stops a running one). */
    public void toggle() {
        if (running())
            setStep(0);
        else {
            delay = tempo();
            setStep(1);
        }
    }

    /** The redstone input changed: a rising edge starts the programme. */
    public void onPowered(boolean now) {
        if (now && !powered && !running()) {
            delay = tempo();
            setStep(1);
        }
        powered = now;
    }

    public void serverTick() {
        if (step == 0 || level == null)
            return;
        if (--delay > 0)
            return;
        delay = tempo();
        setStep(step >= steps ? 0 : step + 1);
    }

    private void setStep(int value) {
        step = value;
        setChanged();
        if (level != null)
            level.setBlock(worldPosition, getBlockState().setValue(FiringBoardBlock.POWER, value), 3);
    }

    private void sync() {
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Steps", steps);
        tag.putInt("Tempo", tempoIndex);
        tag.putInt("Step", step);
        tag.putInt("Delay", delay);
        tag.putBoolean("Powered", powered);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        steps = tag.contains("Steps") ? Math.max(1, Math.min(MAX_STEPS, tag.getInt("Steps"))) : 4;
        tempoIndex = Math.max(0, Math.min(TEMPOS.length - 1, tag.contains("Tempo") ? tag.getInt("Tempo") : 2));
        step = tag.getInt("Step");
        delay = tag.getInt("Delay");
        powered = tag.getBoolean("Powered");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.goggles.pyro.firing_board")).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("     ").append(Component.translatable("createevenmorerecipes.goggles.pyro.board_steps", steps)).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("     ").append(Component.translatable("createevenmorerecipes.goggles.pyro.board_tempo", tempo())).withStyle(ChatFormatting.AQUA));
        if (running())
            tooltip.add(Component.literal("     ").append(Component.translatable("createevenmorerecipes.goggles.pyro.board_step", step, steps)).withStyle(ChatFormatting.GOLD));
        return true;
    }
}
