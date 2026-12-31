package com.more_recipes.even_more_recipes.network.port;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceBlockEntity;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.RequestPromise;
import com.simibubi.create.content.logistics.packagerLink.RequestPromiseQueue;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.InvManipulationBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Production Port: a packager that runs the machine it faces as a make-to-stock station on a logistics network.
 * <ul>
 * <li>The filter slot names the product. The port finds the machine's recipes for it ({@link ProductionRecipes});
 * the Recipe value picks one when several match.</li>
 * <li>Every {@link #REQUEST_INTERVAL} ticks it orders that recipe's item ingredients from its network (the item is
 * tuned like a Factory Gauge) so the machine holds or has on the way {@code Batches} crafts' worth. Packages go to
 * the address of the Frogport on top, which pushes them down into the port: Create's unpacking fills the machine.
 * Orders in transit are tracked in {@link #promises}, cleared as their items are unpacked (or after
 * {@link #PROMISE_EXPIRY}).</li>
 * <li>Its target inventory only shows the recipe's outputs ({@link OutputOnlyHandler}), so it only ever packs
 * results, which it does on its own as soon as there are any, addressed by a sign like a Packager's.</li>
 * </ul>
 * It extends the Compressed Packager, so every widened Packager check applies and a Packager Drive speeds it up.
 */
public class ProductionPortBlockEntity extends CompressedPackagerBlockEntity implements IHaveGoggleInformation {

    public static final int REQUEST_INTERVAL = 40;
    public static final int SEND_INTERVAL = 10;
    public static final int PROMISE_EXPIRY = 20 * 60 * 5;
    public static final int MAX_BATCHES = 16;
    /** An output package waiting this long for the Frogport counts as blocked (Andon Tower, meters). */
    public static final int BLOCKED_AFTER = 200;
    /** Status time is kept as a decaying window: counters are halved once they add up to this many ticks. */
    private static final long WINDOW = 24000;

    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private FilteringBehaviour product;
    private ScrollValueBehaviour batches;
    private ScrollValueBehaviour recipeChoice;

    protected UUID network;
    protected RequestPromiseQueue promises;
    private List<ProductionRecipes.Candidate> candidates;
    private int timer;
    private Status status;
    protected ItemStack missing;
    /** Ticks spent in each status (a decaying window), updated when the status changes: events, never scans. */
    private final long[] dwell = new long[Status.values().length];
    private long statusSince = -1;
    private int cycles;
    private long heldSince = -1;
    private int promisedTotal;
    /** Set by a Dispatch Core: crafts to keep stocked, valid until {@link #dispatchUntil}. Not managed when expired. */
    private int dispatchDemand;
    private long dispatchUntil = -1;
    /** Items sent per send, with the game time: the last minute's are kept for the Network Monitor. */
    private final java.util.ArrayDeque<long[]> sent = new java.util.ArrayDeque<>();

    public enum Status { NO_MACHINE, NO_PRODUCT, NO_RECIPE, NO_FROGPORT, MISSING, STOCKED, REQUESTED, PAUSED, OUTPUT_ONLY }

    /** How long a Dispatch Core's say over this port lasts without being renewed (the core renews every 100 ticks). */
    public static final int DISPATCH_HOLD = 250;

    public ProductionPortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        network = UUID.randomUUID();
        promises = new RequestPromiseQueue(this::setChanged);
        candidates = List.of();
        status = Status.NO_PRODUCT;
        missing = ItemStack.EMPTY;
    }

    public static <T extends ProductionPortBlockEntity> void registerPortCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inventory);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        int index = behaviours.indexOf(targetInventory);
        targetInventory = new MachineInventory(this);
        behaviours.set(index, targetInventory);

        behaviours.add(product = new FilteringBehaviour(this, new FrontSlot(8, 11.5f, 0.5f))
            .withCallback(stack -> refreshCandidates()));
        product.setLabel(Component.translatable("createevenmorerecipes.production_port.product"));

        behaviours.add(batches = new ScrollValueBehaviour(
            Component.translatable("createevenmorerecipes.production_port.batches"), this, new FrontSlot(4, 4, 0.4f))
            .between(1, maxBatches()));
        batches.setValue(2);

        behaviours.add(recipeChoice = new ScrollValueBehaviour(
            Component.translatable("createevenmorerecipes.production_port.recipe"), this, new FrontSlot(12, 4, 0.4f))
            .between(1, MAX_BATCHES)
            .withFormatter(value -> candidates.isEmpty() ? "-" : String.valueOf(1 + (value - 1) % candidates.size())));
        recipeChoice.setValue(1);
    }

    /** Ticks between two orders of ingredients (a Compressed Line Feeder is faster). */
    protected int requestInterval() {
        return REQUEST_INTERVAL;
    }

    /** The most crafts' worth {@code Batches} can be set to (read while the behaviours are built: a constant). */
    protected int maxBatches() {
        return MAX_BATCHES;
    }

    /** Whether the port also reads Frame controllers and Grand Multiblock hatches (the Line Feeder). */
    protected boolean extendedResolve() {
        return false;
    }

    protected ProductionRecipes.Resolved resolved() {
        return ProductionRecipes.resolve(level, machinePos(), extendedResolve());
    }

    /** What the port packs from the machine: by default the recipe's outputs only. */
    protected IItemHandler outputsView(IItemHandler machine) {
        return new OutputOnlyHandler(machine, this::isOutput);
    }

    // --- the machine and its recipe ---

    public BlockPos machinePos() {
        Direction facing = getBlockState().getOptionalValue(PackagerBlock.FACING).orElse(Direction.UP);
        return worldPosition.relative(facing.getOpposite());
    }

    @Nullable
    public ProductionRecipes.Candidate recipe() {
        if (candidates.isEmpty())
            return null;
        return candidates.get((Math.max(1, recipeChoice.getValue()) - 1) % candidates.size());
    }

    public ItemStack product() {
        return product.getFilter();
    }

    public UUID network() {
        return network;
    }

    public void tune(UUID network) {
        this.network = network;
        promises = new RequestPromiseQueue(this::setChanged);
        notifyUpdate();
    }

    /** The product filter (exposed for tests and a future Dispatch Core). */
    public FilteringBehaviour productFilter() {
        return product;
    }

    public Status status() {
        return status;
    }

    /** Crafts' worth of ingredients this port keeps stocked at most ({@code Batches}). */
    public int batches() {
        return batches.getValue();
    }

    /** Items ordered from the network and not unpacked yet. */
    public int openOrders() {
        int total = 0;
        for (RequestPromise promise : promises.flatten(false))
            total += promise.promisedStack.count;
        return total;
    }

    /**
     * A Dispatch Core's say over this port: for the next {@link #DISPATCH_HOLD} ticks it only keeps
     * {@code min(Batches, crafts)} crafts stocked ({@code 0} pauses ordering; finished items are still sent).
     * A port no core renews returns to its own Batches by itself.
     */
    public void dispatch(int crafts) {
        dispatchDemand = Math.max(0, crafts);
        dispatchUntil = level == null ? -1 : level.getGameTime() + DISPATCH_HOLD;
        setChanged();
    }

    /** Whether a Dispatch Core manages this port right now. */
    public boolean isDispatched() {
        return level != null && level.getGameTime() < dispatchUntil;
    }

    public int dispatchDemand() {
        return dispatchDemand;
    }

    private void refreshCandidates() {
        if (level == null)
            return;
        ProductionRecipes.Resolved resolved = resolved();
        candidates = ProductionRecipes.candidates(level, resolved.types(), resolved.filter(), product.getFilter());
    }

    boolean isOutput(ItemStack stack) {
        ProductionRecipes.Candidate recipe = recipe();
        return recipe != null && !stack.isEmpty() && recipe.isOutput(stack);
    }

    /** The machine's own inventory, inputs included. */
    @Nullable
    protected IItemHandler machine() {
        return ((MachineInventory) targetInventory).machine();
    }

    /** The address ingredients are ordered to: the Frogport on top, which feeds received packages into the port. */
    @Nullable
    public String receiveAddress() {
        if (level != null && level.getBlockEntity(worldPosition.above()) instanceof PackagePortBlockEntity port
            && port.acceptsPackages && port.addressFilter != null && !port.addressFilter.isBlank())
            return port.addressFilter;
        return null;
    }

    // --- ticking ---

    @Override
    public void initialize() {
        super.initialize();
        refreshCandidates();
        if (!level.isClientSide)
            ProductionPorts.add(this);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        ProductionPorts.remove(this);
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        refreshCandidates();
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide)
            return;
        promises.tick();
        timer++;
        if (timer % SEND_INTERVAL == 0)
            sendOutputs();
        if (timer % requestInterval() == 0)
            requestIngredients();
    }

    /** Create's redstone pulse would pack the whole machine; outputs are sent on their own instead. */
    @Override
    public void activate() {}

    protected void sendOutputs() {
        if (heldBox.isEmpty())
            heldSince = -1;
        else if (heldSince < 0)
            heldSince = level.getGameTime();
        if (!heldBox.isEmpty() || animationTicks != 0 || !queuedExitingPackages.isEmpty())
            return;
        IItemHandler outputs = targetInventory.getInventory();
        if (outputs == null || ItemHelper.extract(outputs, s -> true, 1, true).isEmpty())
            return;
        int before = count(outputs);
        updateSignAddress();
        attemptToSend(null);
        IItemHandler after = targetInventory.getInventory();
        int packed = before - (after == null ? 0 : count(after));
        if (packed > 0) {
            sent.addLast(new long[] {level.getGameTime(), packed});
            cycles++;
        }
    }

    private static int count(IItemHandler handler) {
        int total = 0;
        for (int slot = 0; slot < handler.getSlots(); slot++)
            total += handler.getStackInSlot(slot).getCount();
        return total;
    }

    /** Output packages sent since placed: an event counter. */
    public int cycles() {
        return cycles;
    }

    /** An output package has waited for the Frogport for over {@link #BLOCKED_AFTER} ticks. */
    public boolean isOutputBlocked() {
        return level != null && heldSince >= 0 && level.getGameTime() - heldSince > BLOCKED_AFTER;
    }

    /**
     * Share of the time in the decaying window, in percent: {@code [supplied, starved, idle]}. Supplied is Stocked,
     * Requested and Output only; Starved is Missing (waiting for stock); everything else (no machine, no recipe,
     * paused) is idle. 100 / 0 / 0 before any time has been counted.
     */
    public int[] timePercents() {
        long now = level == null ? 0 : level.getGameTime();
        long supplied = 0, starved = 0, idle = 0;
        for (Status each : Status.values()) {
            long ticks = dwell[each.ordinal()] + (each == status && statusSince >= 0 ? Math.max(0, now - statusSince) : 0);
            switch (each) {
                case STOCKED, REQUESTED, OUTPUT_ONLY -> supplied += ticks;
                case MISSING -> starved += ticks;
                default -> idle += ticks;
            }
        }
        long total = supplied + starved + idle;
        if (total <= 0)
            return new int[] {100, 0, 0};
        int s = (int) (supplied * 100 / total), m = (int) (starved * 100 / total);
        return new int[] {s, m, 100 - s - m};
    }

    private void recordStatus(Status old, Status now) {
        long time = level.getGameTime();
        if (statusSince >= 0)
            dwell[old.ordinal()] += Math.max(0, time - statusSince);
        statusSince = time;
        long total = 0;
        for (long ticks : dwell)
            total += ticks;
        if (total > WINDOW)
            for (int i = 0; i < dwell.length; i++)
                dwell[i] /= 2;
    }

    /** Items this port packed and sent in the last minute (server side). */
    public int producedLastMinute() {
        if (level == null)
            return 0;
        long now = level.getGameTime();
        while (!sent.isEmpty() && now - sent.peekFirst()[0] > 1200)
            sent.removeFirst();
        int total = 0;
        for (long[] entry : sent)
            total += (int) entry[1];
        return total;
    }

    /** The ingredient orders on the way to this port. */
    public List<RequestPromise> promises() {
        return promises.flatten(false);
    }

    /** Orders enough of each ingredient that the machine has or awaits {@code Batches} crafts' worth. */
    public void requestIngredients() {
        Status before = status;
        ItemStack missingBefore = missing;
        status = computeRequest();
        if (statusSince < 0)
            statusSince = level.getGameTime();
        else if (before != status)
            recordStatus(before, status);
        if (status != Status.MISSING)
            missing = ItemStack.EMPTY;
        int promised = 0;
        for (RequestPromise promise : promises.flatten(false))
            promised += promise.promisedStack.count;
        if (before != status || !ItemStack.matches(missingBefore, missing) || promised != promisedTotal) {
            promisedTotal = promised;
            sendData();
        }
    }

    protected Status computeRequest() {
        IItemHandler machine = machine();
        ProductionRecipes.Resolved resolved = resolved();
        if (machine == null || resolved.types().isEmpty())
            return Status.NO_MACHINE;
        if (product.getFilter().isEmpty())
            return Status.NO_PRODUCT;
        ProductionRecipes.Candidate recipe = recipe();
        if (recipe == null)
            return Status.NO_RECIPE;
        if (!resolved.takesInput())
            return Status.OUTPUT_ONLY;
        String address = receiveAddress();
        if (address == null)
            return Status.NO_FROGPORT;

        int wanted = batches.getValue();
        if (isDispatched()) {
            wanted = Math.min(wanted, dispatchDemand);
            if (wanted <= 0)
                return Status.PAUSED;
        }
        List<ProductionRecipes.Need> needs = recipe.needs();
        int[] onHand = new int[needs.size()];
        int covered = Integer.MAX_VALUE;
        for (int i = 0; i < needs.size(); i++) {
            ProductionRecipes.Need need = needs.get(i);
            onHand[i] = countIn(machine, need.ingredient()) + promised(need.ingredient());
            covered = Math.min(covered, onHand[i] / need.count());
        }
        if (covered >= wanted)
            return Status.STOCKED;

        InventorySummary stock = com.more_recipes.even_more_recipes.supply.control.Reservations.unreserved(network,
            LogisticsManager.getSummaryOfNetwork(network, true));
        List<BigItemStack> order = new ArrayList<>();
        for (int i = 0; i < needs.size(); i++) {
            ProductionRecipes.Need need = needs.get(i);
            int amount = need.count() * wanted - onHand[i];
            if (amount <= 0)
                continue;
            BigItemStack best = null;
            for (BigItemStack entry : stock.getStacks())
                if (need.ingredient().test(entry.stack) && (best == null || entry.count > best.count))
                    best = entry;
            // Only order whole crafts: an ingredient the network has less than one craft of is left out, and
            // the order waits for it entirely unless the machine already holds a craft's worth.
            if (best == null || best.count < need.count()) {
                if (onHand[i] >= need.count())
                    continue;
                missing = need.ingredient().getItems().length > 0 ? need.ingredient().getItems()[0].copyWithCount(1) : ItemStack.EMPTY;
                return Status.MISSING;
            }
            order.add(new BigItemStack(best.stack.copyWithCount(1), Math.min(amount, best.count)));
        }
        if (order.isEmpty())
            return Status.STOCKED;

        if (!LogisticsManager.broadcastPackageRequest(network, RequestType.RESTOCK, PackageOrderWithCrafts.simple(order),
            targetInventory.getIdentifiedInventory(), address))
            return Status.MISSING;
        for (BigItemStack entry : order)
            promises.add(new RequestPromise(new BigItemStack(entry.stack.copy(), entry.count)));
        return Status.REQUESTED;
    }

    private static int countIn(IItemHandler handler, Ingredient ingredient) {
        int count = 0;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty() && ingredient.test(stack))
                count += stack.getCount();
        }
        return count;
    }

    /** Ordered items of {@code ingredient} not yet unpacked (expired orders are dropped). */
    private int promised(Ingredient ingredient) {
        Set<ItemStack> seen = new HashSet<>();
        int total = 0;
        for (RequestPromise promise : promises.flatten(false)) {
            ItemStack stack = promise.promisedStack.stack;
            if (!ingredient.test(stack) || seen.stream().anyMatch(s -> ItemStack.isSameItemSameComponents(s, stack)))
                continue;
            seen.add(stack);
            total += promises.getTotalPromisedAndRemoveExpired(stack, PROMISE_EXPIRY);
        }
        return total;
    }

    /** Unpacked items settle the orders they were promised for. */
    @Override
    public boolean unwrapBox(ItemStack box, boolean simulate) {
        List<ItemStack> contents = simulate ? List.of() : ItemHelper.getNonEmptyStacks(PackageItem.getContents(box));
        boolean unpacked = super.unwrapBox(box, simulate);
        if (unpacked && !simulate) {
            for (ItemStack stack : contents)
                promises.itemEnteredSystem(stack, stack.getCount());
            requestIngredients();
        }
        return unpacked;
    }

    // --- saving ---

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putUUID("Freq", network);
        tag.putString("Status", status.name());
        if (!missing.isEmpty())
            tag.put("Missing", missing.save(registries));
        tag.putInt("Promised", promisedTotal);
        if (!clientPacket) {
            tag.put("Promises", promises.write(registries));
            tag.putLongArray("Dwell", dwell);
            tag.putInt("Cycles", cycles);
            if (dispatchUntil >= 0) {
                tag.putInt("DispatchDemand", dispatchDemand);
                tag.putLong("DispatchUntil", dispatchUntil);
            }
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.hasUUID("Freq"))
            network = tag.getUUID("Freq");
        try {
            status = Status.valueOf(tag.getString("Status"));
        } catch (IllegalArgumentException e) {
            status = Status.NO_PRODUCT;
        }
        missing = ItemStack.parseOptional(registries, tag.getCompound("Missing"));
        promisedTotal = tag.getInt("Promised");
        if (!clientPacket && tag.contains("Promises"))
            promises = RequestPromiseQueue.read(tag.getCompound("Promises"), registries, this::setChanged);
        if (!clientPacket) {
            long[] saved = tag.getLongArray("Dwell");
            for (int i = 0; i < dwell.length && i < saved.length; i++)
                dwell[i] = saved[i];
            cycles = tag.getInt("Cycles");
            statusSince = -1;
            dispatchDemand = tag.getInt("DispatchDemand");
            dispatchUntil = tag.contains("DispatchUntil") ? tag.getLong("DispatchUntil") : -1;
        }
    }

    // --- goggles ---

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable(getBlockState().getBlock().getDescriptionId())));
        ItemStack target = product.getFilter();
        if (!target.isEmpty())
            tooltip.add(line("product", target.getHoverName().copy().withStyle(ChatFormatting.WHITE)));
        ProductionRecipes.Candidate recipe = recipe();
        if (recipe != null) {
            MutableComponent which = Component.literal(recipe.id().toString()).withStyle(ChatFormatting.WHITE);
            if (candidates.size() > 1)
                which.append(Component.literal(" (" + (candidates.indexOf(recipe) + 1) + "/" + candidates.size() + ")")
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(line("recipe", which));
            tooltip.add(line("batches", Component.literal(String.valueOf(batches.getValue())).withStyle(ChatFormatting.WHITE)));
        }
        String receive = receiveAddress();
        tooltip.add(line("receives", receive == null
            ? Component.translatable("createevenmorerecipes.production_port.no_frogport").withStyle(ChatFormatting.RED)
            : Component.literal(receive).withStyle(ChatFormatting.WHITE)));
        String send = signBasedAddress == null ? "" : signBasedAddress;
        tooltip.add(line("sends", send.isBlank()
            ? Component.translatable("createevenmorerecipes.production_port.no_sign").withStyle(ChatFormatting.GOLD)
            : Component.literal(send).withStyle(ChatFormatting.WHITE)));
        if (promisedTotal > 0)
            tooltip.add(line("in_transit", Component.literal(String.valueOf(promisedTotal)).withStyle(ChatFormatting.WHITE)));
        MutableComponent statusText = Component.translatable("createevenmorerecipes.production_port.status." + status.name().toLowerCase());
        if (status == Status.MISSING && !missing.isEmpty())
            statusText.append(": ").append(missing.getHoverName());
        tooltip.add(Component.literal("    ").append(statusText.withStyle(switch (status) {
            case STOCKED, REQUESTED -> ChatFormatting.GREEN;
            case PAUSED, OUTPUT_ONLY -> ChatFormatting.GRAY;
            case MISSING -> ChatFormatting.GOLD;
            default -> ChatFormatting.RED;
        })));
        return true;
    }

    private static Component line(String key, Component value) {
        return Component.literal("    ").append(Component.translatable("createevenmorerecipes.production_port." + key)
            .withStyle(ChatFormatting.GRAY)).append(" ").append(value);
    }

    // --- behaviours ---

    /** Create's target inventory, narrowed to the recipe's outputs for everything the packager code does with it. */
    private static class MachineInventory extends InvManipulationBehaviour {

        private final ProductionPortBlockEntity port;

        MachineInventory(ProductionPortBlockEntity port) {
            super(port, InterfaceProvider.oppositeOfBlockFacing());
            this.port = port;
            withFilter(be -> be != null && !(be instanceof PortableStorageInterfaceBlockEntity));
        }

        @Nullable
        IItemHandler machine() {
            return super.getInventory();
        }

        @Override
        public IItemHandler getInventory() {
            IItemHandler machine = super.getInventory();
            return machine == null ? null : port.outputsView(machine);
        }
    }

    /** A value box on the port's front (the face away from the machine), at a voxel position on that face. */
    private static class FrontSlot extends ValueBoxTransform.Sided {

        private final float x;
        private final float y;
        private final float scale;

        FrontSlot(float x, float y, float scale) {
            this.x = x;
            this.y = y;
            this.scale = scale;
        }

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(x, y, 15.5);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return state.getOptionalValue(PackagerBlock.FACING).orElse(Direction.UP) == direction;
        }

        @Override
        public float getScale() {
            return scale;
        }
    }
}
