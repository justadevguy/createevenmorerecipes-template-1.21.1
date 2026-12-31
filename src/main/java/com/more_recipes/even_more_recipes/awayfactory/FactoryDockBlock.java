package com.more_recipes.even_more_recipes.awayfactory;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** An Input or Output Dock: a plate on a storage ({@link #FACING} points at it) that a Factory Ledger reads and pays through. */
public class FactoryDockBlock extends DirectionalBlock implements IBE<FactoryDockBlockEntity>, IWrenchable {

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(1, 1, 0, 15, 15, 5), Direction.NORTH);

    public enum Kind {
        INPUT("factory_input_dock", true, false), OUTPUT("factory_output_dock", false, false),
        FLUID_INPUT("factory_fluid_input_dock", true, true), FLUID_OUTPUT("factory_fluid_output_dock", false, true),
        HARVEST("factory_harvest_dock", false, false);

        public final String id;
        public final boolean input;
        public final boolean fluid;

        Kind(String id, boolean input, boolean fluid) {
            this.id = id;
            this.input = input;
            this.fluid = fluid;
        }
    }

    public final Kind kind;

    public FactoryDockBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return simpleCodec(p -> new FactoryDockBlock(p, kind));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, FactoryDockBlockEntity::unlink);
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<FactoryDockBlockEntity> getBlockEntityClass() {
        return FactoryDockBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FactoryDockBlockEntity> getBlockEntityType() {
        return AwayFactory.dockType(kind);
    }
}
