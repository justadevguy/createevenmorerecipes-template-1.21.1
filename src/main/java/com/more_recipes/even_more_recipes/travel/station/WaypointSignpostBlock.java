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
import net.minecraft.world.InteractionResult;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import java.util.List;
import java.util.Map;

/**
 * A post with a board. A Name Tag names it; clicking it lists the nearest other named posts of the dimension with their
 * direction and distance. Posts on a Sable sub-level only list posts on the same one.
 */
public class WaypointSignpostBlock extends HorizontalDirectionalBlock implements IBE<SignpostBlockEntity> {

    public static final int LISTED = 6;
    private static final String[] COMPASS = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};
    private static final VoxelShape NORTH_SOUTH = Block.box(1, 0, 6, 15, 16, 10);
    private static final VoxelShape EAST_WEST = Block.box(6, 0, 1, 10, 16, 15);

    public WaypointSignpostBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(WaypointSignpostBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NORTH_SOUTH : EAST_WEST;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (!stack.is(Items.NAME_TAG) || name == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level instanceof ServerLevel server)
            withBlockEntityDo(level, pos, post -> {
                post.setText(name.getString());
                SignpostData.get(server).put(pos, name.getString());
                stack.consume(1, player);
            });
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && player instanceof ServerPlayer viewer)
            read(server, pos, viewer);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void read(ServerLevel level, BlockPos pos, ServerPlayer player) {
        List<Map.Entry<BlockPos, String>> near = SignpostData.get(level).posts().entrySet().stream()
            .filter(entry -> !entry.getKey().equals(pos) && SableCompat.sameFrame(level, pos, entry.getKey()))
            .sorted((a, b) -> Double.compare(a.getKey().distSqr(pos), b.getKey().distSqr(pos)))
            .limit(LISTED)
            .toList();
        if (near.isEmpty()) {
            player.sendSystemMessage(Component.translatable(Stations.TEXT + "no_posts").withStyle(ChatFormatting.GOLD));
            return;
        }
        player.sendSystemMessage(Component.translatable(Stations.TEXT + "posts").withStyle(ChatFormatting.GOLD));
        for (Map.Entry<BlockPos, String> entry : near) {
            int dx = entry.getKey().getX() - pos.getX();
            int dz = entry.getKey().getZ() - pos.getZ();
            int eighth = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dx, -dz)) / 45), 8);
            player.sendSystemMessage(Component.translatable(Stations.TEXT + "post_row", entry.getValue(),
                (int) Math.round(Math.sqrt(entry.getKey().distSqr(pos))),
                Component.translatable(Stations.TEXT + "compass." + COMPASS[eighth])));
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server)
            SignpostData.get(server).remove(pos);
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<SignpostBlockEntity> getBlockEntityClass() {
        return SignpostBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SignpostBlockEntity> getBlockEntityType() {
        return Stations.SIGNPOST_BE.get();
    }
}
