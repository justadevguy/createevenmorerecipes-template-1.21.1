package com.more_recipes.even_more_recipes.homestead.kinetics;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Links two aligned pulleys up to 24 blocks apart using Frontier rope.
 */
public class RopeDrivePulleyBlock extends HorizontalKineticBlock implements IBE<RopeDrivePulleyBlockEntity> {

    private static final ResourceLocation ROPE_ID = ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "rope");
    private static final String PENDING_KEY = "homestead_pending_pulley";

    public RopeDrivePulleyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        Item ropeItem = BuiltInRegistries.ITEM.get(ROPE_ID);
        if (!stack.is(ropeItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }

        var data = player.getPersistentData();
        if (!data.contains(PENDING_KEY)) {
            data.putLong(PENDING_KEY, pos.asLong());
            player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.pulley.first"), true);
            return ItemInteractionResult.SUCCESS;
        }

        BlockPos first = BlockPos.of(data.getLong(PENDING_KEY));
        data.remove(PENDING_KEY);
        if (first.equals(pos)) {
            return ItemInteractionResult.SUCCESS;
        }

        boolean aligned = (first.getX() == pos.getX() && first.getY() == pos.getY())
            || (first.getY() == pos.getY() && first.getZ() == pos.getZ())
            || (first.getX() == pos.getX() && first.getZ() == pos.getZ());
        int dist = first.distManhattan(pos);
        if (!aligned || dist > 24) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.pulley.invalid"), true);
            return ItemInteractionResult.SUCCESS;
        }

        int cost = Math.max(1, dist / 4);
        if (!player.isCreative() && stack.getCount() < cost) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.pulley.need_rope", cost), true);
            return ItemInteractionResult.SUCCESS;
        }

        if (level.getBlockEntity(first) instanceof RopeDrivePulleyBlockEntity a
            && level.getBlockEntity(pos) instanceof RopeDrivePulleyBlockEntity b) {
            if (!player.isCreative()) {
                stack.shrink(cost);
            }
            a.linkTo(pos);
            b.linkTo(first);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.pulley.linked", dist), true);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Class<RopeDrivePulleyBlockEntity> getBlockEntityClass() {
        return RopeDrivePulleyBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RopeDrivePulleyBlockEntity> getBlockEntityType() {
        return HomesteadKinetics.ROPE_DRIVE_PULLEY_BE.get();
    }
}
