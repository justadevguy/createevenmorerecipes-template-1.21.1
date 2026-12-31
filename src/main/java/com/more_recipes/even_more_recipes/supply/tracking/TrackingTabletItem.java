package com.more_recipes.even_more_recipes.supply.tracking;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Tracking Tablet: use opens the shipment list (the package in the other hand is selected); sneak-use on a packager
 * opens its exit queue.
 */
public class TrackingTabletItem extends Item {

    public TrackingTabletItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            TrackingPackets.sendTracking(server, PackageItem.isPackage(other) ? Tracking.numberOf(other) : 0);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (context.getPlayer() == null || !context.getPlayer().isShiftKeyDown()
            || !(level.getBlockEntity(context.getClickedPos()) instanceof PackagerBlockEntity packager))
            return InteractionResult.PASS;
        if (context.getPlayer() instanceof ServerPlayer server)
            TrackingPackets.sendQueue(server, packager);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
