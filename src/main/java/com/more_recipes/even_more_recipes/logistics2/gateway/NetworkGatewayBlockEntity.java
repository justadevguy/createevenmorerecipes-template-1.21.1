package com.more_recipes.even_more_recipes.logistics2.gateway;

import com.more_recipes.even_more_recipes.supply.FluidStockLinkBlockEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.logistics2.inline.TaggedFilteringBehaviour;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.api.packager.InventoryIdentifier;
import com.simibubi.create.content.logistics.filter.PackageFilterItem;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Network Gateway: shares a whitelist of items between two Stock Link networks, its <b>home</b> network (the one
 * the item was tuned to when placed) and a <b>remote</b> one (set by clicking it with an item tuned to that network).
 * <ul>
 * <li>Each side face has a filter (any Create filter or an item): the one on the home face says what the home network
 * may take from the remote one, the one on the remote face the other way round. An empty slot shares nothing that way,
 * so one filter makes a one-way gateway.</li>
 * <li>The value on top caps the items per minute each way (a bucket that refills over the minute).</li>
 * <li>Redstone closes it.</li>
 * </ul>
 * How: every {@value #REFRESH} ticks it puts one {@link GatewayLink} per link of the other network into the network's
 * link cache (Create keeps a link 400 ticks after its last refresh). Stock Tickers, Order Slips, Production Ports and the
 * Dispatch Core of either network then see and order the shared items; the other network's Packagers pack them, to the
 * address of the order, so the packages still have to travel there (chain, train, tubes, cannon).
 */
public class NetworkGatewayBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** Ticks between two refreshes of the stand-in links and the budgets. */
    public static final int REFRESH = 10;
    /** Items per minute the throughput value steps through; 0 means no cap. */
    public static final int[] STEPS = { 16, 32, 64, 128, 256, 512, 1024, 2048, 4096, 8192, 0 };
    private static final int DEFAULT_STEP = 6; // 512

    private static final BehaviourType<TaggedFilteringBehaviour> INTO_HOME = new BehaviourType<>("gateway_into_home");
    private static final BehaviourType<TaggedFilteringBehaviour> INTO_REMOTE = new BehaviourType<>("gateway_into_remote");

    private UUID home;
    @Nullable
    private UUID remote;
    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private TaggedFilteringBehaviour intoHome;
    private TaggedFilteringBehaviour intoRemote;
    private ScrollValueBehaviour throughput;

    private final Map<Integer, GatewayLink> homeLinks = new HashMap<>();
    private final Map<Integer, GatewayLink> remoteLinks = new HashMap<>();
    private double budgetHome = -1;
    private double budgetRemote = -1;
    private long movedHome;
    private long movedRemote;
    /** Items moved in the running minute and in the last full minute, each way. */
    private int minuteHome, minuteRemote, lastMinuteHome, lastMinuteRemote;
    private int minuteTicks;
    private boolean powered;
    /** Synced for goggles: stand-ins in each network. */
    private int sharedIntoHome, sharedIntoRemote;

    public NetworkGatewayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        home = UUID.randomUUID();
        setLazyTickRate(REFRESH);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        intoHome = filter(INTO_HOME, "IntoHome", true);
        intoRemote = filter(INTO_REMOTE, "IntoRemote", false);
        behaviours.add(intoHome);
        behaviours.add(intoRemote);

        throughput = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.network_gateway.throughput"), this,
            new CenteredSideValueBoxTransform((state, face) -> face == Direction.UP)) {
            { value = DEFAULT_STEP + 1; }
        };
        throughput.between(1, STEPS.length);
        throughput.withFormatter(step -> {
            int cap = STEPS[Math.clamp(step, 1, STEPS.length) - 1];
            return cap == 0 ? "∞" : String.valueOf(cap);
        });
        throughput.withCallback(value -> {
            budgetHome = Math.min(budgetHome, capOrMax());
            budgetRemote = Math.min(budgetRemote, capOrMax());
        });
        behaviours.add(throughput);
    }

    private TaggedFilteringBehaviour filter(BehaviourType<TaggedFilteringBehaviour> type, String key, boolean homeSide) {
        TaggedFilteringBehaviour f = new TaggedFilteringBehaviour(this,
            new CenteredSideValueBoxTransform((state, face) -> face == NetworkGatewayBlock.side(state, homeSide)), type, key);
        // Any Create filter or item, never a Package Filter (that is an address, not a list of items) nor a tuned
        // linked item (clicking with one sets the remote network, see NetworkGatewayBlock.useItemOn).
        f.withPredicate(stack -> !(stack.getItem() instanceof PackageFilterItem)
            && !(stack.getItem() instanceof LogisticallyLinkedBlockItem && LogisticallyLinkedBlockItem.isTuned(stack)));
        f.setLabel(Component.translatable(homeSide ? "createevenmorerecipes.network_gateway.into_home"
            : "createevenmorerecipes.network_gateway.into_remote"));
        f.withCallback(stack -> refreshSoon());
        return f;
    }

    // ---- State --------------------------------------------------------------------------------------------------

    public UUID home() {
        return home;
    }

    @Nullable
    public UUID remote() {
        return remote;
    }

    /** Linked to two different networks and not closed by redstone. */
    public boolean isOpen() {
        return remote != null && !remote.equals(home) && !powered && !isRemoved();
    }

    public void setHome(UUID network) {
        clearLinks();
        home = network;
        refreshSoon();
        notifyUpdate();
    }

    public void setRemote(@Nullable UUID network) {
        clearLinks();
        remote = network;
        refreshSoon();
        notifyUpdate();
    }

    public long moved(boolean intoHomeSide) {
        return intoHomeSide ? movedHome : movedRemote;
    }

    public int lastMinute(boolean intoHomeSide) {
        return intoHomeSide ? Math.max(lastMinuteHome, minuteHome) : Math.max(lastMinuteRemote, minuteRemote);
    }

    /** Items per minute each way, 0 for no cap. */
    public int cap() {
        return throughput == null ? STEPS[DEFAULT_STEP] : STEPS[Math.clamp(throughput.getValue(), 1, STEPS.length) - 1];
    }

    private double capOrMax() {
        int cap = cap();
        return cap == 0 ? Integer.MAX_VALUE : cap;
    }

    // ---- Called by the stand-in links ---------------------------------------------------------------------------

    boolean allows(boolean intoHomeSide, ItemStack stack) {
        TaggedFilteringBehaviour f = intoHomeSide ? intoHome : intoRemote;
        return f != null && f.isSet() && f.test(stack);
    }

    int budget(boolean intoHomeSide) {
        if (cap() == 0)
            return Integer.MAX_VALUE;
        double b = intoHomeSide ? budgetHome : budgetRemote;
        return b < 0 ? cap() : (int) Math.floor(b);
    }

    void spend(boolean intoHomeSide, int count) {
        if (count <= 0)
            return;
        double start = budget(intoHomeSide);
        if (intoHomeSide) {
            budgetHome = Math.max(0, start - count);
            movedHome += count;
            minuteHome += count;
        } else {
            budgetRemote = Math.max(0, start - count);
            movedRemote += count;
            minuteRemote += count;
        }
        setChanged();
    }

    /** Comparator: how much of the throughput the busier way used (0 idle, 15 at the cap or with no budget left). */
    int comparatorOutput() {
        if (!isOpen())
            return 0;
        int cap = cap();
        if (cap == 0)
            return Math.min(15, Math.max(lastMinute(true), lastMinute(false)) > 0 ? 1 : 0);
        double used = Math.max(1 - budget(true) / (double) cap, 1 - budget(false) / (double) cap);
        return (int) Math.round(Math.clamp(used, 0, 1) * 15);
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    private void refreshSoon() {
        if (level != null && !level.isClientSide)
            refresh();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        double refill = capOrMax() * REFRESH / 1200.0;
        budgetHome = budgetHome < 0 ? capOrMax() : Math.min(capOrMax(), budgetHome + refill);
        budgetRemote = budgetRemote < 0 ? capOrMax() : Math.min(capOrMax(), budgetRemote + refill);
        minuteTicks += REFRESH;
        if (minuteTicks >= 1200) {
            minuteTicks = 0;
            lastMinuteHome = minuteHome;
            lastMinuteRemote = minuteRemote;
            minuteHome = minuteRemote = 0;
        }
        refresh();
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    void neighbourChanged() {
        boolean now = level.hasNeighborSignal(worldPosition);
        if (now == powered)
            return;
        powered = now;
        refresh();
        notifyUpdate();
    }

    private void refresh() {
        boolean open = isOpen();
        int intoHomeCount = sync(homeLinks, remote, home, open && intoHome != null && intoHome.isSet(), true);
        int intoRemoteCount = sync(remoteLinks, home, remote, open && intoRemote != null && intoRemote.isSet(), false);
        BlockState state = getBlockState();
        if (state.hasProperty(NetworkGatewayBlock.ACTIVE) && state.getValue(NetworkGatewayBlock.ACTIVE) != open)
            level.setBlock(worldPosition, state.setValue(NetworkGatewayBlock.ACTIVE, open), 3);
        if (intoHomeCount != sharedIntoHome || intoRemoteCount != sharedIntoRemote) {
            sharedIntoHome = intoHomeCount;
            sharedIntoRemote = intoRemoteCount;
            sendData();
        }
    }

    /**
     * Keeps one stand-in in {@code into} for every link of {@code from} (one per inventory, never another gateway's
     * stand-in), refreshes them in Create's cache and drops the others. Returns how many there are.
     */
    private int sync(Map<Integer, GatewayLink> links, @Nullable UUID from, @Nullable UUID into, boolean enabled,
                     boolean intoHomeSide) {
        if (!enabled || from == null || into == null) {
            clear(links);
            return 0;
        }
        Set<Integer> seen = new HashSet<>();
        Set<InventoryIdentifier> inventories = new HashSet<>();
        for (LogisticallyLinkedBehaviour link : LogisticallyLinkedBehaviour.getAllPresent(from, false)) {
            if (link instanceof GatewayLink)
                continue;
            InventoryIdentifier inventory = inventoryOf(link);
            if (inventory != null && !inventories.add(inventory))
                continue;
            seen.add(link.linkId);
            GatewayLink standIn = links.get(link.linkId);
            if (standIn == null) {
                standIn = new GatewayLink(this, into, link, intoHomeSide);
                links.put(link.linkId, standIn);
            } else {
                standIn.retarget(link);
            }
            LogisticallyLinkedBehaviour.keepAlive(standIn);
        }
        for (Iterator<Map.Entry<Integer, GatewayLink>> it = links.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Integer, GatewayLink> entry = it.next();
            if (!seen.contains(entry.getKey())) {
                LogisticallyLinkedBehaviour.remove(entry.getValue());
                it.remove();
            }
        }
        return links.size();
    }

    /** As Create's {@code LogisticsManager.getInventoryIdentifierFromLink} (private there). */
    @Nullable
    private static InventoryIdentifier inventoryOf(LogisticallyLinkedBehaviour link) {
        if (!(link.blockEntity instanceof PackagerLinkBlockEntity plbe) || plbe instanceof FluidStockLinkBlockEntity)
            return null;
        PackagerBlockEntity packager = plbe.getPackager();
        if (packager == null || !packager.targetInventory.hasInventory())
            return null;
        IdentifiedInventory inventory = packager.targetInventory.getIdentifiedInventory();
        return inventory == null ? null : inventory.identifier();
    }

    private static void clear(Map<Integer, GatewayLink> links) {
        for (GatewayLink link : links.values())
            LogisticallyLinkedBehaviour.remove(link);
        links.clear();
    }

    private void clearLinks() {
        clear(homeLinks);
        clear(remoteLinks);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        clearLinks();
    }

    // ---- Saving and goggles -------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putUUID("Freq", home);
        if (remote != null)
            tag.putUUID("Remote", remote);
        tag.putLong("MovedHome", movedHome);
        tag.putLong("MovedRemote", movedRemote);
        tag.putInt("MinuteHome", lastMinute(true));
        tag.putInt("MinuteRemote", lastMinute(false));
        tag.putBoolean("Powered", powered);
        if (clientPacket) {
            tag.putInt("SharedHome", sharedIntoHome);
            tag.putInt("SharedRemote", sharedIntoRemote);
        } else {
            tag.putDouble("BudgetHome", budgetHome);
            tag.putDouble("BudgetRemote", budgetRemote);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.hasUUID("Freq"))
            home = tag.getUUID("Freq");
        remote = tag.hasUUID("Remote") ? tag.getUUID("Remote") : null;
        movedHome = tag.getLong("MovedHome");
        movedRemote = tag.getLong("MovedRemote");
        lastMinuteHome = tag.getInt("MinuteHome");
        lastMinuteRemote = tag.getInt("MinuteRemote");
        powered = tag.getBoolean("Powered");
        if (clientPacket) {
            sharedIntoHome = tag.getInt("SharedHome");
            sharedIntoRemote = tag.getInt("SharedRemote");
        } else if (tag.contains("BudgetHome")) {
            budgetHome = tag.getDouble("BudgetHome");
            budgetRemote = tag.getDouble("BudgetRemote");
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        String key = "createevenmorerecipes.network_gateway.";
        Component status = remote == null ? Component.translatable(key + "no_remote").withStyle(ChatFormatting.GOLD)
            : remote.equals(home) ? Component.translatable(key + "same_network").withStyle(ChatFormatting.RED)
            : powered ? Component.translatable(key + "closed").withStyle(ChatFormatting.RED)
            : Component.translatable(key + "open").withStyle(ChatFormatting.GREEN);
        tooltip.add(Component.literal("    ").append(status));
        int cap = cap();
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "goggles.cap",
            cap == 0 ? Component.translatable(key + "no_cap") : Component.literal(String.valueOf(cap))))
            .withStyle(ChatFormatting.GRAY));
        way(tooltip, key, true, intoHome != null && intoHome.isSet(), sharedIntoHome);
        way(tooltip, key, false, intoRemote != null && intoRemote.isSet(), sharedIntoRemote);
        return true;
    }

    private void way(List<Component> tooltip, String key, boolean intoHomeSide, boolean set, int shared) {
        tooltip.add(Component.literal("    ").append(Component.translatable(key + (intoHomeSide ? "into_home" : "into_remote")))
            .withStyle(ChatFormatting.AQUA));
        if (!set) {
            tooltip.add(Component.literal("      ").append(Component.translatable(key + "goggles.no_filter"))
                .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        tooltip.add(Component.literal("      ").append(Component.translatable(key + "goggles.way",
            shared, lastMinute(intoHomeSide), moved(intoHomeSide))).withStyle(ChatFormatting.GRAY));
    }
}
