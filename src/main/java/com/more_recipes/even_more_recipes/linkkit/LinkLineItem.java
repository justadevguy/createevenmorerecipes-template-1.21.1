package com.more_recipes.even_more_recipes.linkkit;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** The line of a link: click one end, then the other. Sneak-click an end to take its line off. */
public class LinkLineItem extends Item {

    private record Pending(ResourceKey<Level> dimension, BlockPos pos) {}

    private static final Map<UUID, Pending> PENDING = new ConcurrentHashMap<>();

    public LinkLineItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null || !(level.getBlockState(pos).getBlock() instanceof LinkEndBlock block) || block.line() != this)
            return InteractionResult.PASS;
        if (level.isClientSide || !(level.getBlockEntity(pos) instanceof LinkEndBlockEntity end))
            return InteractionResult.sidedSuccess(level.isClientSide);
        Pending pending = PENDING.remove(player.getUUID());
        if (player.isShiftKeyDown()) {
            end.unlink();
            say(player, "unlinked");
        } else if (end.partner() != null)
            say(player, "already_linked");
        else if (pending == null || !pending.dimension().equals(level.dimension()) || pending.pos().equals(pos) || !level.isLoaded(pending.pos())
            || !(level.getBlockEntity(pending.pos()) instanceof LinkEndBlockEntity first) || first.partner() != null
            || first.getBlockState().getBlock() != block) {
            PENDING.put(player.getUUID(), new Pending(level.dimension(), pos.immutable()));
            say(player, "first");
        } else {
            double distance = Math.sqrt(SableCompat.distanceSqr(level, first.getBlockPos(), pos));
            int needed = block.spec().linesFor(distance);
            ItemStack held = context.getItemInHand();
            if (distance > block.spec().range())
                say(player, "too_far", block.spec().range());
            else if (!player.getAbilities().instabuild && held.getCount() < needed)
                say(player, "need", needed);
            else {
                held.consume(needed, player);
                LinkEndBlockEntity.link(first, end, needed);
                say(player, "linked", needed);
            }
        }
        return InteractionResult.CONSUME;
    }

    private static void say(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(LinkKit.KEY + key, args), true);
    }
}
