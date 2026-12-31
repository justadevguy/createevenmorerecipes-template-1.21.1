package com.more_recipes.even_more_recipes.supply.contracts;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A dock for four contracts, freight ones included. It works on a 3 x 3 floor of Industrial Iron Blocks. */
public class IntermodalTerminalBlockEntity extends DeliveryDockBlockEntity {
    public static final int SLOTS = 4;
    private long checkedAt = -100;
    private boolean formed;

    public IntermodalTerminalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, SLOTS, true);
        bay.openWhen(this::formed);
    }

    /** Looked up at most once a second. */
    public boolean formed() {
        if (level == null)
            return false;
        long now = level.getGameTime();
        if (now - checkedAt >= 20) {
            checkedAt = now;
            formed = true;
            for (BlockPos floor : BlockPos.betweenClosed(worldPosition.offset(-1, -1, -1), worldPosition.offset(1, -1, 1)))
                formed &= level.getBlockState(floor).is(AllBlocks.INDUSTRIAL_IRON_BLOCK.get());
        }
        return formed;
    }

    @Override
    public List<Component> lines() {
        List<Component> lines = new ArrayList<>();
        if (!formed())
            lines.add(Component.translatable("createevenmorerecipes.contract.terminal_unformed")
                .withStyle(ChatFormatting.RED));
        lines.addAll(super.lines());
        return lines;
    }
}
