package com.more_recipes.even_more_recipes.measuring.flow;

import java.util.List;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lets exactly one batch through, then shuts. The batch is set on a side face in steps of {@value #STEP} mB; a redstone
 * pulse or an empty hand starts the next one. A comparator reads the progress, 15 once the batch is through.
 */
public class BatchingValveBlockEntity extends FlowGateBlockEntity {

    public static final int STEP = 250;
    public static final int MAX_STEPS = 256;
    public static final int DEFAULT_STEPS = 4;

    private ScrollValueBehaviour batch;
    private int through;

    public BatchingValveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        batch = new ScrollValueBehaviour(Component.translatable(KEY + "batch"), this, new CenteredSideValueBoxTransform(
            (state, face) -> face.getAxis() != state.getValue(DirectionalBlock.FACING).getAxis())) {
            { value = DEFAULT_STEPS; }
        };
        batch.between(1, MAX_STEPS);
        batch.withFormatter(v -> v * STEP + " mB");
        behaviours.add(batch);
    }

    public int batchSize() {
        return (batch == null ? DEFAULT_STEPS : batch.getValue()) * STEP;
    }

    private void restart() {
        through = 0;
        setChanged();
        refresh();
    }

    @Override
    protected int allowance() {
        return Math.max(0, batchSize() - through);
    }

    @Override
    protected void passed(int amount) {
        through += amount;
        setChanged();
    }

    @Override
    protected void onPulse() {
        restart();
    }

    @Override
    public boolean onEmptyHandUse(Player player) {
        if (level != null && !level.isClientSide)
            restart();
        return true;
    }

    @Override
    protected Reading measure() {
        int size = batchSize();
        int shown = Math.min(through, size);
        boolean done = shown >= size;
        int comparator = done ? 15 : (int) (shown * 14L / size);
        return new Reading(Float.NaN, shown + "\n/" + size, comparator, done, false,
            List.of(line("through", shown, size), line(done ? "shut" : "open")));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Through", through);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        through = compound.getInt("Through");
        super.read(compound, registries, clientPacket);
    }
}
