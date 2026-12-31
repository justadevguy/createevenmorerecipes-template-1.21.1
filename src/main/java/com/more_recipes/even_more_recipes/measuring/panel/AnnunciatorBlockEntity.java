package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Eight named warning lamps in two columns of four. A lamp lights while its source signals (a switch or alarm that is
 * on, or a plain block with a signal). A newly lit lamp beeps and blinks until the panel is clicked. It gives a
 * redstone signal while any lamp is lit; the comparator reads how many are.
 */
public class AnnunciatorBlockEntity extends PanelBlockEntity {

    private int lit, acknowledged;

    public AnnunciatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 8);
    }

    @Override
    public int slotAt(float u, float v) {
        return (u < .5f ? 0 : 1) + 2 * Math.min(3, (int) (v * 4));
    }

    /** Whether the lamp of {@code slot} is lit and not yet acknowledged (client too). */
    public boolean blinking(int slot) {
        return cell(slot).on() && (acknowledged & 1 << slot) == 0;
    }

    @Override
    public boolean onEmptyHandUse(Player player) {
        if (level != null && !level.isClientSide) {
            acknowledged = lit;
            notifyUpdate();
        }
        return true;
    }

    @Override
    protected Reading measure() {
        List<Component> lines = new ArrayList<>();
        int now = 0;
        for (int slot = 0; slot < slots(); slot++) {
            Cell cell = cell(slot);
            if (!cell.linked())
                continue;
            if (cell.on())
                now |= 1 << slot;
            lines.add(Component.literal((slot + 1) + " " + cell.label() + ": ")
                .append(line(cell.offline() ? "offline" : cell.on() ? "alarm" : "ok")));
        }
        if ((now & ~lit) != 0 && level != null)
            level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 1, 1.6f);
        acknowledged &= now;
        lit = now;
        if (lines.isEmpty())
            lines.add(line("unlinked"));
        int count = Integer.bitCount(now);
        return new Reading(Float.NaN, String.valueOf(count), count, count > 0, count > 0, lines);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("LitLamps", lit);
        compound.putInt("Acknowledged", acknowledged);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        lit = compound.getInt("LitLamps");
        acknowledged = compound.getInt("Acknowledged");
        super.read(compound, registries, clientPacket);
    }
}
