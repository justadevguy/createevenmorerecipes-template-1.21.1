package com.more_recipes.even_more_recipes.millworks.kitchen;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/**
 * Block of the Pressure Cooker, the Rendering Vat and the Culinary kitchen stations: a Workshop machine block (shaft from below) with a horizontal
 * {@code facing}; the block against the back (opposite of facing) and the one above are the heat sources.
 */
public class KitchenMachineBlock<BE extends WorkshopMachineBlockEntity<?>> extends WorkshopMachineBlock<BE> {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private final Class<BE> beClass;
    private final Supplier<BlockEntityType<? extends BE>> beType;

    public KitchenMachineBlock(Properties properties, Class<BE> beClass, Supplier<BlockEntityType<? extends BE>> beType) {
        this(properties, beClass, beType, false);
    }

    /** {@code compressed}: a Compressed or Supercompressed twin of a kitchen machine (Culinary chat 5). */
    public KitchenMachineBlock(Properties properties, Class<BE> beClass, Supplier<BlockEntityType<? extends BE>> beType, boolean compressed) {
        super(properties, compressed);
        this.beClass = beClass;
        this.beType = beType;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** The facing of a kitchen machine state, or null for any other block. */
    public static @Nullable Direction facingOf(BlockState state) {
        return state.hasProperty(FACING) ? state.getValue(FACING) : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return beClass;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return beType.get();
    }
}
