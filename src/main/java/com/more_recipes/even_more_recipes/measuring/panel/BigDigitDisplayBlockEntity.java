package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.List;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Displays side by side with the same facing join into one of up to {@value #MAX_WIDTH} blocks. The first link among
 * them feeds the whole row (without one, the redstone signal at the left end); the left one draws the number.
 */
public class BigDigitDisplayBlockEntity extends PanelBlockEntity {

    public static final int MAX_WIDTH = 8;
    private int index, width = 1;

    public BigDigitDisplayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 1);
    }

    /** Position in the joined row, 0 at the viewer's left. */
    public int index() {
        return index;
    }

    public int width() {
        return width;
    }

    private BigDigitDisplayBlockEntity neighbour(BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof BigDigitDisplayBlockEntity other
            && other.getBlockState().getValue(PanelBlock.FACING) == getBlockState().getValue(PanelBlock.FACING)
                ? other : null;
    }

    @Override
    protected Reading measure() {
        Direction right = getBlockState().getValue(PanelBlock.FACING).getCounterClockWise();
        int leftCount = 0;
        while (leftCount < 64 && neighbour(worldPosition.relative(right, -leftCount - 1)) != null)
            leftCount++;
        int newIndex = leftCount % MAX_WIDTH;
        BlockPos start = worldPosition.relative(right, -newIndex);
        int newWidth = 0;
        BigDigitDisplayBlockEntity linked = null;
        for (int i = 0; i < MAX_WIDTH; i++) {
            BigDigitDisplayBlockEntity member = neighbour(start.relative(right, i));
            if (member == null)
                break;
            newWidth++;
            if (linked == null && member.link(0) != null)
                linked = member;
        }
        if (newIndex != index || newWidth != width) {
            index = newIndex;
            width = Math.max(1, newWidth);
            setChanged();
            sendData();
        }
        if (linked == null) {
            int signal = level.getBestNeighborSignal(start);
            return new Reading(Float.NaN, String.valueOf(signal), signal, false, false, List.of(line("signal", signal)));
        }
        Cell cell = linked.cellOf(linked.link(0));
        Reading source = linked.sourceOf(0);
        return new Reading(Float.NaN, cell.readout(), source == null ? 0 : source.comparator(), cell.on(),
            source != null && source.output(), List.of(cellLine(cell)));
    }

    @Override
    public AABB getRenderBox() {
        return new AABB(worldPosition).inflate(MAX_WIDTH, 0, MAX_WIDTH);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Index", index);
        compound.putInt("Width", width);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        index = compound.getInt("Index");
        width = Math.max(1, compound.getInt("Width"));
        super.read(compound, registries, clientPacket);
    }
}
