package com.more_recipes.even_more_recipes.revolution.cast_iron;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cam Sequencer BE: advances a 16-step cam cycle proportional to shaft RPM; powers redstone during steps < duty.
 */
public class CamSequencerBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 2.0;

    private ScrollValueBehaviour dutyWindow;
    private float angleAccum;
    private int step;

    public CamSequencerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        dutyWindow = new ScrollValueBehaviour(
            Component.translatable("createevenmorerecipes.cam_sequencer.duty"),
            this,
            new CenteredSideValueBoxTransform((state, dir) -> dir.getAxis().isHorizontal())
        );
        dutyWindow.between(1, 15);
        dutyWindow.value = 4;
        behaviours.add(dutyWindow);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        float speed = Math.abs(getSpeed());
        if (speed < 1f || isOverStressed()) {
            return;
        }
        angleAccum += speed / 16f;
        if (angleAccum >= 5f) {
            angleAccum = 0;
            step = (step + 1) % 16;
            int duty = dutyWindow != null ? dutyWindow.getValue() : 4;
            boolean shouldPower = step < duty;
            if (getBlockState().getValue(CamSequencerBlock.POWERED) != shouldPower) {
                level.setBlock(worldPosition, getBlockState().setValue(CamSequencerBlock.POWERED, shouldPower), 3);
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Step", step);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        step = tag.getInt("Step");
    }
}
