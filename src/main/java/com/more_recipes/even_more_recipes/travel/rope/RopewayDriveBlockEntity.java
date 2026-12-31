package com.more_recipes.even_more_recipes.travel.rope;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Carriers are not entities: car k sits at loop distance phase + k x loop / cars, which server and client both advance.
 * Only a car somebody rides becomes a {@link RopewayCarEntity}.
 */
public class RopewayDriveBlockEntity extends KineticBlockEntity {

    /** Carriers on a normal station; {@link CompressedRopewayDriveBlock} holds more. */
    public static final int MAX_CARS = 16;
    /** A line holds at most one car per this many blocks of loop. */
    public static final int CAR_SPACING = 4;
    private static final double REACH = 5;

    private ItemStack carriers = ItemStack.EMPTY;
    private final ItemStack[] cargo = new ItemStack[CompressedRopewayDriveBlock.MAX_CARS];
    private double phase;
    private RopeLine line;
    /** Bit k set: car k is out with a rider, so it is not drawn here. */
    private int occupied;
    private final Map<Integer, UUID> riding = new HashMap<>();
    private final Map<UUID, BlockPos> waiting = new LinkedHashMap<>();
    private final Map<UUID, double[]> targets = new HashMap<>();

    private final ItemStackHandler inventory = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final IItemHandler exposed = new InsertOnlyItemHandler(inventory);

