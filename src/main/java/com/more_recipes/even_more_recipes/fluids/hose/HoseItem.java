package com.more_recipes.even_more_recipes.fluids.hose;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * The Hose: click one Hose Reel, then another (within {@value HoseReelBlockEntity#MAX_RANGE} blocks) to link them;
 * 1 hose per {@value HoseReelBlockEntity#BLOCKS_PER_HOSE} blocks of distance, rounded up. Sneak-click a reel to take
 * its hose off (the hoses come back). The first click is remembered per player until the second.
 */
public class HoseItem extends Item {

    private record Pending(ResourceKey<Level> dimension, BlockPos pos) {}

    private static final Map<UUID, Pending> PENDING = new ConcurrentHashMap<>();

    public HoseItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null || !(level.getBlockState(pos).getBlock() instanceof HoseReelBlock))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof HoseReelBlockEntity reel))
            return InteractionResult.PASS;

        if (player.isShiftKeyDown()) {
            PENDING.remove(player.getUUID());
            reel.unlink(true);
            message(player, "unlinked");
            return InteractionResult.CONSUME;
        }
        if (reel.isLinked()) {
            message(player, "already_linked");
            return InteractionResult.CONSUME;
        }
        Pending pending = PENDING.get(player.getUUID());
        HoseReelBlockEntity first = pending != null && pending.dimension().equals(level.dimension())
            && !pending.pos().equals(pos) && level.isLoaded(pending.pos())
            && level.getBlockEntity(pending.pos()) instanceof HoseReelBlockEntity other && !other.isLinked() ? other : null;
        if (first == null) {
            PENDING.put(player.getUUID(), new Pending(level.dimension(), pos));
            message(player, "first");
            return InteractionResult.CONSUME;
        }
        double distance = Math.sqrt(first.getBlockPos().distSqr(pos));
        if (distance > HoseReelBlockEntity.MAX_RANGE) {
            message(player, "too_far");
            return InteractionResult.CONSUME;
        }
        int needed = HoseReelBlockEntity.hosesFor(distance);
        ItemStack held = context.getItemInHand();
        if (!player.getAbilities().instabuild && held.getCount() < needed) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.hose_reel.need", needed), true);
            return InteractionResult.CONSUME;
        }
        if (!player.getAbilities().instabuild)
            held.shrink(needed);
        HoseReelBlockEntity.link(first, reel, needed);
        PENDING.remove(player.getUUID());
        player.displayClientMessage(Component.translatable("createevenmorerecipes.hose_reel.linked", needed), true);
        return InteractionResult.CONSUME;
    }

    private static void message(Player player, String key) {
        player.displayClientMessage(Component.translatable("createevenmorerecipes.hose_reel." + key), true);
    }
}
