package com.more_recipes.even_more_recipes.trades.water;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Minecart Station (chat 7, Andesite): beside a rail, it loads a chest or hopper minecart on that rail from the inventory
 * behind it, or unloads the cart into it ({@link #UNLOAD}, toggled with an empty hand). A redstone signal pauses it; a comparator
 * reads how full the cart is. It only looks at the cart every 8 ticks (see {@link MinecartStationBlockEntity}).
 */
public class MinecartStationBlock extends Block implements IBE<MinecartStationBlockEntity> {

    /** The side the rail is on (the inventory is on the opposite side). */
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty UNLOAD = BooleanProperty.create("unload");
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    public MinecartStationBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(UNLOAD, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, UNLOAD);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    /** Faces the rail beside it when there is one, else the way the player looks. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        for (Direction d : Direction.Plane.HORIZONTAL)
            if (context.getLevel().getBlockState(context.getClickedPos().relative(d)).getBlock() instanceof BaseRailBlock) {
                facing = d;
                break;
            }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        boolean unload = !state.getValue(UNLOAD);
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(UNLOAD, unload), 3);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.minecart_station." + (unload ? "unload" : "load")), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MinecartStationBlockEntity be ? be.signal() : 0;
    }

    @Override
    public <S extends BlockEntity> BlockEntityTicker<S> getTicker(Level level, BlockState state, BlockEntityType<S> type) {
        if (level.isClientSide || type != Waterworks.MINECART_STATION_BE.get())
            return null;
        return (l, p, s, be) -> ((MinecartStationBlockEntity) be).tick();
    }

    @Override
    public Class<MinecartStationBlockEntity> getBlockEntityClass() {
        return MinecartStationBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MinecartStationBlockEntity> getBlockEntityType() {
        return Waterworks.MINECART_STATION_BE.get();
    }
}
