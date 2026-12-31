package com.more_recipes.even_more_recipes.postal.link;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.postal.PostalGauges;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticsNetwork;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Stock Link Compass: use it on anything on a logistics network (Stock Link, Stock Ticker, gauge, ...) to tune it; then it
 * points at the nearest Stock Link of that network in the same dimension, loaded or not (Create's network keeps every link's
 * position). The needle is the vanilla compass's: the target is stored as an untracked {@link LodestoneTracker}, the client
 * registers the vanilla {@code angle} property for it ({@code PostalClient}). The target is worked out every {@value #UPDATE_TICKS} ticks while held,
 * from the network's link list (no world scan). Positions on a Sable sub-level go through {@link SableCompat#toGlobal}.
 * Use it in the air for the nearest link's label (Link Tag), position and distance.
 */
public class StockLinkCompassItem extends Item {

    public static final int UPDATE_TICKS = 20;
    private static final String KEY = "createevenmorerecipes.postal.compass.";

    public StockLinkCompassItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static @Nullable UUID network(ItemStack stack) {
        return stack.get(PostalGauges.COMPASS_NETWORK.get());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        LogisticallyLinkedBehaviour link = BlockEntityBehaviour.get(level, context.getClickedPos(), LogisticallyLinkedBehaviour.TYPE);
        if (link == null || player == null)
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!Create.LOGISTICS.mayInteract(link.freqId, player)) {
            player.displayClientMessage(Component.translatable(KEY + "protected").withStyle(ChatFormatting.RED), true);
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = context.getItemInHand();
        stack.set(PostalGauges.COMPASS_NETWORK.get(), link.freqId);
        stack.remove(DataComponents.LODESTONE_TRACKER);
        updateTarget(stack, level, player.position());
        player.displayClientMessage(Component.translatable(KEY + "tuned"), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        UUID network = network(stack);
        if (network == null) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.translatable(KEY + "untuned").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide) {
            Nearest nearest = nearest(level, network, player.position());
            if (nearest == null) {
                player.displayClientMessage(Component.translatable(KEY + "none").withStyle(ChatFormatting.RED), true);
            } else {
                String label = level.isLoaded(nearest.pos) ? LinkLabelHolder.labelOf(level.getBlockEntity(nearest.pos)) : null;
                BlockPos at = BlockPos.containing(nearest.global);
                int metres = (int) Math.round(Math.sqrt(nearest.distanceSqr));
                player.displayClientMessage(label == null
                    ? Component.translatable(KEY + "nearest", at.getX(), at.getY(), at.getZ(), metres)
                    : Component.translatable(KEY + "nearest_named", label, at.getX(), at.getY(), at.getZ(), metres), false);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player player))
            return;
        if (!selected && player.getOffhandItem() != stack)
            return;
        if ((level.getGameTime() + entity.getId()) % UPDATE_TICKS != 0)
            return;
        updateTarget(stack, level, player.position());
    }

    /** Points the needle at the nearest link (or lets it spin when there is none); writes only on a change. */
    public static void updateTarget(ItemStack stack, Level level, Vec3 from) {
        UUID network = network(stack);
        if (network == null)
            return;
        Nearest nearest = nearest(level, network, from);
        LodestoneTracker now = stack.get(DataComponents.LODESTONE_TRACKER);
        if (nearest == null) {
            if (now != null)
                stack.remove(DataComponents.LODESTONE_TRACKER);
            return;
        }
        LodestoneTracker target = new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), BlockPos.containing(nearest.global))), false);
        if (!target.equals(now))
            stack.set(DataComponents.LODESTONE_TRACKER, target);
    }

    /** A link position (its own frame), its global point and the squared distance to the searcher. */
    public record Nearest(BlockPos pos, Vec3 global, double distanceSqr) {}

    /** The network's nearest Stock Link in this dimension, or null. */
    public static @Nullable Nearest nearest(Level level, UUID network, Vec3 from) {
        LogisticsNetwork net = Create.LOGISTICS.logisticsNetworks.get(network);
        if (net == null)
            return null;
        Nearest best = null;
        for (GlobalPos link : net.totalLinks) {
            if (!link.dimension().equals(level.dimension()))
                continue;
            Vec3 global = SableCompat.toGlobal(level, link.pos(), Vec3.atCenterOf(link.pos()));
            double d = global.distanceToSqr(from);
            if (best == null || d < best.distanceSqr)
                best = new Nearest(link.pos(), global, d);
        }
        return best;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable(network(stack) == null ? KEY + "tooltip.untuned" : KEY + "tooltip.tuned")
            .withStyle(ChatFormatting.GRAY));
    }
}
