package com.more_recipes.even_more_recipes.maintenance.tools;

import com.more_recipes.even_more_recipes.lubrication.Lubrications;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Maintenance Tablet: right-click a machine or shaft to list every buffable block of its kinetic network within
 * {@value TabletScan#RANGE} blocks with each channel's time left; anything under a minute is flagged and outlined.
 */
public class MaintenanceTabletItem extends Item implements MachineTool {

    public MaintenanceTabletItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return context.getPlayer() == null ? InteractionResult.PASS
            : useOnMachine(context.getLevel(), context.getClickedPos(), context.getItemInHand(), context.getPlayer());
    }

    @Override
    public InteractionResult useOnMachine(Level level, BlockPos pos, ItemStack stack, Player player) {
        BlockEntity be = Lubrications.resolve(level.getBlockEntity(pos));
        if (be == null)
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        TabletScan scan = TabletScan.scan(be);
        if (scan == null) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.maintenance.tablet.nothing")
                .withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        if (player instanceof ServerPlayer serverPlayer)
            PacketDistributor.sendToPlayer(serverPlayer, scan);
        return InteractionResult.CONSUME;
    }
}
