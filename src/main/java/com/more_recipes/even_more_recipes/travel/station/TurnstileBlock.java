package com.more_recipes.even_more_recipes.travel.station;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.Block;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * A barred gate, one and a half blocks high so it cannot be jumped. A punched ticket (used up) or a punched Season Pass
 * opens it for {@value #OPEN_TICKS} ticks; a redstone signal holds it open. A comparator reads 15 while it is open.
 */
public class TurnstileBlock extends HorizontalDirectionalBlock implements IBE<TurnstileBlockEntity> {

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final int OPEN_TICKS = 40;

    public TurnstileBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(TurnstileBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
            .setValue(OPEN, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    private static VoxelShape across(BlockState state, double from, double to, double height) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? Block.box(from, 0, 6, to, height, 10)
            : Block.box(6, 0, from, 10, height, to);
    }

    private static VoxelShape posts(BlockState state, double height) {
        return Shapes.or(across(state, 0, 2, height), across(state, 14, 16, height));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? posts(state, 16) : across(state, 0, 16, 16);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? posts(state, 24) : across(state, 0, 16, 24);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof TicketPunchItem) {
            if (!level.isClientSide)
                withBlockEntityDo(level, pos, gate -> {
                    gate.setText(TicketPunchItem.line(stack));
                    say(player, gate.text().isEmpty() ? "gate_any" : "gate_line", gate.text());
                });
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!(stack.getItem() instanceof PassItem) || state.getValue(OPEN))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, gate -> {
                String line = PassItem.line(stack);
                if (line == null)
                    say(player, "unpunched");
                else if (!gate.text().isEmpty() && !gate.text().equals(line))
                    say(player, "wrong_line", gate.text());
                else {
                    if (stack.is(Stations.PUNCHED_TICKET.get()))
                        stack.consume(1, player);
                    open(level, pos, state);
                }
            });
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && !state.getValue(OPEN))
            say(player, "need_ticket");
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void say(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(Stations.TEXT + key, args).withStyle(ChatFormatting.GOLD), true);
    }

    private void open(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(OPEN, true), 3);
        level.updateNeighbourForOutputSignal(pos, this);
        level.scheduleTick(pos, this, OPEN_TICKS);
        level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.7f, 1.4f);
    }

    private void close(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(OPEN, false), 3);
        level.updateNeighbourForOutputSignal(pos, this);
        level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.7f, 1.4f);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(OPEN) || level.hasNeighborSignal(pos))
            return;
        // Never close on someone walking through.
        if (level.getEntitiesOfClass(LivingEntity.class, new AABB(pos)).isEmpty()) // perf-ok: scheduled block tick, only while open
            close(level, pos, state);
        else
            level.scheduleTick(pos, this, 10);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered && !state.getValue(OPEN))
            open(level, pos, state);
        else if (!powered && state.getValue(OPEN) && !level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, 2);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(OPEN) ? 15 : 0;
    }

    @Override
    public Class<TurnstileBlockEntity> getBlockEntityClass() {
        return TurnstileBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TurnstileBlockEntity> getBlockEntityType() {
        return Stations.TURNSTILE_BE.get();
    }
}
