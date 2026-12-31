package com.more_recipes.even_more_recipes.hardware.upgrade;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The upgrades fitted to one Workshop-base machine: the stored list (NBT {@code Upgrades}, synced to the client), the
 * combined factors and the Loader. A normal machine holds 1 upgrade, a Compressed one 2 of different kinds, plus Tuning Crystals in their own slots (1 / 2). The
 * Loader acts only on the server, every {@value MachineUpgradeItem#PULSE_TICKS} ticks, through
 * {@link BlockCapabilityCache}s on the two neighbours. Nothing here ever adds output: the Loader only moves items.
 */
public final class MachineUpgradeState {

    /** Why an upgrade can't be fitted. */
    public enum Refusal { FULL, DUPLICATE }

    /** {@code stack} is the fitted item as it was held (count 1), so data components (an Ender crystal's binding) survive. */
    private record Entry(MachineUpgradeItem item, Direction face, ItemStack stack) {}

    private final WorkshopMachineBlockEntity<?> machine;
    private final List<Entry> entries = new ArrayList<>(2);
    private float speedFactor = 1;
    private float stressFactor = 1;
    /** Servo Kits: multiplier on the machine's minimum RPM; Governor Kits: speed (RPM) progress is capped at, 0 = none. */
    private float minRpmFactor = 1;
    private float speedCap;
    private float yieldFactor = 1;
    /** Bit {@code 1 << effect.ordinal()} per {@link CrystalEffect} some fitted crystal gives (Prismatic counted); see {@link #recompute}. */
    private int effectMask;
    /** A Seal Kit is fitted (see {@link #recompute}). */
    private boolean sealed;

    // Flywheel (server, saved with the list): momentum left in ticks, ticks of continuous running since the last stop,
    // and the last speed (RPM, absolute value) the machine ran at. Never generates stress or rotation.
    private int flywheelCharge;
    private int flywheelRun;
    private float flywheelSpeed;

    private @Nullable BlockCapabilityCache<IItemHandler, Direction> pushCache;
    private @Nullable BlockCapabilityCache<IItemHandler, Direction> pullCache;
    private @Nullable Direction cachedFace;

    public MachineUpgradeState(WorkshopMachineBlockEntity<?> machine) {
        this.machine = machine;
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    /** Progress multiplier of all fitted upgrades. */
    public float speedFactor() {
        return speedFactor;
    }

    /** Stress multiplier of all fitted upgrades. */
    public float stressFactor() {
        return stressFactor;
    }

    /** Multiplier on the machine's minimum RPM of all fitted Servo Kits (1 = none fitted). */
    public float minRpmFactor() {
        return minRpmFactor;
    }

    /** The speed in RPM a fitted Governor Kit caps progress at, 0 if none. */
    public float speedCap() {
        return speedCap;
    }

    /** Multiplier on the chance of by-products of all fitted upgrades (never used on a recipe that gives metal). */
    public float yieldFactor() {
        return yieldFactor;
    }

    /** Slots for the non-crystal kinds. */
    public int capacity() {
        return machine.isCompressed() ? 2 : 1;
    }

    /** Slots for Tuning Crystals, counted apart from {@link #capacity}. */
    public int crystalCapacity() {
        return machine.isCompressed() ? 2 : 1;
    }

    /**
     * Null if {@code item} can be fitted. Tuning Crystals have their own slots ({@link #crystalCapacity}) and refuse
     * only a second copy of the same crystal; every other kind shares {@link #capacity} with one upgrade per kind.
     */
    public @Nullable Refusal check(MachineUpgradeItem item) {
        boolean crystal = item.kind() == MachineUpgradeItem.Kind.CRYSTAL;
        if (isAttachment(item.kind()))
            return has(item.kind()) ? Refusal.DUPLICATE : null;
        int used = 0;
        for (Entry entry : entries) {
            if ((entry.item.kind() == MachineUpgradeItem.Kind.CRYSTAL) != crystal || isAttachment(entry.item.kind()))
                continue;
            used++;
            if (crystal ? entry.item == item : entry.item.kind() == item.kind())
                return Refusal.DUPLICATE;
        }
        if (used >= (crystal ? crystalCapacity() : capacity()))
            return Refusal.FULL;
        return null;
    }

    /** Sifter attachments sit beside the other upgrades: one of each, on top of the capacity. */
    private static boolean isAttachment(MachineUpgradeItem.Kind kind) {
        return kind == MachineUpgradeItem.Kind.OILER || kind == MachineUpgradeItem.Kind.MENDER;
    }

    public boolean has(MachineUpgradeItem.Kind kind) {
        for (Entry entry : entries)
            if (entry.item.kind() == kind)
                return true;
        return false;
    }

    /**
     * Whether a fitted Tuning Crystal gives {@code effect}. A bit test on a mask rebuilt whenever the list changes
     * ({@link #recompute}), so it is free to call every tick. The Prismatic crystal counts as Signal, Heat-Hold,
     * Coolant and Silent too.
     */
    public boolean hasEffect(CrystalEffect effect) {
        return (effectMask & (1 << effect.ordinal())) != 0;
    }

    /** Fits the upgrade (call after {@link #check}); {@code face} is the clicked face, the Loader's. */
    public void fit(MachineUpgradeItem item, Direction face) {
        fit(item, face, new ItemStack(item));
    }

    /** As {@link #fit(MachineUpgradeItem, Direction)}, keeping the held stack's components (one item of it). */
    public void fit(MachineUpgradeItem item, Direction face, ItemStack held) {
        entries.add(new Entry(item, face, held.copyWithCount(1)));
        if (item.kind() == MachineUpgradeItem.Kind.FLYWHEEL) {
            flywheelCharge = MachineUpgradeItem.FLYWHEEL_COAST_TICKS;
            flywheelRun = MachineUpgradeItem.FLYWHEEL_RECHARGE_TICKS;
            flywheelSpeed = 0;
        }
        changed();
    }

    /** The stack (components included) of the fitted upgrade {@code item}, or null if it is not fitted. */
    public @Nullable ItemStack fittedStack(Item item) {
        for (Entry entry : entries)
            if (entry.item == item)
                return entry.stack;
        return null;
    }

    /** Takes the last fitted upgrade out; empty if none. */
    public ItemStack removeLast() {
        if (entries.isEmpty())
            return ItemStack.EMPTY;
        Entry entry = entries.remove(entries.size() - 1);
        changed();
        return entry.stack.copy();
    }

    /** Drops the stored upgrades as items (the machine was broken). */
    public List<ItemStack> drops() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Entry entry : entries)
            stacks.add(entry.stack.copy());
        entries.clear();
        return stacks;
    }

    private void changed() {
        recompute();
        pushCache = null;
        pullCache = null;
        machine.onUpgradesChanged();
    }

    private void recompute() {
        float speed = 1, stress = 1, minRpm = 1, cap = 0, yield = 1;
        int mask = 0;
        boolean seal = false;
        for (Entry entry : entries) {
            seal |= entry.item.kind() == MachineUpgradeItem.Kind.SEAL;
            speed *= entry.item.speedFactor();
            stress *= entry.item.stressFactor();
            minRpm *= entry.item.minRpmFactor();
            yield *= entry.item.yieldFactor();
            if (entry.item.speedCap() > 0)
                cap = cap == 0 ? entry.item.speedCap() : Math.min(cap, entry.item.speedCap());
            if (entry.item instanceof TuningCrystalItem crystal)
                for (CrystalEffect effect : CrystalEffect.values())
                    if (crystal.effect().provides(effect))
                        mask |= 1 << effect.ordinal();
        }
        speedFactor = speed;
        stressFactor = stress;
        minRpmFactor = minRpm;
        yieldFactor = yield;
        speedCap = cap;
        effectMask = mask;
        sealed = seal;
    }

    /** Whether a Seal Kit is fitted: the machine draws no stress while it has nothing to do. */
    public boolean hasSeal() {
        return sealed;
    }

    // ---- Flywheel -----------------------------------------------------------------------------------------------

    public boolean hasFlywheel() {
        for (Entry entry : entries)
            if (entry.item.kind() == MachineUpgradeItem.Kind.FLYWHEEL)
                return true;
        return false;
    }

    /**
     * Server, once per tick (before the machine reads its speed): counts running ticks and spends momentum.
     * {@code speed} is the shaft's absolute RPM, {@code minRpm} the machine's minimum. While the shaft is at 0 and
     * momentum is left, one tick of it is spent; running at or above {@code minRpm} for 200 ticks in a row refills it.
     */
    public void flywheelTick(float speed, float minRpm) {
        if (!hasFlywheel())
            return;
        int before = flywheelCharge;
        if (speed >= minRpm && speed > 0) {
            flywheelSpeed = speed;
            if (flywheelRun < MachineUpgradeItem.FLYWHEEL_RECHARGE_TICKS && ++flywheelRun >= MachineUpgradeItem.FLYWHEEL_RECHARGE_TICKS)
                flywheelCharge = MachineUpgradeItem.FLYWHEEL_COAST_TICKS;
        } else {
            flywheelRun = 0;
            if (speed == 0 && flywheelCharge > 0 && flywheelSpeed > 0)
                flywheelCharge--;
        }
        if (before != flywheelCharge && (flywheelCharge % 10 == 0 || flywheelCharge == MachineUpgradeItem.FLYWHEEL_COAST_TICKS))
            machine.syncUpgrades();
    }

    /** The speed (absolute RPM) the flywheel still supplies while the shaft is at 0, else 0. Pure: ticks via {@link #flywheelTick}. */
    public float coastSpeed() {
        return flywheelCharge > 0 && hasFlywheel() ? flywheelSpeed : 0;
    }

    /** Stored momentum, 0 to 100. */
    public int flywheelPercent() {
        return flywheelCharge * 100 / MachineUpgradeItem.FLYWHEEL_COAST_TICKS;
    }

    // ---- Loader -------------------------------------------------------------------------------------------------

    /** Called every tick on the server by the machine; does something only on every 8th. */
    public void serverTick() {
        if (entries.isEmpty() || !(machine.getLevel() instanceof ServerLevel level))
            return;
        if ((level.getGameTime() + machine.getBlockPos().hashCode()) % MachineUpgradeItem.PULSE_TICKS != 0)
            return;
        for (Entry entry : entries) {
            if (entry.item.kind() != MachineUpgradeItem.Kind.LOADER)
                continue;
            if (pushCache == null || cachedFace != entry.face)
                buildCaches(level, entry);
            push(entry.item.pushPerPulse());
            if (entry.item.pulls())
                pull(MachineUpgradeItem.PULL_PER_PULSE);
        }
    }

    private void buildCaches(ServerLevel level, Entry entry) {
        BlockPos pos = machine.getBlockPos();
        Direction face = entry.face;
        pushCache = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, level, pos.relative(face), face.getOpposite());
        pullCache = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, level, pos.relative(face.getOpposite()), face);
        cachedFace = face;
    }

    /** Moves up to {@code budget} items from the output slots into the neighbour on the Loader's face. */
    private void push(int budget) {
        IItemHandler target = pushCache == null ? null : pushCache.getCapability();
        if (target == null)
            return;
        var out = machine.outputInv;
        for (int slot = 0; slot < out.getSlots() && budget > 0; slot++) {
            ItemStack stack = out.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            ItemStack offer = stack.copyWithCount(Math.min(budget, stack.getCount()));
            ItemStack rest = ItemHandlerHelper.insertItemStacked(target, offer, true);
            int moved = offer.getCount() - rest.getCount();
            if (moved <= 0)
                continue;
            ItemStack taken = out.extractItem(slot, moved, false);
            ItemStack left = ItemHandlerHelper.insertItemStacked(target, taken, false);
            if (!left.isEmpty())
                ItemHandlerHelper.insertItemStacked(out, left, false);
            budget -= taken.getCount() - left.getCount();
        }
    }

    /** Moves up to {@code budget} items from the neighbour on the opposite face into the input slots, as the machine's own item handler accepts them. */
    private void pull(int budget) {
        IItemHandler source = pullCache == null ? null : pullCache.getCapability();
        if (source == null)
            return;
        IItemHandler own = machine.itemHandler();
        int inputs = machine.layout().inputSlots();
        for (int slot = 0; slot < source.getSlots() && budget > 0; slot++) {
            ItemStack peek = source.extractItem(slot, budget, true);
            if (peek.isEmpty())
                continue;
            int accepted = peek.getCount() - insertInputs(own, inputs, peek, true).getCount();
            if (accepted <= 0)
                continue;
            ItemStack taken = source.extractItem(slot, accepted, false);
            if (taken.isEmpty())
                continue;
            ItemStack left = insertInputs(own, inputs, taken, false);
            if (!left.isEmpty())
                ItemHandlerHelper.insertItemStacked(source, left, false);
            budget -= taken.getCount() - left.getCount();
        }
    }

    private static ItemStack insertInputs(IItemHandler own, int inputs, ItemStack stack, boolean simulate) {
        ItemStack rest = stack;
        for (int slot = 0; slot < inputs && !rest.isEmpty(); slot++)
            rest = own.insertItem(slot, rest, simulate);
        return rest;
    }

    // ---- Saving -------------------------------------------------------------------------------------------------

    public void write(CompoundTag compound, HolderLookup.Provider registries) {
        if (entries.isEmpty())
            return;
        ListTag list = new ListTag();
        for (Entry entry : entries) {
            CompoundTag tag = new CompoundTag();
            tag.putString("id", BuiltInRegistries.ITEM.getKey(entry.item).toString());
            tag.putByte("face", (byte) entry.face.get3DDataValue());
            // Only a stack with components (a bound Ender crystal) is saved whole.
            if (!entry.stack.getComponentsPatch().isEmpty())
                tag.put("stack", entry.stack.save(registries));
            list.add(tag);
        }
        compound.put("Upgrades", list);
        if (hasFlywheel()) {
            compound.putInt("FlywheelCharge", flywheelCharge);
            compound.putInt("FlywheelRun", flywheelRun);
            compound.putFloat("FlywheelSpeed", flywheelSpeed);
        }
    }

    public void read(CompoundTag compound, HolderLookup.Provider registries) {
        entries.clear();
        for (Tag raw : compound.getList("Upgrades", Tag.TAG_COMPOUND)) {
            CompoundTag tag = (CompoundTag) raw;
            ResourceLocation id = ResourceLocation.tryParse(tag.getString("id"));
            Item item = id == null ? null : BuiltInRegistries.ITEM.get(id);
            if (item instanceof MachineUpgradeItem upgrade) {
                ItemStack stack = new ItemStack(upgrade);
                if (tag.contains("stack", Tag.TAG_COMPOUND))
                    stack = ItemStack.parseOptional(registries, tag.getCompound("stack"));
                if (stack.isEmpty() || stack.getItem() != upgrade)
                    stack = new ItemStack(upgrade);
                entries.add(new Entry(upgrade, Direction.from3DDataValue(tag.getByte("face")), stack));
            }
        }
        recompute();
        flywheelCharge = compound.getInt("FlywheelCharge");
        flywheelRun = compound.getInt("FlywheelRun");
        flywheelSpeed = compound.getFloat("FlywheelSpeed");
        pushCache = null;
        pullCache = null;
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    /** One line per fitted upgrade: its name and effect. */
    public void addGoggleLines(List<Component> tooltip) {
        for (Entry entry : entries) {
            MachineUpgradeItem item = entry.item;
            Component effect = switch (item.kind()) {
                case BEARING -> Component.translatable("createevenmorerecipes.upgrade.goggles.bearing",
                    percent(item.stressFactor()));
                case SPECIAL -> item.minRpmFactor() == 1 ? Component.translatable("createevenmorerecipes.upgrade.goggles.gearset",
                    percent(item.speedFactor()), percent(item.stressFactor())) : Component.translatable("createevenmorerecipes.upgrade.goggles.motor",
                    percent(item.speedFactor()), percent(item.stressFactor()), Math.round(item.minRpmFactor() * 100));
                case GEARSET, LENS -> Component.translatable("createevenmorerecipes.upgrade.goggles.gearset",
                    percent(item.speedFactor()), percent(item.stressFactor()));
                case LOADER -> Component.translatable(item.pulls() ? "createevenmorerecipes.upgrade.goggles.loader_pull"
                    : "createevenmorerecipes.upgrade.goggles.loader", item.pushPerPulse(), MachineUpgradeItem.PULL_PER_PULSE,
                    entry.face.getName());
                case FLYWHEEL -> Component.translatable("createevenmorerecipes.upgrade.goggles.flywheel", flywheelPercent());
                case SEAL -> Component.translatable("createevenmorerecipes.upgrade.goggles.seal");
                case CRYSTAL -> Component.translatable("createevenmorerecipes.upgrade.goggles.crystal", item.getDescription());
                case SERVO -> Component.translatable("createevenmorerecipes.upgrade.goggles.servo",
                    Math.round(item.minRpmFactor() * 100), percent(item.stressFactor()));
                case MOTOR -> Component.translatable("createevenmorerecipes.upgrade.goggles.motor",
                    percent(item.speedFactor()), percent(item.stressFactor()), Math.round(item.minRpmFactor() * 100));
                case OILER -> Component.translatable("createevenmorerecipes.upgrade.goggles.oiler");
                case MENDER -> Component.translatable("createevenmorerecipes.upgrade.goggles.mender");
                case GOVERNOR -> Component.translatable("createevenmorerecipes.upgrade.goggles.governor",
                    Math.round(item.speedCap()), percent(item.stressFactor()));
            };
            tooltip.add(Component.literal("    ").append(item.getDescription().copy().withStyle(ChatFormatting.AQUA))
                .append(Component.literal(": ").withStyle(ChatFormatting.DARK_GRAY))
                .append(effect.copy().withStyle(ChatFormatting.GRAY)));
            if (item.yieldFactor() != 1)
                tooltip.add(Component.literal("      ").append(Component.translatable("createevenmorerecipes.upgrade.goggles.yield",
                    percent(item.yieldFactor())).withStyle(ChatFormatting.GRAY)));
        }
    }

    /** +25% / -15% text for a factor. */
    private static String percent(float factor) {
        int p = Math.round((factor - 1) * 100);
        return (p >= 0 ? "+" : "") + p + "%";
    }
}
