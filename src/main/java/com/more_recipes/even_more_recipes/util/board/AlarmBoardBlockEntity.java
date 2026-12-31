package com.more_recipes.even_more_recipes.util.board;

import com.more_recipes.even_more_recipes.supply.control.AlarmPanelBlockEntity;
import com.more_recipes.even_more_recipes.supply.control.RulesBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class AlarmBoardBlockEntity extends AlarmPanelBlockEntity implements BoardPress {

    public AlarmBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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

    /** 15, or with priorities 5, 10 or 15 for the most urgent rule that is off; 0 when all is well. */
    public int signal() {
        if (!BoardPress.spec(getBlockState()).priorities())
            return alarms() > 0 ? 15 : 0;
        int signal = 0;
        for (int i = 0; i < rows.size(); i++)
            if (stateOf(i) != OK)
                signal = Math.max(signal, (rows.get(i).level + 1) * 5);
        return signal;
    }

    @Override
    protected void changed() {
        super.changed();
        if (level != null) {
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    public void screenData(CompoundTag data) {
        super.screenData(data);
        boardData(data);
    }
}
