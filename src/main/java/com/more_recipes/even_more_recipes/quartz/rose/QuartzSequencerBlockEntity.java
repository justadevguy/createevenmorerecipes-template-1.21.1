package com.more_recipes.even_more_recipes.quartz.rose;

import java.util.Arrays;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Quartz Sequencer's block entity: 16 steps with an output strength 0-15 each and the current step index. A rising
 * edge on the back advances one step (see {@link QuartzSequencerBlock}). New sequencers start with step 1 at 15 and the
 * rest at 0. Saved in NBT (also sent to the client for goggles and the menu).
 */
public class QuartzSequencerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, MenuProvider {

    public static final int STEPS = 16;

    private final byte[] strengths = new byte[STEPS];
    private int step;

    /** Menu data: 16 strengths, then the step. Read only; the menu changes values through its buttons. */
    final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return index < STEPS ? strengths[index] : step;
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return STEPS + 1;
        }
    };

    public QuartzSequencerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        strengths[0] = 15;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** Output strength of the current step. */
    public int strength() {
        return strengths[step];
    }

    public int strength(int index) {
        return strengths[index];
    }

    public int step() {
        return step;
    }

    public void setStrength(int index, int value) {
        value = Mth.clamp(value, 0, 15);
        if (index < 0 || index >= STEPS || strengths[index] == value)
            return;
        strengths[index] = (byte) value;
        changed(index == step);
    }

    public void clearAll() {
        if (isEmptyPattern())
            return;
        Arrays.fill(strengths, (byte) 0);
        changed(true);
    }

    private boolean isEmptyPattern() {
        for (byte b : strengths)
            if (b != 0)
                return false;
        return true;
    }

    public void resetStep() {
        if (step == 0)
            return;
        step = 0;
        changed(true);
    }

    /** One step on, wrapping after the 16th. */
    public void advance() {
        step = (step + 1) % STEPS;
        changed(true);
    }

    private void changed(boolean output) {
        setChanged();
        sendData();
        if (output && level != null && !level.isClientSide && getBlockState().getBlock() instanceof QuartzSequencerBlock block)
            block.outputChanged(level, worldPosition, getBlockState());
    }

    // ---- Menu ---------------------------------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new QuartzSequencerMenu(id, this);
    }

    // ---- Saving -------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        tag.putByteArray("Steps", strengths);
        tag.putInt("Step", step);
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Steps")) {
            byte[] saved = tag.getByteArray("Steps");
            for (int i = 0; i < STEPS; i++)
                strengths[i] = i < saved.length ? (byte) Mth.clamp(saved[i], 0, 15) : 0;
        }
        step = Mth.clamp(tag.getInt("Step"), 0, STEPS - 1);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.quartz_sequencer.goggles.title")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.quartz_sequencer.goggles.step",
            Component.literal(String.valueOf(step + 1)).withStyle(ChatFormatting.AQUA),
            Component.literal(String.valueOf(strength())).withStyle(ChatFormatting.GOLD)).withStyle(ChatFormatting.GRAY)));
        MutableComponent pattern = Component.literal("    ");
        for (int i = 0; i < STEPS; i++) {
            ChatFormatting colour = i == step ? ChatFormatting.GOLD : strengths[i] > 0 ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY;
            MutableComponent digit = Component.literal(Integer.toHexString(strengths[i]).toUpperCase()).withStyle(colour);
            if (i == step)
                digit.withStyle(ChatFormatting.BOLD);
            pattern.append(digit);
            if (i < STEPS - 1)
                pattern.append(Component.literal(i % 4 == 3 ? "  " : " "));
        }
        tooltip.add(pattern);
        return true;
    }
}
