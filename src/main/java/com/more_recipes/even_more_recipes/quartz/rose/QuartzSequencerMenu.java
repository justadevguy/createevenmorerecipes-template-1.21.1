package com.more_recipes.even_more_recipes.quartz.rose;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * The Quartz Sequencer's menu: no slots, only synced data (16 strengths and the step index). The screen changes the
 * pattern with menu buttons: id {@code step * 16 + strength} (0-255) sets a step, {@link #CLEAR} sets every step to 0,
 * {@link #RESET} goes back to step 1.
 */
public class QuartzSequencerMenu extends AbstractContainerMenu {

    public static final int CLEAR = 256, RESET = 257;

    @Nullable
    private final QuartzSequencerBlockEntity sequencer;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    /** Server side. */
    public QuartzSequencerMenu(int id, QuartzSequencerBlockEntity sequencer) {
        this(id, sequencer, sequencer.data, ContainerLevelAccess.create(sequencer.getLevel(), sequencer.getBlockPos()));
    }

    /** Client side: stand-in data filled by the server's sync. */
    public static QuartzSequencerMenu fromNetwork(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        return new QuartzSequencerMenu(id, null, new SimpleContainerData(QuartzSequencerBlockEntity.STEPS + 1),
            ContainerLevelAccess.NULL);
    }

    private QuartzSequencerMenu(int id, @Nullable QuartzSequencerBlockEntity sequencer, ContainerData data, ContainerLevelAccess access) {
        super(RoseQuartzBlocks.SEQUENCER_MENU.get(), id);
        this.sequencer = sequencer;
        this.data = data;
        this.access = access;
        addDataSlots(data);
    }

    public int strength(int step) {
        return data.get(step);
    }

    /** Sets a value on this side only, for instant feedback while dragging (the server's sync follows). */
    public void setLocal(int step, int value) {
        data.set(step, value);
    }

    public int step() {
        return data.get(QuartzSequencerBlockEntity.STEPS);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (sequencer == null || sequencer.isRemoved())
            return false;
        if (id >= 0 && id < CLEAR) {
            sequencer.setStrength(id >> 4, id & 15);
            return true;
        }
        if (id == CLEAR) {
            sequencer.clearAll();
            return true;
        }
        if (id == RESET) {
            sequencer.resetStep();
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> level.getBlockState(pos).is(RoseQuartzBlocks.SEQUENCER.get())
            && SableCompat.distanceSqr(level, Vec3.atCenterOf(pos), player.position()) <= 64, true);
    }
}
