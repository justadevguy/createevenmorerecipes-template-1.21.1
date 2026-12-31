package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Cast Iron Frogport Dock: mounts below or beside a Frogport to detect when its inventory is full and emit a
 * backpressure redstone signal, preventing package spillover on busy hubs.
 */
public class CastIronFrogportDockBlock extends Block implements IBE<CastIronFrogportDockBlockEntity> {

    public static final BooleanProperty FULL = BooleanProperty.create("full");

    public CastIronFrogportDockBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FULL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FULL);
    }

    @Override
    public Class<CastIronFrogportDockBlockEntity> getBlockEntityClass() {
        return CastIronFrogportDockBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CastIronFrogportDockBlockEntity> getBlockEntityType() {
        return CasingExpansion.CAST_IRON_FROGPORT_DOCK_BE.get();
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(FULL) ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof CastIronFrogportDockBlockEntity be ? be.fillComparator() : 0;
    }

    /** True when the adjacent block above or beside holds a Frogport whose inventory is full. */
    static int measureAdjacentFill(Level level, BlockPos pos) {
        int worst = 0;
        for (Direction dir : Direction.values()) {
            BlockPos adj = pos.relative(dir);
            BlockEntity be = level.getBlockEntity(adj);
            if (!(be instanceof FrogportBlockEntity))
                continue;
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, adj, dir.getOpposite());
            if (handler == null || handler.getSlots() == 0)
                continue;
            int used = 0;
            for (int i = 0; i < handler.getSlots(); i++)
                if (!handler.getStackInSlot(i).isEmpty())
                    used++;
            worst = Math.max(worst, Math.round(15f * used / handler.getSlots()));
        }
        return worst;
    }
}
