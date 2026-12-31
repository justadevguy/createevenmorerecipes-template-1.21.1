package com.more_recipes.even_more_recipes.casing_expansion.machine;

import java.util.List;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cast Iron Flywheel Stabilizer: high-inertia kinetic block that stores momentum and buffers brief stress spikes
 * (~6 seconds / 120 ticks) while spinning, with minimal passive stress draw.
 */
public class CastIronStabilizerBlock extends RotatedPillarKineticBlock implements IBE<CastIronStabilizerBlock.BE> {

    public CastIronStabilizerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return BE.class;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return CasingExpansion.CAST_IRON_STABILIZER_BE.get();
    }

    public static class BE extends KineticBlockEntity implements IHaveGoggleInformation {

        public static final int BUFFER_TICKS = 120;
        private int chargeTicks;

        public BE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        public int chargeTicks() {
            return chargeTicks;
        }

        @Override
        public void tick() {
            super.tick();
            if (level == null || level.isClientSide)
                return;
            if (Math.abs(getSpeed()) > 0) {
                if (chargeTicks < BUFFER_TICKS)
                    chargeTicks++;
            } else if (chargeTicks > 0) {
                chargeTicks--;
            }
        }

        @Override
        public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
            super.addToGoggleTooltip(tooltip, isPlayerSneaking);
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.cast_iron_stabilizer.buffer",
                Math.round(100f * chargeTicks / BUFFER_TICKS)).withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
            return true;
        }
    }
}
