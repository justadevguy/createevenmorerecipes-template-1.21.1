package com.more_recipes.even_more_recipes.multiblocks;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Kinetic port BE linking Create shaft rotation to a {@link MultiblockControllerBlockEntity}.
 */
public class KineticPortBlockEntity extends KineticBlockEntity {

    private @Nullable BlockPos controllerPos;

    public KineticPortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void setController(@Nullable BlockPos pos) {
        this.controllerPos = pos;
        setChanged();
    }

    public @Nullable BlockPos controllerPos() {
        return controllerPos;
    }

    public HatchTier tier() {
        if (getBlockState().hasProperty(MultiblockHatchBlock.TIER))
            return getBlockState().getValue(MultiblockHatchBlock.TIER);
        return HatchTier.CAST_IRON;
    }

    public @Nullable MultiblockControllerBlockEntity controller() {
        if (level == null || controllerPos == null || !level.isLoaded(controllerPos))
            return null;
        if (level.getBlockEntity(controllerPos) instanceof MultiblockControllerBlockEntity c)
            return c;
        return null;
    }

    public void notifyControllerDirty() {
        MultiblockControllerBlockEntity c = controller();
        if (c != null)
            c.requestScan();
    }

    public float absSpeed() {
        return isOverStressed() ? 0f : Math.abs(getSpeed());
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (controllerPos != null)
            tag.put("Controller", NbtUtils.writeBlockPos(controllerPos));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        controllerPos = NbtUtils.readBlockPos(tag, "Controller").orElse(null);
    }
}
