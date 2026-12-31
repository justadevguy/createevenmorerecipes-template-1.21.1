package com.more_recipes.even_more_recipes.util.board;

import com.more_recipes.even_more_recipes.supply.control.ControlPackets;
import com.more_recipes.even_more_recipes.supply.control.RulesBlockEntity;
import com.more_recipes.even_more_recipes.supply.control.SchedulerBlockEntity;
import com.more_recipes.even_more_recipes.util.screen.ScreenHost;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/** What the board screen sends, and the screen host of both kinds of board. */
public interface BoardPress extends ScreenHost {

    int FIRST = 1;
    int SECOND = 2;
    int REMOVE = 3;
    int LEVEL = 4;
    int INTERVAL = 5;
    int ADDRESS = 6;
    int SEND = 7;

    RulesBlockEntity board();

    static BoardSpec spec(BlockState state) {
        return ((BoardBlock) state.getBlock()).spec;
    }

    @Override
    default String screenId() {
        return "board";
    }

    @Override
    default boolean mayUse(Player player) {
        return ControlPackets.mayUse(player, board().network());
    }

    /** The data both kinds share; call after the block entity's own. */
    default void boardData(CompoundTag data) {
        BoardSpec spec = spec(board().getBlockState());
        data.putString("Title", board().getBlockState().getBlock().getDescriptionId());
        data.putBoolean("Orders", spec.orders());
        data.putBoolean("Priorities", spec.priorities());
        data.putInt("MaxRows", spec.rows());
    }

    @Override
    default void press(ServerPlayer player, int action, int value, String text) {
        switch (action) {
            case FIRST -> board().adjust(value & 0xFF, false, value >> 8);
            case SECOND -> board().adjust(value & 0xFF, true, value >> 8);
            case REMOVE -> board().removeRow(value);
            case LEVEL -> {
                if (spec(board().getBlockState()).priorities())
                    board().cycleLevel(value);
            }
            default -> {
                if (board() instanceof SchedulerBlockEntity scheduler) {
                    if (action == INTERVAL)
                        scheduler.setInterval(value);
                    else if (action == ADDRESS)
                        scheduler.setAddress(text.trim());
                    else if (action == SEND)
                        scheduler.send();
                }
            }
        }
    }
}
