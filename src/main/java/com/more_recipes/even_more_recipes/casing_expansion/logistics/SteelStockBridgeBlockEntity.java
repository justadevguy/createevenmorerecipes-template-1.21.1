package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Holds a {@link LogisticallyLinkedBehaviour} tuned to a Stock Network for read-only cross-wing visibility.
 */
public class SteelStockBridgeBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public LogisticallyLinkedBehaviour link;

    public SteelStockBridgeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        link = new LogisticallyLinkedBehaviour(this, true);
        behaviours.add(link);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_stock_bridge.title")
            .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_stock_bridge.network",
            link != null && link.freqId != null ? link.freqId.toString().substring(0, 8) : "unlinked")
            .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        return true;
    }
}
