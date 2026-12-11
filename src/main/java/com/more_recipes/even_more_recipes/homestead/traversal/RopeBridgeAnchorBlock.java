package com.more_recipes.even_more_recipes.homestead.traversal;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Click two aligned anchors within 24 blocks with Frontier rope to span a walkable Rope Bridge.
 */
public class RopeBridgeAnchorBlock extends Block {

    private static final ResourceLocation ROPE_ID = ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "rope");
    private static final String PENDING_KEY = "homestead_bridge_anchor";

    public RopeBridgeAnchorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        Item rope = BuiltInRegistries.ITEM.get(ROPE_ID);
        if (!stack.is(rope)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;

        var data = player.getPersistentData();
        if (!data.contains(PENDING_KEY)) {
            data.putLong(PENDING_KEY, pos.asLong());
            player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.bridge.first"), true);
            return ItemInteractionResult.SUCCESS;
        }

        BlockPos first = BlockPos.of(data.getLong(PENDING_KEY));
        data.remove(PENDING_KEY);
        if (first.equals(pos)) return ItemInteractionResult.SUCCESS;

        boolean aligned = first.getY() == pos.getY() && (first.getX() == pos.getX() || first.getZ() == pos.getZ());
        double dist = Math.sqrt(SableCompat.distanceSqr(level, first, pos));
        if (!aligned || dist > 24.5 || dist < 2.0) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.bridge.invalid"), true);
            return ItemInteractionResult.SUCCESS;
        }

        int span = (int) Math.round(dist) - 1;
        int cost = Math.max(1, span / 2);
        if (!player.isCreative() && stack.getCount() < cost) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.bridge.need_rope", cost), true);
            return ItemInteractionResult.SUCCESS;
        }

        Direction step = Direction.fromDelta(
            Integer.compare(pos.getX(), first.getX()),
            0,
            Integer.compare(pos.getZ(), first.getZ()));
        if (step == null) return ItemInteractionResult.SUCCESS;

        Direction.Axis axis = step.getAxis();
        for (int i = 1; i <= span; i++) {
            BlockPos p = first.relative(step, i);
            if (level.getBlockState(p).canBeReplaced()) {
                level.setBlock(p, HomesteadTraversal.ROPE_BRIDGE.get().defaultBlockState()
                    .setValue(RopeBridgeBlock.AXIS, axis), 3);
            }
        }
        if (!player.isCreative()) stack.shrink(cost);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.bridge.built", span), true);
        return ItemInteractionResult.SUCCESS;
    }
}
