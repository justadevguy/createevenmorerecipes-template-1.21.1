package com.more_recipes.even_more_recipes.millworks.kinetic;

import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.TranslatingContraption;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.Level;

/**
 * What a Scissor Lift carries: everything glued, chassis-linked or otherwise attached to the blocks on its platform.
 * Unlike Create's piston contraption it has no poles; the arms are drawn by the lift's renderer. The anchor is the first
 * block above the platform (the lift's own block is never part of the structure).
 */
public class ScissorLiftContraption extends TranslatingContraption {

    protected BlockPos liftPos = BlockPos.ZERO;
    protected int extensionLength;
    protected int initialExtensionProgress;
    protected boolean retract;

    /** For Create's deserialisation. */
    public ScissorLiftContraption() {}

    public ScissorLiftContraption(BlockPos liftPos, int extensionLength, int initialExtensionProgress, boolean retract) {
        this.liftPos = liftPos;
        this.extensionLength = extensionLength;
        this.initialExtensionProgress = initialExtensionProgress;
        this.retract = retract;
    }

    @Override
    public ContraptionType getType() {
        return MillKinetics.SCISSOR_LIFT_CONTRAPTION.get();
    }

    /** {@code pos} is the lift's block. False (and nothing moved) when nothing sits on the platform. */
    @Override
    public boolean assemble(Level world, BlockPos pos) throws AssemblyException {
        liftPos = pos;
        BlockPos start = pos.above(1 + initialExtensionProgress);
        if (!searchMovedStructure(world, start, retract ? Direction.DOWN : Direction.UP))
            return false;
        if (getBlocks().isEmpty())
            return false;
        startMoving(world);
        return true;
    }

    @Override
    protected boolean isAnchoringBlockAt(BlockPos pos) {
        return pos.equals(liftPos);
    }

    public int getInitialExtensionProgress() {
        return initialExtensionProgress;
    }

    @Override
    public void readNBT(Level world, CompoundTag nbt, boolean spawnData) {
        super.readNBT(world, nbt, spawnData);
        liftPos = NbtUtils.readBlockPos(nbt, "LiftPos").orElse(BlockPos.ZERO);
        extensionLength = nbt.getInt("ExtensionLength");
        initialExtensionProgress = nbt.getInt("InitialLength");
        retract = nbt.getBoolean("Retract");
    }

    @Override
    public CompoundTag writeNBT(HolderLookup.Provider registries, boolean spawnPacket) {
        CompoundTag tag = super.writeNBT(registries, spawnPacket);
        tag.put("LiftPos", NbtUtils.writeBlockPos(liftPos));
        tag.putInt("ExtensionLength", extensionLength);
        tag.putInt("InitialLength", initialExtensionProgress);
        tag.putBoolean("Retract", retract);
        return tag;
    }
}
