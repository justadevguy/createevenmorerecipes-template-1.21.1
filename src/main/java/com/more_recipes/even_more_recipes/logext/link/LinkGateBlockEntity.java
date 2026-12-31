package com.more_recipes.even_more_recipes.logext.link;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.LogExtLockBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Link Gate: the Stock Link answers only while the gate is open. Powered = shut: the link offers nothing and sends nothing
 * (Create caches a network's stock for a second, so a Stock Keeper may take that long to notice). Any shut gate shuts the link.
 */
public class LinkGateBlockEntity extends LinkExtBlockEntity {

    public LinkGateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean powered() {
        BlockState state = getBlockState();
        return state.hasProperty(LogExtLockBlock.POWERED) && state.getValue(LogExtLockBlock.POWERED);
    }

    @Override
    public boolean closes() {
        return powered();
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + (powered() ? "gate.shut" : "gate.open")));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + (powered() ? "gate.shut" : "gate.open")),
            powered() ? ChatFormatting.RED : ChatFormatting.GREEN));
    }
}
