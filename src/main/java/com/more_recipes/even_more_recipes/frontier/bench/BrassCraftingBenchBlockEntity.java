package com.more_recipes.even_more_recipes.frontier.bench;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.frontier.FrontierAdvancements;
import com.more_recipes.even_more_recipes.lubrication.LubricatedMachine;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Brass Crafting Bench: a kinetic 3x3 autocrafter with a menu (modelled on the vanilla Crafter).
 * <p>
 * <b>Grid</b>: 9 slots; empty slots can be <i>disabled</i> from the menu (they then take no items, as in the Crafter).
 * <b>Pattern lock</b>: while locked, one item always stays in each used slot, so the pattern survives an empty grid
 * (a used slot needs 2 items to take part in a craft). <b>Insertion</b> from outside ({@link #handler}): an item goes
 * to the enabled slot holding the same item with the fewest items, else (only while unlocked) to an empty enabled slot.
 * <p>
 * <b>Speed</b>: progress grows by |RPM| / {@value #RPM_PER_PROGRESS} per tick while the grid matches a
 * {@code minecraft:crafting} recipe; {@value #PROGRESS_PER_CRAFT} progress makes one craft, and at most one craft is
 * made every {@value #MIN_CRAFT_INTERVAL} ticks. The recipe is cached until the grid changes. The result and the
 * remainders (buckets, bottles, ...) go to a {@value #OUTPUT_SLOTS}-slot output buffer; a craft that does not fit waits.
 * A redstone signal pauses it. The comparator reads the buffer's fill.
 */
public class BrassCraftingBenchBlockEntity extends KineticBlockEntity implements MenuProvider, LubricatedMachine {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final int GRID_SLOTS = 9;
    public static final int OUTPUT_SLOTS = 9;
    /** Progress needed for one craft. */
    public static final int PROGRESS_PER_CRAFT = 40;
    /** Progress per tick = |RPM| / this: 16 RPM makes 1 per tick (a craft per 2 s), 256 RPM a craft every 2.5 ticks. */
    public static final int RPM_PER_PROGRESS = 16;
    /** At most one craft per this many ticks. */
    public static final int MIN_CRAFT_INTERVAL = 2;

    /** What the bench is doing, as the menu and goggles show it. */
    public enum Status {
        IDLE, CRAFTING, OUTPUT_FULL, PAUSED, STOPPED
    }

    /** Ticks between retries while the output buffer has no room. */
    private static final int STALL_RETRY = 4;

    public final ItemStackHandler grid = new ItemStackHandler(GRID_SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !isDisabled(slot);
        }

        @Override
        protected void onContentsChanged(int slot) {
            recipeDirty = true;
            setChanged();
        }
    };
    public final ItemStackHandler output = new ItemStackHandler(OUTPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            syncPending = true;
            updateComparator();
        }
    };

    private int disabledMask;
    private boolean locked;
    private float progress;
    private Status status = Status.IDLE;
    private boolean powered;
    /** The grid changed (or the settings did): look the recipe up again. */
    private boolean recipeDirty = true;
    private @Nullable RecipeHolder<CraftingRecipe> recipe;
    private long lastCraft = Long.MIN_VALUE / 2;
    private int stallWait;
    private boolean syncPending;
    private boolean awarded;
    private int lastSignal = -1;
    /** Non-empty output slots, kept for the client's goggles. */
    private int used;

    private final IItemHandler handler = new BenchHandler();

    /** What the menu reads: progress, lock, disabled mask, status. */
    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> (int) Math.min(progress, PROGRESS_PER_CRAFT);
                case 1 -> locked ? 1 : 0;
                case 2 -> disabledMask;
                case 3 -> status.ordinal();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 4;
        }
    };

    public BrassCraftingBenchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler handler() {
        return handler;
    }

    public boolean isDisabled(int slot) {
        return (disabledMask >> slot & 1) != 0;
    }

    public boolean isLocked() {
        return locked;
    }

    public Status status() {
        return status;
    }

    public int usedOutputSlots() {
        return used;
    }

    /** From the menu: toggles a slot's disabled state (only an empty slot can be disabled). Returns whether it changed. */
    public boolean toggleDisabled(int slot) {
        if (slot < 0 || slot >= GRID_SLOTS)
            return false;
        if (isDisabled(slot))
            disabledMask &= ~(1 << slot);
        else if (grid.getStackInSlot(slot).isEmpty())
            disabledMask |= 1 << slot;
        else
            return false;
        recipeDirty = true;
        setChanged();
        syncPending = true;
        return true;
    }

    public void toggleLocked() {
        locked = !locked;
        recipeDirty = true;
        setChanged();
        syncPending = true;
    }

    public int comparatorSignal() {
        return ItemHandlerHelper.calcRedstoneFromInventory(output);
    }

    private void updateComparator() {
        if (level == null || level.isClientSide)
            return;
        int signal = comparatorSignal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    /** From the block's {@code neighborChanged} and {@link #initialize}. */
    public void updatePowered() {
        if (level != null)
            powered = level.hasNeighborSignal(worldPosition);
    }

    @Override
    public void initialize() {
        super.initialize();
        updatePowered();
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        Status next = step();
        if (next != status) {
            status = next;
            syncPending = true;
        }
        if (syncPending && level.getGameTime() % 5 == 0) {
            syncPending = false;
            used = 0;
            for (int slot = 0; slot < OUTPUT_SLOTS; slot++)
                if (!output.getStackInSlot(slot).isEmpty())
                    used++;
            sendData();
        }
    }

    private Status step() {
        if (powered)
            return Status.PAUSED;
        float speed = Math.abs(getSpeed());
        if (speed == 0)
            return Status.STOPPED;
        if (recipeDirty)
            resolve();
        if (recipe == null) {
            progress = 0;
            return Status.IDLE;
        }
        if (stallWait > 0) {
            stallWait--;
            return Status.OUTPUT_FULL;
        }
        progress = Math.min(PROGRESS_PER_CRAFT, progress + speed / RPM_PER_PROGRESS * Lubrications.speedFactor(this));
        if (progress < PROGRESS_PER_CRAFT)
            return Status.CRAFTING;
        if (level.getGameTime() - lastCraft < MIN_CRAFT_INTERVAL)
            return Status.CRAFTING;
        if (!craft()) {
            stallWait = STALL_RETRY;
            return Status.OUTPUT_FULL;
        }
        lastCraft = level.getGameTime();
        progress -= PROGRESS_PER_CRAFT;
        return Status.CRAFTING;
    }

    /** Looks the recipe up for the current grid (once per change); null when there is none or a used slot is short. */
    private void resolve() {
        recipeDirty = false;
        recipe = null;
        List<ItemStack> items = new ArrayList<>(GRID_SLOTS);
        boolean any = false;
        for (int slot = 0; slot < GRID_SLOTS; slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            items.add(stack);
            if (stack.isEmpty())
                continue;
            any = true;
            if (locked && stack.getCount() < 2)
                return;
        }
        if (!any)
            return;
        Optional<RecipeHolder<CraftingRecipe>> found =
            level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, CraftingInput.of(3, 3, items), level);
        recipe = found.orElse(null);
    }

    /** One craft: takes one item from each used slot, puts the result and the remainders in the buffer. */
    private boolean craft() {
        List<ItemStack> items = new ArrayList<>(GRID_SLOTS);
        for (int slot = 0; slot < GRID_SLOTS; slot++)
            items.add(grid.getStackInSlot(slot));
        CraftingInput input = CraftingInput.of(3, 3, items);
        CraftingRecipe crafting = recipe.value();
        ItemStack result = crafting.assemble(input, level.registryAccess());
        if (result.isEmpty()) {
            // A recipe that makes nothing for this grid: treat as no recipe until the grid changes.
            recipe = null;
            return true;
        }
        List<ItemStack> products = new ArrayList<>();
        products.add(result);
        NonNullList<ItemStack> remainders = crafting.getRemainingItems(input);
        for (ItemStack remainder : remainders)
            if (!remainder.isEmpty())
                products.add(remainder);
        if (!fits(products))
            return false;
        for (int slot = 0; slot < GRID_SLOTS; slot++)
            if (!grid.getStackInSlot(slot).isEmpty())
                grid.extractItem(slot, 1, false);
        for (ItemStack product : products)
            ItemHandlerHelper.insertItemStacked(output, product, false);
        award();
        return true;
    }

    /** Whether all of the products fit the output buffer together. */
    private boolean fits(List<ItemStack> products) {
        ItemStackHandler simulated = new ItemStackHandler(OUTPUT_SLOTS);
        for (int slot = 0; slot < OUTPUT_SLOTS; slot++)
            simulated.setStackInSlot(slot, output.getStackInSlot(slot).copy());
        for (ItemStack product : products)
            if (!ItemHandlerHelper.insertItemStacked(simulated, product.copy(), false).isEmpty())
                return false;
        return true;
    }

    /** The first automatic craft: awards players within 16 blocks (measured through Sable). */
    private void award() {
        if (awarded || !(level instanceof ServerLevel server))
            return;
        awarded = true;
        Vec3 centre = Vec3.atCenterOf(worldPosition);
        for (ServerPlayer player : server.players())
            if (!player.isSpectator() && SableCompat.distanceSqr(server, centre, player.position()) <= 16 * 16)
                FrontierAdvancements.CRAFTING_BENCH.get().trigger(player);
    }

    // ---- Menu ---------------------------------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new BrassCraftingBenchMenu(id, inventory, this);
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, grid);
        ItemHelper.dropContents(level, worldPosition, output);
    }

    // ---- Saving -------------------------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (!clientPacket) {
            compound.put("Grid", grid.serializeNBT(registries));
            compound.put("Output", output.serializeNBT(registries));
        }
        compound.putInt("Disabled", disabledMask);
        compound.putBoolean("Locked", locked);
        compound.putFloat("Progress", progress);
        compound.putInt("Status", status.ordinal());
        compound.putInt("Used", used);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (!clientPacket) {
            grid.deserializeNBT(registries, compound.getCompound("Grid"));
            output.deserializeNBT(registries, compound.getCompound("Output"));
            used = 0;
            for (int slot = 0; slot < OUTPUT_SLOTS; slot++)
                if (!output.getStackInSlot(slot).isEmpty())
                    used++;
        } else {
            used = compound.getInt("Used");
        }
        disabledMask = compound.getInt("Disabled");
        locked = compound.getBoolean("Locked");
        progress = compound.getFloat("Progress");
        status = Status.values()[Math.max(0, Math.min(Status.values().length - 1, compound.getInt("Status")))];
        recipeDirty = true;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        ChatFormatting colour = switch (status) {
            case CRAFTING -> ChatFormatting.GREEN;
            case OUTPUT_FULL -> ChatFormatting.RED;
            case PAUSED, STOPPED -> ChatFormatting.GOLD;
            default -> ChatFormatting.GRAY;
        };
        tooltip.add(line(Component.translatable("createevenmorerecipes.crafting_bench.status",
            Component.translatable("createevenmorerecipes.crafting_bench.status." + status.name().toLowerCase())), colour));
        tooltip.add(line(Component.translatable("createevenmorerecipes.crafting_bench.buffer", used, OUTPUT_SLOTS),
            used == OUTPUT_SLOTS ? ChatFormatting.RED : ChatFormatting.GRAY));
        if (locked)
            tooltip.add(line(Component.translatable("createevenmorerecipes.crafting_bench.locked"), ChatFormatting.DARK_GRAY));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Automation ---------------------------------------------------------------------------------------------

    /** The enabled grid slot an incoming stack goes to by the smart rule, or -1. */
    private int targetSlot(ItemStack stack) {
        if (stack.isEmpty())
            return -1;
        int best = -1;
        int bestCount = Integer.MAX_VALUE;
        for (int slot = 0; slot < GRID_SLOTS; slot++) {
            if (isDisabled(slot))
                continue;
            ItemStack held = grid.getStackInSlot(slot);
            if (held.isEmpty() || !ItemStack.isSameItemSameComponents(held, stack))
                continue;
            if (held.getCount() >= Math.min(grid.getSlotLimit(slot), held.getMaxStackSize()))
                continue;
            if (held.getCount() < bestCount) {
                best = slot;
                bestCount = held.getCount();
            }
        }
        if (best >= 0 || locked)
            return best;
        for (int slot = 0; slot < GRID_SLOTS; slot++)
            if (!isDisabled(slot) && grid.getStackInSlot(slot).isEmpty())
                return slot;
        return -1;
    }

    /** Slots 0-8: the grid (insert only, by the smart rule); slots 9-17: the output buffer (extract only). */
    private class BenchHandler implements IItemHandler {

        @Override
        public int getSlots() {
            return GRID_SLOTS + OUTPUT_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < GRID_SLOTS ? grid.getStackInSlot(slot) : output.getStackInSlot(slot - GRID_SLOTS);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= GRID_SLOTS || slot != targetSlot(stack))
                return stack;
            return grid.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < GRID_SLOTS ? ItemStack.EMPTY : output.extractItem(slot - GRID_SLOTS, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < GRID_SLOTS ? grid.getSlotLimit(slot) : output.getSlotLimit(slot - GRID_SLOTS);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < GRID_SLOTS && slot == targetSlot(stack);
        }
    }
}
