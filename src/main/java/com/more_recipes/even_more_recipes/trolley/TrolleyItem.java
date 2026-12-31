package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.ChatFormatting;

/**
 * A trolley: the car that rides an Overhead Rail. It is an item (stack size 1) whose cargo is the vanilla
 * {@code container} data component, so a trolley that is dropped, stored in a Trolley Depot or carried in flight keeps
 * what is in it. {@link #slots} is the number of cargo slots. The static helpers read and fill the cargo.
 */
public class TrolleyItem extends Item {

    private final int slots;
    private final RailTier minTier;
    private final float speedFactor;
    private final Kind kind;

    /** What a trolley variant accepts: anything but Cargo Crates, or packages and Cargo Crates only. */
    public enum Kind {
        GENERAL, PACKAGES
    }

    public TrolleyItem(Properties properties, int slots) {
        this(properties, slots, RailTier.FRONTIER, 1.0f, Kind.GENERAL);
    }

    public TrolleyItem(Properties properties, int slots, RailTier minTier, float speedFactor, Kind kind) {
        super(properties.stacksTo(1));
        this.slots = slots;
        this.minTier = minTier;
        this.speedFactor = speedFactor;
        this.kind = kind;
    }

    public int slots() {
        return slots;
    }

    /** The lowest rail tier this trolley rides (a weaker rail part on the route stops it). */
    public RailTier minTier() {
        return minTier;
    }

    /** Multiplies the rail's speed cap at launch (the Express Trolley). */
    public float speedFactor() {
        return speedFactor;
    }

    public Kind kind() {
        return kind;
    }

    /** Whether {@code stack} may go into this trolley: Cargo Crates only into the crate trolley, which takes packages only. */
    public boolean accepts(ItemStack stack) {
        if (Trains.count(stack) > 0)
            return false;
        if (kind == Kind.PACKAGES)
            return PackageItem.isPackage(stack);
        return !CargoCrates.isCrate(stack);
    }

    /** Cargo slots of this trolley: its kind's slots plus the Trolley Rack's. */
    public static int slotsOf(ItemStack trolley) {
        if (!(trolley.getItem() instanceof TrolleyItem item))
            return 0;
        return item.slots + Trolleys.rackSlots(TrolleyUpgrade.on(trolley, TrolleyUpgrade.Family.RACK));
    }

    /** The speed factor of this trolley: its kind's plus the Trolley Bearing's. */
    public static float speedFactorOf(ItemStack trolley) {
        if (!(trolley.getItem() instanceof TrolleyItem item))
            return 1.0f;
        TrolleyUpgrade bearing = TrolleyUpgrade.on(trolley, TrolleyUpgrade.Family.BEARING);
        float factor = item.speedFactor + (bearing == null ? 0f : bearing.tier() * Trolleys.BEARING_BONUS);
        return factor * (1f - Trains.count(trolley) * Trolleys.WAGON_DRAG);
    }

    public static boolean hasUpgrade(ItemStack trolley, TrolleyUpgrade upgrade) {
        return (trolley.getOrDefault(Trolleys.UPGRADES, 0) & upgrade.bit()) != 0;
    }

    /** A locked trolley (Trolley Lock) is unloaded only at an Addressed Station with a matching address filter. */
    /** The level of the trolley's Priority Tag (0 = none, 1 to {@value PriorityTagItem#MAX}). */
    public static int priorityOf(ItemStack trolley) {
        return trolley.getOrDefault(Trolleys.PRIORITY.get(), 0);
    }

    public static boolean isLocked(ItemStack trolley) {
        return hasUpgrade(trolley, TrolleyUpgrade.LOCK);
    }

    /** Whether {@code stack} may be loaded into this trolley: its kind ({@link #accepts}) and its Cargo Filter upgrade. */
    public static boolean mayCarry(Level level, ItemStack trolley, ItemStack stack) {
        if (!(trolley.getItem() instanceof TrolleyItem item) || !item.accepts(stack))
            return false;
        CargoFilter filter = trolley.get(Trolleys.FILTER);
        return filter == null || filter.test(level, stack);
    }

