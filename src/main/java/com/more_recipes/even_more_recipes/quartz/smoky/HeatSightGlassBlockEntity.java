package com.more_recipes.even_more_recipes.quartz.smoky;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stateless: every {@link #CHECK_INTERVAL} ticks (server only) it reads the heat of the host behind the window, sets the
 * HEAT blockstate when it changed and tells neighbouring comparators. Nothing is saved.
 */
public class HeatSightGlassBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_INTERVAL = 10;
    static final String[] LEVELS = {"none", "smouldering", "kindled", "seething", "ultra"};

    public HeatSightGlassBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    private Direction facing() {
        return getBlockState().getValue(DirectionalBlock.FACING);
    }

    private BlockPos hostPos() {
        return worldPosition.relative(facing().getOpposite());
    }

    private boolean hasHost() {
        return level != null && HeatSightGlassBlock.isHost(level.getBlockState(hostPos()));
    }

    private int read() {
        return level == null ? 0 : HeatSightGlassBlock.index(HeatSightGlassBlock.heatAt(level, hostPos()));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % CHECK_INTERVAL != 0)
            return;
        int heat = read();
        BlockState state = getBlockState();
        if (state.getValue(HeatSightGlassBlock.HEAT) == heat)
            return;
        level.setBlock(worldPosition, state.setValue(HeatSightGlassBlock.HEAT, heat), Block.UPDATE_CLIENTS);
        level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (!hasHost()) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.heat_sight_glass.no_host")
                .withStyle(ChatFormatting.RED)));
            return true;
        }
        int heat = read();
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.heat_sight_glass.heat")
                .withStyle(ChatFormatting.GRAY)).append(" ")
            .append(Component.translatable("createevenmorerecipes.heat_sight_glass.level." + LEVELS[heat])
                .withStyle(heat == 0 ? ChatFormatting.DARK_GRAY : heat == 4 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD)));
        return true;
    }
}
