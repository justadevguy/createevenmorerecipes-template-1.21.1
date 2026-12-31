package com.more_recipes.even_more_recipes.trolley.kit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.trolley.RailPartBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A piece of rail that does one thing to the trolleys its rule accepts. */
public class RuleControlBlock extends RailPartBlock<RuleControlBlockEntity> {

    public enum Does {
        /** A redstone pulse on every side. */
        PULSE,
        /** Holds the trolley until a redstone signal. */
        HOLD,
        /** Slows it down; a redstone signal switches that off. */
        BRAKE,
        /** Speeds it up to what the rails allow; a redstone signal switches that off. */
        BOOST,
        SCAN
    }

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    private final CargoRule rule;
    private final Does does;
    private final Supplier<? extends BlockEntityType<? extends RuleControlBlockEntity>> type;

    public RuleControlBlock(Properties properties, CargoRule rule, Does does,
                            Supplier<? extends BlockEntityType<? extends RuleControlBlockEntity>> type) {
        super(properties);
        this.rule = rule;
        this.does = does;
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(POWERED, false).setValue(LIT, false));
    }

    public CargoRule rule() {
        return rule;
    }

    public Does does() {
        return does;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
        return withConnections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return does == Does.PULSE;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return does == Does.PULSE && state.getValue(LIT) ? 15 : 0;
    }

    @Override
    public Class<RuleControlBlockEntity> getBlockEntityClass() {
        return RuleControlBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RuleControlBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