    /** The trolley's own address: its Address Plate, else its anvil name, else "". */
    private static String ownAddress(ItemStack trolley) {
        String plate = trolley.get(Trolleys.PLATE);
        if (plate != null && !plate.isEmpty())
            return plate;
        return trolley.has(DataComponents.CUSTOM_NAME) ? trolley.getHoverName().getString().trim() : "";
    }

    /** The cargo, one entry per slot (empty stacks for free slots). */
    public static NonNullList<ItemStack> cargo(ItemStack trolley) {
        NonNullList<ItemStack> list = NonNullList.withSize(slotsOf(trolley), ItemStack.EMPTY);
        trolley.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(list);
        return list;
    }

    public static void setCargo(ItemStack trolley, List<ItemStack> cargo) {
        boolean any = cargo.stream().anyMatch(stack -> !stack.isEmpty());
        if (any)
            trolley.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(cargo));
        else
            trolley.remove(DataComponents.CONTAINER);
    }

    /** Whether the trolley carries nothing (a Tanker Trolley: no fluid). */
    public static boolean isEmpty(ItemStack trolley) {
        if (Trains.count(trolley) > 0) // a train is never "an empty trolley"
            return false;
        if (trolley.getItem() instanceof TankerTrolleyItem)
            return TankerTrolleyItem.amount(trolley) == 0;
        return trolley.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyStream().findAny().isEmpty();
    }

    /**
     * Where the trolley is going: its Address Plate, else its name when it was renamed (an anvil), else the address of the first package in its
     * cargo that has one; "" when it has none (it then goes to a plain Unload station).
     */
    public static String address(ItemStack trolley) {
        String named = ownAddress(trolley);
        if (!named.isEmpty())
            return named;
        for (ItemStack stack : cargo(trolley))
            if (PackageItem.isPackage(stack) && !PackageItem.getAddress(stack).isBlank())
                return PackageItem.getAddress(stack);
        for (ItemStack wagon : Trains.wagons(trolley)) {
            String own = address(wagon);
            if (!own.isEmpty())
                return own;
        }
        return "";
    }

    /** The address one cargo stack is going to: a package's own address, else the trolley's. */
    public static String cargoAddress(ItemStack trolley, ItemStack cargo) {
        if (PackageItem.isPackage(cargo)) {
            String own = PackageItem.getAddress(cargo);
            if (!own.isBlank())
                return own;
        }
        return ownAddress(trolley);
    }

    /** Whether no slot has room for more (every slot holds a full stack). */
    public static boolean isFull(ItemStack trolley) {
        if (trolley.getItem() instanceof TankerTrolleyItem)
            return TankerTrolleyItem.amount(trolley) >= TankerTrolleyItem.capacity(trolley);
        for (ItemStack stack : cargo(trolley))
            if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize())
                return false;
        return true;
    }

    /** Items carried (the sum of the stack sizes); a Tanker Trolley: mB of fluid. */
    public static int count(ItemStack trolley) {
        if (trolley.getItem() instanceof TankerTrolleyItem)
            return TankerTrolleyItem.amount(trolley);
        return trolley.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyStream()
            .mapToInt(ItemStack::getCount).sum();
    }

    /** How full the cargo is, 0 to 1: every slot counts its stack against the stack limit, so a half full trolley of 64s and a full one of 32s differ. */
    public static float fill(ItemStack trolley) {
        if (trolley.getItem() instanceof TankerTrolleyItem)
            return (float) TankerTrolleyItem.amount(trolley) / Math.max(1, TankerTrolleyItem.capacity(trolley));
        NonNullList<ItemStack> cargo = cargo(trolley);
        float sum = 0;
        for (ItemStack stack : cargo)
            if (!stack.isEmpty())
                sum += (float) stack.getCount() / stack.getMaxStackSize();
        return cargo.isEmpty() ? 0 : sum / cargo.size();
    }

    /** The comparator strength of {@link #fill}: 0 for an empty trolley, else 1 to 15 (15 only when full). */
    public static int fillSignal(ItemStack trolley) {
        if (isEmpty(trolley))
            return 0;
        return Math.max(1, Math.min(15, (int) Math.floor(fill(trolley) * 15 + 0.5f)));
    }

    /** Puts {@code stack} into the cargo (merging, then free slots); returns what did not fit. With {@code simulate} nothing changes. Ask {@link #mayCarry} first: this does not test the Cargo Filter. */
    public static ItemStack insert(ItemStack trolley, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !(trolley.getItem() instanceof TrolleyItem item) || !item.accepts(stack))
            return stack;
        NonNullList<ItemStack> cargo = cargo(trolley);
        ItemStack rest = merge(cargo, stack);
        if (!simulate)
            setCargo(trolley, cargo);
        return rest;
    }

    /** Puts {@code stack} into a cargo list (merging, then free slots); returns what did not fit. */
    static ItemStack merge(NonNullList<ItemStack> cargo, ItemStack stack) {
        ItemStack rest = stack.copy();
        for (int i = 0; i < cargo.size() && !rest.isEmpty(); i++) {
            ItemStack slot = cargo.get(i);
            if (slot.isEmpty() || !ItemStack.isSameItemSameComponents(slot, rest))
                continue;
            int move = Math.min(rest.getCount(), slot.getMaxStackSize() - slot.getCount());
            if (move > 0) {
                slot.grow(move);
                rest.shrink(move);
            }
        }
        for (int i = 0; i < cargo.size() && !rest.isEmpty(); i++) {
            if (!cargo.get(i).isEmpty())
                continue;
            int move = Math.min(rest.getCount(), rest.getMaxStackSize());
            cargo.set(i, rest.copyWithCount(move));
            rest.shrink(move);
        }
        return rest;
    }

    /** The tooltip line(s) about what the trolley holds: its slots (a Tanker Trolley: its tank). */
    protected void appendCapacity(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("createevenmorerecipes.trolley.slots", slotsOf(stack)).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        List<ItemStack> shown = new ArrayList<>();
        for (ItemStack slot : cargo(stack))
            if (!slot.isEmpty())
                shown.add(slot);
        appendCapacity(stack, tooltip);
        if (Trains.count(stack) > 0) {
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.train.wagons", Trains.count(stack), Trolleys.MAX_WAGONS)
                .withStyle(ChatFormatting.YELLOW));
            for (ItemStack wagon : Trains.wagons(stack))
                tooltip.add(Component.literal("  ").append(wagon.getHoverName()).withStyle(ChatFormatting.DARK_GRAY));
        }
        if (minTier != RailTier.FRONTIER)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.min_tier",
                Component.translatable("createevenmorerecipes.trolley.tier." + minTier.name().toLowerCase(java.util.Locale.ROOT)))
                .withStyle(ChatFormatting.GOLD));
        float factor = speedFactorOf(stack);
        if (factor != 1.0f)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.speed_factor", Math.round(factor * 100))
                .withStyle(ChatFormatting.AQUA));
        net.minecraft.world.item.DyeColor paint = TrolleyPaint.dyeOf(stack);
        if (paint != null)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.painted",
                Component.translatable("color.minecraft." + paint.getName())).withStyle(ChatFormatting.LIGHT_PURPLE));
        for (TrolleyUpgrade upgrade : TrolleyUpgrade.values())
            if (hasUpgrade(stack, upgrade))
                tooltip.add(TrolleyUpgrades.describe(upgrade, stack.getOrDefault(Trolleys.PLATE, ""), stack.get(Trolleys.FILTER))
                    .copy().withStyle(ChatFormatting.GREEN));
        TrolleyCondition.appendTooltip(stack, tooltip);
        RouteData route = Routes.of(stack);
        if (priorityOf(stack) > 0)
            tooltip.add(PriorityTagItem.describe(priorityOf(stack)));
        if (route != null && !route.isEmpty())
            RouteCards.appendRoute(tooltip, route, true);
        if (kind == Kind.PACKAGES)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.packages_only").withStyle(ChatFormatting.GRAY));
        for (int i = 0; i < Math.min(5, shown.size()); i++)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.cargo_line", shown.get(i).getCount(),
                shown.get(i).getHoverName()).withStyle(ChatFormatting.DARK_GRAY));
        if (shown.size() > 5)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.cargo_more", shown.size() - 5)
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
