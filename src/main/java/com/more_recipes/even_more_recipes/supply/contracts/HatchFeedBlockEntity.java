package com.more_recipes.even_more_recipes.supply.contracts;

import java.util.List;

import com.more_recipes.even_more_recipes.multiblocks.MultiblockHatchBlockEntity;
import com.more_recipes.even_more_recipes.trolley.AddressedStationBlockEntity;
import com.more_recipes.even_more_recipes.trolley.LoadingStationBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A station against a supply hatch: it takes the trolleys addressed to that hatch and unloads them into it. */
public class HatchFeedBlockEntity extends AddressedStationBlockEntity {
    public HatchFeedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** No filter slot: the hatch is the address. */
    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    private MultiblockHatchBlockEntity hatch() {
        Direction facing = getBlockState().getValue(LoadingStationBlock.FACING);
        return level != null && level.getBlockEntity(worldPosition.relative(facing)) instanceof MultiblockHatchBlockEntity h
            ? h : null;
    }

    @Override
    public String address() {
        MultiblockHatchBlockEntity hatch = hatch();
        return hatch == null ? "" : hatch.address();
    }

    @Override
    public boolean hasAddress() {
        return !address().isBlank();
    }

    /** Without a hatch it is nobody's fallback stop. */
    @Override
    protected boolean isFallback() {
        return false;
    }

    @Override
    protected boolean unloadsHere(ItemStack trolley, ItemStack cargo) {
        return hasAddress() && super.unloadsHere(trolley, cargo);
    }
}
