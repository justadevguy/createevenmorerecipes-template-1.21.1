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
 * Titanium Kinetic Booster: low-friction high-speed kinetic relay encased in Titanium.
 */
public class TitaniumKineticBoosterBlock extends RotatedPillarKineticBlock implements IBE<TitaniumKineticBoosterBlock.BE> {

    public TitaniumKineticBoosterBlock(Properties properties) {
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
        return CasingExpansion.TITANIUM_KINETIC_BOOSTER_BE.get();
    }

    public static class BE extends KineticBlockEntity implements IHaveGoggleInformation {

        public BE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        @Override
        public float propagateRotationTo(KineticBlockEntity target, BlockState stateFrom, BlockState stateTo, BlockPos diff,
                                         boolean connectedViaAxes, boolean connectedViaCogs) {
            return connectedViaAxes ? 2.0f : super.propagateRotationTo(target, stateFrom, stateTo, diff, connectedViaAxes, connectedViaCogs);
        }

        @Override
        public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
            super.addToGoggleTooltip(tooltip, isPlayerSneaking);
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.titanium_kinetic_booster.ratio")
                .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
            return true;
        }
    }
}
