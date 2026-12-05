package com.more_recipes.even_more_recipes.kinetic.movers;

import java.util.List;

import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Create's piston block entity, moving {@value SteelMovers#SPEED_MULTIPLIER}x as fast. Create keeps a step under half a
 * block (its collision snapping relies on that), so instead of a bigger step this takes Create's movement step twice
 * per tick: see {@link #extraStep()}. The doubled pole limit is in the mixins ({@code PistonContraptionSteelMixin}).
 */
public class SteelMechanicalPistonBlockEntity extends MechanicalPistonBlockEntity {

    public SteelMechanicalPistonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        for (int i = 1; i < SteelMovers.SPEED_MULTIPLIER; i++)
            extraStep();
    }

    /**
     * The movement half of {@code LinearActuatorBlockEntity.tick}, run once more per tick (assembly, speed-change
     * waiting and the kinetic tick stay once per tick). Collision, the extension limit and the sequenced-gearshift
     * distance behave exactly as in Create's own step. The client's sync term is left out, so it is not applied twice.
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
        return Mth.clamp(offset + (partialTicks - .5f) * getMovementSpeed() * SteelMovers.SPEED_MULTIPLIER, 0,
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
