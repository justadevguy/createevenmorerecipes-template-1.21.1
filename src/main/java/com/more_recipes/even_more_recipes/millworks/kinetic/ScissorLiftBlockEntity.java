package com.more_recipes.even_more_recipes.millworks.kinetic;

import java.util.List;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.ContraptionCollider;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.contraptions.piston.LinearActuatorBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.foundation.utility.ServerSpeedProvider;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Scissor Lift: Create's {@link LinearActuatorBlockEntity} moving a {@link ScissorLiftContraption} straight up.
 * Positive speed raises, negative lowers, at a Mechanical Piston's speed. The extension (1 to {@value #MAX_RANGE}
 * blocks) is a scroll value on the sides; the movement mode scroll sits under the block. Where the contraption was
 * placed (the rest height) is saved, and the next assembly carries on from there. The platform and arms are drawn by the
 * renderer at {@link #getInterpolatedOffset} (the rest height while idle).
 */
public class ScissorLiftBlockEntity extends LinearActuatorBlockEntity {

    /** The longest extension. Quoted in lang text. */
    public static final int MAX_RANGE = 8;

    private ScrollValueBehaviour range;
    private int extensionLength = MAX_RANGE;
    private int restOffset;

    public ScissorLiftBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        range = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.millworks.scissor_lift.range"), this,
            new CenteredSideValueBoxTransform((state, d) ->
                d.getAxis().isHorizontal() && d.getAxis() != state.getValue(ScissorLiftBlock.HORIZONTAL_AXIS)));
        range.between(1, MAX_RANGE);
        range.value = MAX_RANGE;
        behaviours.add(range);
    }

    @Override
    protected ValueBoxTransform getMovementModeSlot() {
        return new CenteredSideValueBoxTransform((state, d) -> d == Direction.DOWN);
    }

    public int getRestOffset() {
        return restOffset;
    }

    /** The platform height to draw: the moving offset while running, the rest height otherwise. */
    public float getPlatformHeight(float partialTicks) {
        return running ? getInterpolatedOffset(partialTicks) : restOffset;
    }

    @Override
    protected void assemble() throws AssemblyException {
        if (!(level.getBlockState(worldPosition).getBlock() instanceof ScissorLiftBlock))
            return;
        int length = range.getValue();
        int rest = Mth.clamp(restOffset, 0, length);
        ScissorLiftContraption contraption = new ScissorLiftContraption(worldPosition, length, rest, getMovementSpeed() < 0);
        if (!contraption.assemble(level, worldPosition)) {
            if (restOffset != 0) {
                restOffset = 0;
                offset = 0;
                sendData();
            }
            return;
        }

        Direction movement = getMovementSpeed() < 0 ? Direction.DOWN : Direction.UP;
        BlockPos anchor = contraption.anchor;
        if (ContraptionCollider.isCollidingWithWorld(level, contraption, anchor.relative(movement), movement))
            return;

        // Already at the limit it would move towards.
        float resultingOffset = rest + Math.signum(getMovementSpeed()) * .5f;
        if (resultingOffset <= 0 || resultingOffset >= length)
            return;

        extensionLength = length;
        running = true;
        offset = rest;
        sendData();
        clientOffsetDiff = 0;

        contraption.removeBlocksFromWorld(level, BlockPos.ZERO);
        movedContraption = ControlledContraptionEntity.create(getLevel(), this, contraption);
        resetContraptionToOffset();
        forceMove = true;
        level.addFreshEntity(movedContraption);
        AllSoundEvents.CONTRAPTION_ASSEMBLE.playOnServer(level, worldPosition);
    }

    @Override
    public void disassemble() {
        if (!running && movedContraption == null)
            return;
        restOffset = Mth.clamp((int) (offset + .5f), 0, extensionLength);
        offset = restOffset;
        if (movedContraption != null) {
            resetContraptionToOffset();
            movedContraption.disassemble();
            AllSoundEvents.CONTRAPTION_DISASSEMBLE.playOnServer(level, worldPosition);
        }
        running = false;
        movedContraption = null;
        sendData();
    }

    @Override
    protected void collided() {
        super.collided();
        if (!running && getMovementSpeed() > 0)
            assembleNextTick = true;
    }

    @Override
    public float getMovementSpeed() {
        float movementSpeed = Mth.clamp(convertToLinear(getSpeed()), -.49f, .49f);
        if (level.isClientSide)
            movementSpeed *= ServerSpeedProvider.get();
        movementSpeed += clientOffsetDiff / 2f;
        movementSpeed = Mth.clamp(movementSpeed, 0 - offset, getExtensionRange() - offset);
        if (sequencedOffsetLimit >= 0)
            movementSpeed = (float) Mth.clamp(movementSpeed, -sequencedOffsetLimit, sequencedOffsetLimit);
        return movementSpeed;
    }

    @Override
    protected int getExtensionRange() {
        return running ? extensionLength : range.getValue();
    }

    @Override
    protected int getInitialOffset() {
        return movedContraption == null ? 0
            : ((ScissorLiftContraption) movedContraption.getContraption()).getInitialExtensionProgress();
    }

    @Override
    protected Vec3 toMotionVector(float speed) {
        return new Vec3(0, speed, 0);
    }

    @Override
    protected Vec3 toPosition(float offset) {
        BlockPos anchor = movedContraption.getContraption().anchor;
        int initial = ((ScissorLiftContraption) movedContraption.getContraption()).getInitialExtensionProgress();
        return new Vec3(anchor.getX(), anchor.getY() + (offset - initial), anchor.getZ());
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("ExtensionLength", extensionLength);
        compound.putInt("RestOffset", restOffset);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        extensionLength = compound.contains("ExtensionLength") ? compound.getInt("ExtensionLength") : MAX_RANGE;
        restOffset = compound.getInt("RestOffset");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.millworks.scissor_lift.height",
            String.format("%.1f", getPlatformHeight(0)), getExtensionRange()).withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        return true;
    }
}
