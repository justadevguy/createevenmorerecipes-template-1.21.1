package com.more_recipes.even_more_recipes.fluids2.cask;

import java.util.function.Supplier;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Large Cask: oak, joins its neighbours into a 3x3x3 (at most) cask with Create's connectivity handler. */
public class LargeCaskBlock extends CaskBlock implements IWrenchable {

    public LargeCaskBlock(Properties properties, Supplier<? extends BlockEntityType<? extends CaskBlockEntity>> type) {
        super(properties, "oak", type);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (oldState.getBlock() == state.getBlock() || isMoving)
            return;
        withBlockEntityDo(level, pos, be -> {
            if (be instanceof LargeCaskBlockEntity large)
                large.updateConnectivity();
        });
    }

    /** Wrenching the top or bottom face splits the cask up again. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (context.getClickedFace().getAxis().isVertical()) {
            BlockEntity be = context.getLevel().getBlockEntity(context.getClickedPos());
            if (be instanceof LargeCaskBlockEntity large) {
                ConnectivityHandler.splitMulti(large);
                large.removeController(true);
            }
        }
        return IWrenchable.super.onWrenched(state, context);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof LargeCaskBlockEntity large))
                return;
            large.destroy();
            level.removeBlockEntity(pos);
            ConnectivityHandler.splitMulti(large);
        }
    }
}
