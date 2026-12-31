package com.more_recipes.even_more_recipes.logistics_node;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.more_recipes.even_more_recipes.parallel.routing.RouteMark;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRoutingTable;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRoutingTable.RoutingTableEntry;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Logistics Node and Logistics Filter: both carry an {@link AddressFilter}, a list of package addresses to allow or
 * block.
 * <p>
 * The node is placed on the chain between two Create chain conveyors and limits which packages travel along that link,
 * in two places (both through ChainConveyorBlockEntityMixin):
 * <ul>
 * <li>routing: a conveyor doesn't advertise routes to disallowed frogport addresses across the link
 * ({@link #advertisedTable}), so Create's distance-vector routing finds a way around it;</li>
 * <li>exits: a package only leaves a conveyor onto the link if its own address is allowed ({@link #exitFor}).</li>
 * </ul>
 * Each end of the link stores the node's filter, keyed by its connection offset, and both are kept equal by
 * {@link #setNode}.
 * <p>
 * The filter ({@link LogisticsFilterItem}) is a Create {@code FilterItem}, so it works in every filter slot.
 */
public final class LogisticsNodes {

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CreateEvenMoreRecipes.MODID);
    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AddressFilter>> ADDRESS_FILTER =
        COMPONENTS.registerComponentType("address_filter", b -> b
            .persistent(AddressFilter.CODEC)
            .networkSynchronized(AddressFilter.STREAM_CODEC));

    /** Routed machines' progress on a package (see {@link RouteMark}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<RouteMark>> ROUTE_MARK =
        COMPONENTS.registerComponentType("route_mark", b -> b
            .persistent(RouteMark.CODEC)
            .networkSynchronized(RouteMark.STREAM_CODEC));

    public static final DeferredItem<LogisticsNodeItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "logistics_node", LogisticsNodeItem::new, new Item.Properties().stacksTo(16));

    /** Network tier: a node that also filters by package contents and can add a route cost (see AddressFilter). */
    public static final DeferredItem<LogisticsNodeItem> SMART_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "smart_logistics_node", LogisticsNodeItem::new, new Item.Properties().stacksTo(16));

    /** Logistics II: a node whose link only carries packages while the conveyors at its ends are (or are not) powered. */
    public static final DeferredItem<LogisticsNodeItem> SWITCH_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "switch_logistics_node", LogisticsNodeItem::new, new Item.Properties().stacksTo(16));

    /** Logistics II: a node that spreads packages over the balancer links of its conveyor. */
    public static final DeferredItem<LogisticsNodeItem> BALANCER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "balancer_node", LogisticsNodeItem::new, new Item.Properties().stacksTo(16));

    public static final DeferredItem<LogisticsFilterItem> FILTER = CreateEvenMoreRecipes.ITEMS.registerItem(
        "logistics_filter", LogisticsFilterItem::new, new Item.Properties());

    public static final DeferredHolder<MenuType<?>, MenuType<LogisticsNodeMenu>> MENU =
        MENUS.register("logistics_node", () -> IMenuTypeExtension.create(LogisticsNodeMenu::fromNetwork));

    /** How far (squared) a player may be from the link to use or configure its node. */
    public static final double REACH_SQR = 10 * 10;

    private LogisticsNodes() {}

    /** Called from the mod constructor; also loads this class so the items are added to ITEMS in time. */
    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
        COMPONENTS.register(modEventBus);
        modEventBus.addListener(LogisticsNodePackets::register);
    }

    /** A Logistics Node or Smart Logistics Node item. */
    public static boolean isNode(ItemStack stack) {
        return stack.is(ITEM.get()) || stack.is(SMART_ITEM.get()) || stack.is(SWITCH_ITEM.get()) || stack.is(BALANCER_ITEM.get());
    }

    public static Map<BlockPos, AddressFilter> nodes(ChainConveyorBlockEntity be) {
        return ((NodeHolder) be).createevenmorerecipes$nodes();
    }

    @Nullable
    public static AddressFilter get(ChainConveyorBlockEntity be, BlockPos connection) {
        return nodes(be).get(connection);
    }

    @Nullable
    public static ChainConveyorBlockEntity other(ChainConveyorBlockEntity be, BlockPos connection) {
        Level level = be.getLevel();
        if (level == null)
            return null;
        return level.getBlockEntity(be.getBlockPos().offset(connection)) instanceof ChainConveyorBlockEntity other ? other : null;
    }

    /** Puts (or with null, removes) the node on both ends of the link, syncs them and re-advertises their routes. */
    public static void setNode(ChainConveyorBlockEntity be, BlockPos connection, @Nullable AddressFilter node) {
        apply(be, connection, node);
        ChainConveyorBlockEntity other = other(be, connection);
        if (other != null)
            apply(other, connection.multiply(-1), node);
    }

    private static void apply(ChainConveyorBlockEntity be, BlockPos connection, @Nullable AddressFilter node) {
        if (node == null)
            nodes(be).remove(connection);
        else
            nodes(be).put(connection, node);
        be.routingTable.changed = true;
        be.notifyUpdate();
    }

    /**
     * Replaces Create's {@code routingTable.getExitFor(box)}: the nearest route whose port matches the package, skipping
     * routes over a link whose node doesn't let this package through.
     */
    public static BlockPos exitFor(ChainConveyorBlockEntity be, ChainConveyorRoutingTable table, ItemStack box) {
        BlockPos exit = firstExit(be, table, box);
        if (exit.equals(BlockPos.ZERO))
            return exit;
        AddressFilter node = get(be, exit);
        return node != null && node.isBalancer() ? balance(be, box, exit) : exit;
    }

    /** The nearest route that matches the package over a link that lets it through (open Switch, allowed address). */
    private static BlockPos firstExit(ChainConveyorBlockEntity be, ChainConveyorRoutingTable table, ItemStack box) {
        Map<BlockPos, AddressFilter> nodes = nodes(be);
        if (nodes.isEmpty())
            return table.getExitFor(box);
        String address = PackageItem.getAddress(box);
        for (RoutingTableEntry entry : table.entriesByDistance) {
            if (!PackageItem.matchAddress(address, entry.port()))
                continue;
            AddressFilter node = entry.nextConnection() == null ? null : nodes.get(entry.nextConnection());
            if (node != null && (!node.allowsPackage(box, be.getLevel()) || !linkOpen(be, entry.nextConnection(), node)))
                continue;
            return entry.nextConnection();
        }
        return BlockPos.ZERO;
    }

    // Switch Node

    /** Whether the link carries packages: always, except a Switch Node, which follows redstone at either end. */
    public static boolean linkOpen(ChainConveyorBlockEntity be, BlockPos connection, AddressFilter node) {
        if (!node.isSwitch())
            return true;
        Level level = be.getLevel();
        if (level == null)
            return true;
        boolean powered = level.hasNeighborSignal(be.getBlockPos());
        if (!powered) {
            ChainConveyorBlockEntity other = other(be, connection);
            powered = other != null && level.hasNeighborSignal(other.getBlockPos());
        }
        return powered != node.invert();
    }

    /** Once in a while: a Switch that changed state makes its conveyor advertise again, so routes appear or vanish at once. */
    public static void tickSwitches(ChainConveyorBlockEntity be) {
        Level level = be.getLevel();
        if (level == null || level.isClientSide() || (level.getGameTime() + be.getBlockPos().hashCode()) % 2 != 0)
            return;
        Map<BlockPos, AddressFilter> nodes = nodes(be);
        if (nodes.isEmpty())
            return;
        Map<BlockPos, Boolean> states = ((NodeHolder) be).createevenmorerecipes$switchStates();
        states.keySet().removeIf(connection -> {
            AddressFilter node = nodes.get(connection);
            return node == null || !node.isSwitch();
        });
        for (Map.Entry<BlockPos, AddressFilter> entry : nodes.entrySet()) {
            if (!entry.getValue().isSwitch())
                continue;
            boolean open = linkOpen(be, entry.getKey(), entry.getValue());
            Boolean before = states.put(entry.getKey(), open);
            if (before != null && before != open)
                be.routingTable.changed = true;
        }
    }

    // Balancer Node

    /** Each package's turn among the balancer links of a conveyor, so a looping package keeps its link. */
    private static final Map<ItemStack, Integer> TURNS = new WeakHashMap<>();
    private static final Map<ChainConveyorBlockEntity, Integer> NEXT_TURN = new WeakHashMap<>();

    /**
     * The package's best route leaves over a Balancer link: share the packages out over every balancer link of this
     * conveyor whose far conveyor can send them on (never back), in turns. Create's routing keeps one route per port, so
     * the alternatives are the parallel links themselves.
     */
    private static BlockPos balance(ChainConveyorBlockEntity be, ItemStack box, BlockPos best) {
        if (CargoCrates.isCrate(box))
            return best;
        List<BlockPos> candidates = new ArrayList<>();
        for (Map.Entry<BlockPos, AddressFilter> entry : nodes(be).entrySet()) {
            AddressFilter node = entry.getValue();
            if (!node.isBalancer() || !node.allowsPackage(box, be.getLevel()))
                continue;
            if (entry.getKey().equals(best) || canSendOn(be, entry.getKey(), box))
                candidates.add(entry.getKey());
        }
        if (candidates.size() < 2)
            return best;
        candidates.sort(null);
        Integer turn = TURNS.get(box);
        if (turn == null) {
            turn = NEXT_TURN.merge(be, 1, Integer::sum);
            TURNS.put(box, turn);
        }
        return candidates.get(Math.floorMod(turn, candidates.size()));
    }

    /** Whether the conveyor across {@code connection} has a route for the package that doesn't lead back here. */
    private static boolean canSendOn(ChainConveyorBlockEntity be, BlockPos connection, ItemStack box) {
        ChainConveyorBlockEntity far = other(be, connection);
        if (far == null)
            return false;
        BlockPos exit = firstExit(far, far.routingTable, box);
        return !exit.equals(BlockPos.ZERO) && !exit.equals(connection.multiply(-1));
    }

    /** The routes this conveyor tells its neighbour across {@code connection}: all of them, minus what a node blocks. */
    public static ChainConveyorRoutingTable advertisedTable(ChainConveyorBlockEntity be, ChainConveyorRoutingTable table,
                                                            BlockPos connection) {
        AddressFilter node = get(be, connection);
        if (node == null)
            return table;
        if (!linkOpen(be, connection, node))
            return new ChainConveyorRoutingTable();
        int cost = node.routeCost();
        ChainConveyorRoutingTable filtered = new ChainConveyorRoutingTable();
        for (RoutingTableEntry entry : table.entriesByDistance)
            if (node.allowsPort(entry.port()))
                filtered.entriesByDistance.add(cost == 0 ? entry : new RoutingTableEntry(entry.port(),
                    entry.distance() + cost, entry.nextConnection(), entry.timeout(), entry.endOfRoute()));
        // Costs can reorder routes; Create's table keeps them nearest first.
        if (cost != 0)
            filtered.entriesByDistance.sort(java.util.Comparator.comparingInt(RoutingTableEntry::distance));
        return filtered;
    }

    /** Create is removing the link to {@code target}: drop its node (once, clearing the other end's copy too). */
    public static void onConnectionRemoved(ChainConveyorBlockEntity be, BlockPos target) {
        Level level = be.getLevel();
        if (level == null || level.isClientSide())
            return;
        BlockPos connection = target.subtract(be.getBlockPos());
        AddressFilter node = nodes(be).remove(connection);
        if (node == null)
            return;
        ChainConveyorBlockEntity other = other(be, connection);
        if (other != null)
            nodes(other).remove(connection.multiply(-1));
        Vec3 pos = linkCenter(be.getBlockPos(), connection);
        level.addFreshEntity(new ItemEntity(level, pos.x, pos.y, pos.z, toItem(node)));
    }

    /** The middle of a link, at the height the chain runs. */
    public static Vec3 linkCenter(BlockPos from, BlockPos connection) {
        return Vec3.atBottomCenterOf(from)
            .add(Vec3.atLowerCornerOf(connection).scale(0.5))
            .add(0, 6 / 16f, 0);
    }

    /** Whether the player can reach the link, also when the conveyor is on a Sable sub-level. */
    public static boolean inReach(Player player, BlockPos lift, BlockPos connection) {
        Vec3 eye = SableCompat.toFrameOf(player.level(), lift, player.getEyePosition());
        return distanceToLinkSqr(eye, lift, connection) <= REACH_SQR;
    }

    /** Squared distance from {@code point} to the nearest point of the link's chain. */
    public static double distanceToLinkSqr(Vec3 point, BlockPos from, BlockPos connection) {
        Vec3 start = Vec3.atBottomCenterOf(from).add(0, 6 / 16f, 0);
        Vec3 span = Vec3.atLowerCornerOf(connection);
        double lengthSqr = span.lengthSqr();
        double t = lengthSqr == 0 ? 0 : Math.clamp(point.subtract(start).dot(span) / lengthSqr, 0, 1);
        return point.distanceToSqr(start.add(span.scale(t)));
    }

    /** The node as an item, keeping its settings so placing it again restores them. */
    public static ItemStack toItem(AddressFilter node) {
        ItemStack stack = new ItemStack(switch (node.role()) {
            case SWITCH -> SWITCH_ITEM.get();
            case BALANCER -> BALANCER_ITEM.get();
            default -> node.smart() ? SMART_ITEM.get() : ITEM.get();
        });
        node.applyTo(stack);
        return stack;
    }
}
