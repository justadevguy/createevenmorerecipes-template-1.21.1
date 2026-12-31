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
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.travel.BoardingStationBlockEntity;

/**
 * A horn that tells everyone within {@value #RANGE} blocks an arrival: on a redstone pulse, or when a trolley or rider
 * arrives at a rail part beside it. A Name Tag gives it its own message; otherwise it names the Boarding Station beside it.
 */
public class StationAnnouncerBlock extends HorizontalDirectionalBlock implements IBE<AnnouncerBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final int RANGE = 16;
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 14, 13);

    public StationAnnouncerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(StationAnnouncerBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
            .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (!stack.is(Items.NAME_TAG) || name == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, horn -> {
                horn.setText(name.getString());
                stack.consume(1, player);
            });
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED))
            return;
        level.setBlock(pos, state.setValue(POWERED, powered), 2);
        if (powered)
            announce((ServerLevel) level, pos);
    }

    /** Announces from every Station Announcer beside {@code pos}, where something just arrived. */
    public static void ringAround(Level level, BlockPos pos) {
        if (level instanceof ServerLevel server)
            for (Direction dir : Direction.values()) {
                BlockPos next = pos.relative(dir);
                if (server.getBlockState(next).getBlock() instanceof StationAnnouncerBlock horn)
                    horn.announce(server, next);
            }
    }

    private void announce(ServerLevel level, BlockPos pos) {
        Component message = message(level, pos).copy().withStyle(ChatFormatting.GOLD);
        Vec3 centre = Vec3.atCenterOf(pos);
        for (ServerPlayer player : level.players())
            if (SableCompat.distanceSqr(level, centre, player.position()) <= RANGE * RANGE)
                player.displayClientMessage(message, true);
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 2.0f, 0.8f);
    }

    private static Component message(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof AnnouncerBlockEntity horn && !horn.text().isEmpty())
            return Component.literal(horn.text());
        for (Direction dir : Direction.values())
            if (level.getBlockEntity(pos.relative(dir)) instanceof BoardingStationBlockEntity station)
                return Component.translatable(Stations.TEXT + "arriving_at", station.stationName());
        return Component.translatable(Stations.TEXT + "arriving");
    }

    @Override
    public Class<AnnouncerBlockEntity> getBlockEntityClass() {
        return AnnouncerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AnnouncerBlockEntity> getBlockEntityType() {
        return Stations.ANNOUNCER_BE.get();
    }
}
