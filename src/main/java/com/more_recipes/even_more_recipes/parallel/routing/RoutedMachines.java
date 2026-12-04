package com.more_recipes.even_more_recipes.parallel.routing;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodeMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Opening a Routed machine's route screen, and the checks the menu and packets share. */
public final class RoutedMachines {

    /** How far (squared, from the block centre) a player may be to edit a machine's routes. */
    public static final double REACH_SQR = 8 * 8;

    private RoutedMachines() {}

    /** The routed machine at {@code pos} that {@code player} may edit, or null. */
    @Nullable
    public static RoutedMachine reachable(Player player, BlockPos pos) {
        Level level = player.level();
        if (!level.isLoaded(pos) || player.distanceToSqr(pos.getCenter()) > REACH_SQR)
            return null;
        return level.getBlockEntity(pos) instanceof RoutedMachine machine && machine.isRouted() ? machine : null;
    }

    /**
     * A wrench click on a Routed machine: opens route {@code index} of the machine at {@code machinePos} on the
     * server. Returns PASS if there is no routed machine there (so the wrench does its usual thing).
     */
    public static InteractionResult wrench(UseOnContext context, BlockPos machinePos, int index) {
        Player player = context.getPlayer();
        if (player == null || !(context.getLevel().getBlockEntity(machinePos) instanceof RoutedMachine machine)
            || !machine.isRouted())
            return InteractionResult.PASS;
        if (player instanceof ServerPlayer serverPlayer)
            open(serverPlayer, machinePos, index);
        return InteractionResult.SUCCESS;
    }

    public static void open(ServerPlayer player, BlockPos pos, int index) {
        RoutedMachine machine = reachable(player, pos);
        if (machine == null)
            return;
        if (machine.routeCount() == 0) {
            player.displayClientMessage(Component.translatable("gui.createevenmorerecipes.routed.none"), true);
            return;
        }
        int route = Math.floorMod(index, machine.routeCount());
        Component title = player.level().getBlockState(pos).getBlock().getName();
        LogisticsNodeMenu.MachineRoute data = new LogisticsNodeMenu.MachineRoute(pos, route, machine.routeCount(),
            machine.routesOutput(), machine.routesResult(), machine.routeName(route), machine.route(route));
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new LogisticsNodeMenu(id, inventory, data), title),
            buf -> LogisticsNodeMenu.writeMachineData(buf, data));
    }
}