    public RopewayDriveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        java.util.Arrays.fill(cargo, ItemStack.EMPTY);
        setLazyTickRate(40);
    }

    private boolean compressed() {
        return getBlockState().getBlock() instanceof CompressedRopewayDriveBlock;
    }

    private int maxCars() {
        return compressed() ? CompressedRopewayDriveBlock.MAX_CARS : MAX_CARS;
    }

    public IItemHandler exposed() {
        return exposed;
    }

    public RopeLine line() {
        return line;
    }

    public int cars() {
        return carriers.getCount();
    }

    public ItemStack carriers() {
        return carriers;
    }

    public ItemStack cargo(int car) {
        return cargo[car];
    }

    public boolean occupied(int car) {
        return (occupied & 1 << car) != 0;
    }

    private CarrierTier tier() {
        return carriers.getItem() instanceof CarrierItem item ? item.tier : null;
    }

    /** Blocks per tick the cable moves at; 0 when nothing can run. */
    public float cableSpeed() {
        CarrierTier tier = tier();
        if (tier == null || line == null || tier.steelOnly && !line.allSteel())
            return 0;
        return tier.speed(getSpeed());
    }

    public double carPosition(int car, double partial) {
        return RopeLine.wrap(phase + partial + car * line.loop() / cars(), line.loop());
    }

    @Override
    public void tick() {
        super.tick();
        float speed = cableSpeed();
        if (speed <= 0)
            return;
        double loop = line.loop();
        if (!level.isClientSide) {
            for (int car = 0; car < cars(); car++) {
                double before = carPosition(car, 0);
                if (!occupied(car))
                    board(car, before, speed, loop);
                if (tier().cargo) {
                    if (crosses(before, 0, speed, loop))
                        load(car);
                    else if (crosses(before, line.length(), speed, loop))
                        unload(car);
                }
            }
        }
        phase = RopeLine.wrap(phase + speed, loop);
    }

    private static boolean crosses(double before, double mark, double speed, double loop) {
        return RopeLine.wrap(mark - before, loop) < speed;
    }

    private void board(int car, double before, float speed, double loop) {
        if (waiting.isEmpty())
            return;
        RopewayCarEntity entity = null;
        Iterator<Map.Entry<UUID, BlockPos>> queue = waiting.entrySet().iterator();
        while (queue.hasNext()) {
            Map.Entry<UUID, BlockPos> entry = queue.next();
            double[] target = targets.get(entry.getKey());
            if (!crosses(before, target[0], speed, loop))
                continue;
            Player player = level.getPlayerByUUID(entry.getKey());
            if (player != null && !player.isPassenger() && near(player, entry.getValue())) {
                if (entity == null) {
                    entity = RopewayCarEntity.spawn(level, this, car, line, tier(), target[0], target[1], speed);
                    riding.put(car, entity.getUUID());
                    occupied |= 1 << car;
                }
                // A full car leaves the rest of the queue for the next one.
                if (entity.getPassengers().size() >= tier().seats)
                    break;
                player.startRiding(entity, true);
            }
            targets.remove(entry.getKey());
            queue.remove();
        }
        if (entity != null)
            sendData();
    }

    private boolean near(Player player, BlockPos node) {
        return player.position().distanceTo(SableCompat.toGlobal(level, node, node.getCenter())) <= REACH + 2;
    }

    /** Frees the car a finished ride had taken. */
    void release(int car, UUID entity) {
        if (riding.remove(car, entity)) {
            occupied &= ~(1 << car);
            sendData();
        }
    }

    public void requestBoarding(Player player) {
        requestBoarding(player, line == null ? null : line.nodes().getFirst());
    }

    /** Queues {@code player} for the next car passing the tower at {@code node}. */
    public void requestBoarding(Player player, BlockPos node) {
        CarrierTier tier = tier();
        int index = line == null || node == null ? -1 : line.nodes().indexOf(node);
        String problem = null;
        if (line == null)
            problem = "no_line";
        else if (tier == null)
            problem = "no_cars";
        else if (tier.seats == 0)
            problem = "cargo_only";
        else if (tier.steelOnly && !line.allSteel())
            problem = "needs_steel";
        else if (cableSpeed() <= 0)
            problem = "stopped";
        else if (index < 0 || player.isPassenger())
            return;
        if (problem != null) {
            message(player, problem);
            return;
        }
        boolean out = index == 0;
        if (index > 0 && index < line.nodes().size() - 1) {
            BlockPos next = line.nodes().get(index + 1).subtract(node);
            BlockPos previous = line.nodes().get(index - 1).subtract(node);
            out = player.getLookAngle().dot(BlockPos.ZERO.getCenter().vectorTo(next.getCenter()).normalize())
                >= player.getLookAngle().dot(BlockPos.ZERO.getCenter().vectorTo(previous.getCenter()).normalize());
        }
        double start = out ? line.distance(index) : line.loop() - line.distance(index);
        double end = out ? line.length() : line.loop();
        // Cars set riders down at the next Mid-Station that has no redstone signal.
        for (int i = index + (out ? 1 : -1); i > 0 && i < line.nodes().size() - 1; i += out ? 1 : -1) {
            BlockPos at = line.nodes().get(i);
            if (level.getBlockState(at).getBlock() instanceof RopewayMidStationBlock && !level.hasNeighborSignal(at)) {
                end = out ? line.distance(i) : line.loop() - line.distance(i);
                break;
            }
        }
        waiting.put(player.getUUID(), node);
        targets.put(player.getUUID(), new double[] { RopeLine.wrap(start, line.loop()), end });
        message(player, "waiting");
    }

    void hang(ItemStack stack, Player player) {
        if (!carriers.isEmpty() && !ItemStack.isSameItemSameComponents(carriers, stack)) {
            message(player, "one_type");
            return;
        }
        int limit = line == null ? maxCars() : (int) Math.clamp(line.loop() / CAR_SPACING, 1, maxCars());
        if (cars() >= limit) {
            message(player, "full");
            return;
        }
        carriers = stack.copyWithCount(cars() + 1);
        stack.consume(1, player);
        sendData();
        setChanged();
        player.displayClientMessage(Component.translatable(Ropeways.TEXT + "hung", cars()), true);
    }

    /** Gives the player every carrier, bucket load and queued item. */
    void takeDown(Player player) {
        if (!carriers.isEmpty())
            player.getInventory().placeItemBackInInventory(carriers);
        carriers = ItemStack.EMPTY;
        for (int i = 0; i < cargo.length; i++) {
            if (!cargo[i].isEmpty())
                player.getInventory().placeItemBackInInventory(cargo[i]);
            cargo[i] = ItemStack.EMPTY;
        }
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.extractItem(i, 64, false);
            if (!stack.isEmpty())
                player.getInventory().placeItemBackInInventory(stack);
        }
        sendData();
        setChanged();
    }

    private void load(int car) {
        if (!cargo[car].isEmpty() || level.hasNeighborSignal(worldPosition))
            return;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.extractItem(slot, 64, false);
            if (!stack.isEmpty()) {
                cargo[car] = stack;
                sendData();
                return;
            }
        }
    }

    /** Into any inventory beside the far tower; what does not fit stays in the bucket for another lap. */
    private void unload(int car) {
        if (cargo[car].isEmpty())
            return;
        BlockPos far = line.nodes().getLast();
        ItemStack stack = cargo[car];
        for (Direction side : Direction.values()) {
            BlockPos pos = far.relative(side);
            if (!level.isLoaded(pos))
                continue;
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side.getOpposite());
            if (handler != null)
                stack = ItemHandlerHelper.insertItemStacked(handler, stack, false);
            if (stack.isEmpty())
                break;
        }
        if (stack.getCount() != cargo[car].getCount()) {
            cargo[car] = stack;
            sendData();
            setChanged();
        }
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level.isClientSide)
            return;
        refresh();
        if (level instanceof ServerLevel server)
            riding.entrySet().removeIf(entry -> server.getEntity(entry.getValue()) == null);
        occupied = 0;
        for (int car : riding.keySet())
            occupied |= 1 << car;
        // Resent even when nothing changed, to pull a drifting client back in step.
        sendData();
    }

    /** Rebuilds the line from the tower beside the station and tells each tower who drives it. */
    public void refresh() {
        RopeLine previous = line;
        line = null;
        for (Direction side : Direction.values()) {
            line = RopeLine.find(level, worldPosition.relative(side), previous,
                compressed() ? CompressedRopewayDriveBlock.MAX_SPANS : RopeLine.MAX_SPANS);
            if (line != null)
                break;
        }
        if (line == null) {
            waiting.clear();
            targets.clear();
            return;
        }
        for (BlockPos node : line.nodes())
            if (level.getBlockEntity(node) instanceof SupportTowerBlockEntity tower)
                tower.setDrive(worldPosition);
    }

    private static void message(Player player, String key) {
        player.displayClientMessage(Component.translatable(Ropeways.TEXT + key), true);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(line == null
            ? Component.translatable(Ropeways.TEXT + "no_line")
            : Component.translatable(Ropeways.TEXT + "goggles_line", line.nodes().size(), (int) line.length())));
        tooltip.add(Component.literal("    ").append(carriers.isEmpty()
            ? Component.translatable(Ropeways.TEXT + "no_cars")
            : Component.translatable(Ropeways.TEXT + "goggles_cars", cars(), carriers.getHoverName())));
        CarrierTier tier = tier();
        if (tier != null && tier.steelOnly && line != null && !line.allSteel())
            tooltip.add(Component.literal("    ").append(Component.translatable(Ropeways.TEXT + "needs_steel")));
        return true;
    }

    @Override
    public void destroy() {
        super.destroy();
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), carriers);
        for (ItemStack stack : cargo)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
        for (int i = 0; i < inventory.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                inventory.getStackInSlot(i));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Carriers", carriers.saveOptional(registries));
        ListTag loads = new ListTag();
        for (ItemStack stack : cargo)
            loads.add(stack.saveOptional(registries));
        tag.put("Cargo", loads);
        tag.putDouble("Phase", phase);
        if (line != null) {
            CompoundTag data = new CompoundTag();
            line.write(data);
            tag.put("Line", data);
        }
        if (clientPacket)
            tag.putInt("Occupied", occupied);
        else
            tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        carriers = ItemStack.parseOptional(registries, tag.getCompound("Carriers"));
        ListTag loads = tag.getList("Cargo", Tag.TAG_COMPOUND);
        for (int i = 0; i < cargo.length; i++)
            cargo[i] = ItemStack.parseOptional(registries, loads.getCompound(i));
        phase = tag.getDouble("Phase");
        line = tag.contains("Line") ? RopeLine.read(tag.getCompound("Line")) : null;
        if (clientPacket)
            occupied = tag.getInt("Occupied");
        else
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }
}
