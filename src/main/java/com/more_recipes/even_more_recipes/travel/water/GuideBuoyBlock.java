package com.more_recipes.even_more_recipes.travel.water;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A float on the water. Click one buoy and then the next to chain them; boats follow the chain. */
public class GuideBuoyBlock extends Block implements IBE<GuideBuoyBlockEntity> {

    public static final int MAX_LINK = 32;
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 12, 11);
    private static final String PICKED = "cemr_buoy";

    public GuideBuoyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getFluidState(pos.below()).getType() == Fluids.WATER;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
        BlockPos pos, BlockPos neighborPos) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
        BlockHitResult hit) {
        if (level.isClientSide || !(level.getBlockEntity(pos) instanceof GuideBuoyBlockEntity buoy))
            return InteractionResult.sidedSuccess(level.isClientSide);
        var data = player.getPersistentData();
        if (player.isShiftKeyDown()) {
            buoy.link(null);
            data.remove(PICKED);
            message(player, "buoy_cleared");
            return InteractionResult.SUCCESS;
        }
        BlockPos picked = data.contains(PICKED) ? BlockPos.of(data.getLong(PICKED)) : null;
        if (picked == null || picked.equals(pos) || !(level.getBlockEntity(picked) instanceof GuideBuoyBlockEntity first)) {
            data.putLong(PICKED, pos.asLong());
            message(player, "buoy_picked");
        } else if (!picked.closerThan(pos, MAX_LINK + 0.5) || !SableCompat.sameFrame(level, picked, pos)) {
            data.remove(PICKED);
            message(player, "buoy_too_far");
        } else {
            first.link(pos);
            // The buoy just clicked starts the next link, so a chain is one click per buoy.
            data.putLong(PICKED, pos.asLong());
            message(player, "buoy_linked");
        }
        return InteractionResult.SUCCESS;
    }

    private static void message(Player player, String key) {
        player.displayClientMessage(Component.translatable(Waterways.TEXT + key), true);
    }

    @Override
    public Class<GuideBuoyBlockEntity> getBlockEntityClass() {
        return GuideBuoyBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GuideBuoyBlockEntity> getBlockEntityType() {
        return Waterways.BUOY_BE.get();
    }
}
