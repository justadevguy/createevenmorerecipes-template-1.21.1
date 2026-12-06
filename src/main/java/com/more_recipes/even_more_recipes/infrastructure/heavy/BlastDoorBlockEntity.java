package com.more_recipes.even_more_recipes.infrastructure.heavy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Blast Door's controller (bottom-middle part). It keeps the lock and the redstone state, and the slide progress:
 * 0 = closed, {@link BlastDoorBlock#ANIMATION_TICKS} = open. Progress only changes while the blockstate says MOVING
 * (both sides run the same count; the server clears MOVING when it is done), and is not saved: a loaded door is at rest.
 */
public class BlastDoorBlockEntity extends BlockEntity {

    private int progress = -1;
    private boolean locked;
    private boolean powered;

    public BlastDoorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
        setChanged();
    }

    public boolean isPowered() {
        return powered;
    }

    public void setPowered(boolean powered) {
        this.powered = powered;
        setChanged();
    }

    private int target() {
        return getBlockState().getValue(BlastDoorBlock.OPEN) ? BlastDoorBlock.ANIMATION_TICKS : 0;
    }

    public void tick() {
        BlockState state = getBlockState();
        if (progress < 0) {
            progress = target();
            if (!state.getValue(BlastDoorBlock.MOVING))
                return;
            // Saved mid-slide: it is at rest now.
            if (level != null && !level.isClientSide)
                BlastDoorBlock.finishMoving(level, worldPosition, state.getValue(BlastDoorBlock.FACING));
            return;
        }
        if (!state.getValue(BlastDoorBlock.MOVING)) {
            progress = target();
            return;
        }
        int target = target();
        if (progress < target)
            progress++;
        else if (progress > target)
            progress--;
        if (progress == target && level != null && !level.isClientSide)
            BlastDoorBlock.finishMoving(level, worldPosition, state.getValue(BlastDoorBlock.FACING));
    }

    /** 0 (closed) to 1 (open), eased, for the renderer. */
    public float visualProgress(float partialTicks) {
        float p = progress < 0 ? 0 : progress;
        int target = target();
        if (p != target)
            p += Math.signum(target - p) * partialTicks;
        float t = Mth.clamp(p / BlastDoorBlock.ANIMATION_TICKS, 0, 1);
        return t * t * (3 - 2 * t);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Locked", locked);
        tag.putBoolean("Powered", powered);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        locked = tag.getBoolean("Locked");
        powered = tag.getBoolean("Powered");
    }
}
