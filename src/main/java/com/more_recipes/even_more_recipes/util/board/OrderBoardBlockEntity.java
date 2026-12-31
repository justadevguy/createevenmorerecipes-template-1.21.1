package com.more_recipes.even_more_recipes.util.board;

import com.more_recipes.even_more_recipes.supply.control.RulesBlockEntity;
import com.more_recipes.even_more_recipes.supply.control.SchedulerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class OrderBoardBlockEntity extends SchedulerBlockEntity implements BoardPress {

    public OrderBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public RulesBlockEntity board() {
        return this;
    }

    @Override
    public int maxRows() {
        return BoardPress.spec(getBlockState()).rows();
    }

    @Override
    public void screenData(CompoundTag data) {
        super.screenData(data);
        boardData(data);
    }

    @Override
    public void press(ServerPlayer player, int action, int value, String text) {
        BoardPress.super.press(player, action, value, text);
    }
}
