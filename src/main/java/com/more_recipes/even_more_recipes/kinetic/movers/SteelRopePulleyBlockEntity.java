package com.more_recipes.even_more_recipes.kinetic.movers;

import java.util.List;

import com.simibubi.create.content.contraptions.pulley.PulleyBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Create's pulley block entity, moving {@value SteelMovers#SPEED_MULTIPLIER}x as fast with
 * {@value SteelMovers#REACH_MULTIPLIER}x the rope. Like the Steel Mechanical Piston it takes Create's movement step
 * twice per tick (Create keeps a step under half a block, which its collision snapping relies on). Create also reads
 * the rope limit when it counts existing rope at assembly and when a carried pulley drags its rope: those two are
 * doubled by {@code PulleyBlockEntitySteelMixin} and {@code ContraptionMixin}.
 */
public class SteelRopePulleyBlockEntity extends PulleyBlockEntity {

    public SteelRopePulleyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static int maxRopeLength() {
        return AllConfigs.server().kinetics.maxRopeLength.get() * SteelMovers.REACH_MULTIPLIER;
    }

    @Override
    protected int getExtensionRange() {
        return Math.max(0, Math.min(maxRopeLength(), (worldPosition.getY() - 1) - level.getMinBuildHeight()));
    }

    @Override
    public void tick() {
        super.tick();
        if (isVirtual())
            return;
        for (int i = 1; i < SteelMovers.SPEED_MULTIPLIER; i++)
            extraStep();
        invalidateRenderBoundingBox();
    }

    /**
     * The movement half of {@code LinearActuatorBlockEntity.tick}, run once more per tick (see
     * {@code SteelMechanicalPistonBlockEntity.extraStep}, which this mirrors).
     */
    private void extraStep() {
        if (isPassive() || waitingForSpeedChange || !running)
            return;
        if (!level.isClientSide && assembleNextTick)
            return;
        boolean contraptionPresent = movedContraption != null;
        if (needsContraption && !contraptionPresent)
            return;

        float savedDiff = clientOffsetDiff;
        clientOffsetDiff = 0;
        float movementSpeed = getMovementSpeed();
        clientOffsetDiff = savedDiff;

        boolean locked = false;
        if (sequencedOffsetLimit > 0) {
            sequencedOffsetLimit = Math.max(0, sequencedOffsetLimit - Math.abs(movementSpeed));
            locked = sequencedOffsetLimit == 0;
        }
        float newOffset = offset + movementSpeed;
        if ((int) newOffset != (int) offset)
            visitNewPosition();
        // visitNewPosition may have disassembled a rope-only pulley that reached a block
        if (!running)
            return;

        if (locked) {
            forceMove = true;
            resetContraptionToOffset();
            sendData();
        }

        if (contraptionPresent) {
            if (moveAndCollideContraption()) {
                movedContraption.setContraptionMotion(Vec3.ZERO);
                offset = getGridOffset(offset);
                resetContraptionToOffset();
                collided();
                return;
            }
        }

        if (!contraptionPresent || !movedContraption.isStalled())
            offset = newOffset;

        int extensionRange = getExtensionRange();
        if (offset <= 0 || offset >= extensionRange) {
            offset = offset <= 0 ? 0 : extensionRange;
            if (!level.isClientSide) {
                moveAndCollideContraption();
                resetContraptionToOffset();
                tryDisassemble();
                if (waitingForSpeedChange) {
                    forceMove = true;
                    sendData();
                }
            }
        }
    }

    @Override
    public float getInterpolatedOffset(float partialTicks) {
        if (isVirtual())
            return super.getInterpolatedOffset(partialTicks);
        boolean moving = running && (movedContraption == null || !movedContraption.isStalled());
        float pt = moving ? partialTicks : .5f;
        return Mth.clamp(offset + (pt - .5f) * getMovementSpeed() * SteelMovers.SPEED_MULTIPLIER, 0,
            getExtensionRange());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.steel_movers.double_speed_reach")
            .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        return true;
    }
}
