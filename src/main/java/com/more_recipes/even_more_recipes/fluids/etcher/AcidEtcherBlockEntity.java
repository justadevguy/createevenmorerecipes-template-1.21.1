package com.more_recipes.even_more_recipes.fluids.etcher;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Acid Etching Bath: 2 input slots, 9 output slots (18 when compressed), 4000 mB acid tank (32000 when compressed).
 * Runs {@code acid_etching} recipes plus built-in enchantment stripping using {@value #STRIP_ACID_COST} mB of
 * Hydrochloric Acid (returning the clean item + Experience Nuggets).
 */
public class AcidEtcherBlockEntity extends SmartBlockEntity implements CompressedMachine, IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int COMPRESSED_FACTOR = 8;
    public static final int COMPRESSED_RUNS = 16;
    public static final int STRIP_ACID_COST = 250;
    public static final int STRIP_TIME = 60;
    public static final int MAX_STRIP_NUGGETS = 16;

    public enum State { IDLE, ETCHING, STALLED, MISSING_FLUID }

    private record Cached(RecipeManager manager, List<RecipeHolder<AcidEtchingRecipe>> recipes) {}
    private static volatile @Nullable Cached cached;

    private final boolean compressed;
    private final CompressionTier compressionTier;
    public final FluidTank tank;
    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new EtcherFluids();
    private final IItemHandler itemHandler = new EtcherItems();

    private @Nullable AcidEtchingRecipe activeRecipe;
    private boolean stripping;
    private float progress;
    private int totalTime = AcidEtchingRecipe.DEFAULT_TIME;
    private State state = State.IDLE;
    protected boolean recheck = true;
    private boolean dirty;

    public AcidEtcherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        this.compressionTier = WorkshopMachines.tierOf(compressed, state);
        setLazyTickRate(10);
        tank = new FluidTank(CAPACITY * compressionTier.tanks(compressed ? COMPRESSED_FACTOR : 1), this::acceptsFluid) {
            @Override
            protected void onContentsChanged() {
                recheck = true;
                markDirty();
            }
        };
        inputInv = new ItemStackHandler(2) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return canInsert(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                recheck = true;
                markDirty();
            }
        };
        outputInv = new ItemStackHandler(compressionTier.slots(compressed ? 18 : 9)) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this));
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public CompressionTier compressionTier() {
        return compressionTier;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    protected FluidTank activeTank() {
        return tank;
    }

    protected void markDirty() {
        dirty = true;
        setChanged();
    }

    protected List<RecipeHolder<AcidEtchingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Cached cur = cached;
        if (cur == null || cur.manager() != manager) {
            RecipeType<AcidEtchingRecipe> type = AcidEtchers.ACID_ETCHING.getType();
            List<RecipeHolder<AcidEtchingRecipe>> list = new ArrayList<>(manager.getAllRecipesFor(type));
            list.sort(Comparator
                .comparingInt((RecipeHolder<AcidEtchingRecipe> h) -> -h.value().getIngredients().size())
                .thenComparing(h -> h.id().toString()));
            cur = new Cached(manager, List.copyOf(list));
            cached = cur;
        }
        return cur.recipes();
    }

    protected boolean acceptsFluid(FluidStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        if (isHydrochloric(stack.getFluid()))
            return true;
        for (RecipeHolder<AcidEtchingRecipe> h : recipes())
            if (h.value().fluidInput().test(stack))
                return true;
        return false;
    }

    protected boolean canInsert(ItemStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        if (hasStrippableEnchantment(stack))
            return true;
        for (RecipeHolder<AcidEtchingRecipe> h : recipes())
            for (Ingredient ing : h.value().getIngredients())
                if (ing.test(stack))
                    return true;
        return false;
    }

    private static boolean isHydrochloric(Fluid f) {
        return f == ExpansionFluids.HYDROCHLORIC_ACID.source().get()
            || f == ExpansionFluids.HYDROCHLORIC_ACID.flowing().get();
    }

    private static boolean hasStrippableEnchantment(ItemStack stack) {
        ItemEnchantments ench = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (var entry : ench.entrySet()) {
            if (!entry.getKey().is(EnchantmentTags.CURSE))
                return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        if (recheck) {
            recheck = false;
            pickTask();
        }

        if (activeRecipe != null) {
            if (!matchesRecipe(activeRecipe, activeTank().getFluid())) {
                progress = 0;
                activeRecipe = null;
                setState(State.IDLE);
            } else {
                stepProgress(activeRecipe.time(), () -> completeRecipe(activeRecipe));
            }
        } else if (stripping) {
            int stripSlot = findStripSlot();
            if (stripSlot < 0 || !isHydrochloric(activeTank().getFluid().getFluid())
                || activeTank().getFluidAmount() < STRIP_ACID_COST) {
                progress = 0;
                stripping = false;
                setState(stripSlot >= 0 ? State.MISSING_FLUID : State.IDLE);
            } else {
                stepProgress(STRIP_TIME, () -> completeStrip(stripSlot));
            }
        } else {
            progress = 0;
            setState(hasAnyInput() ? State.MISSING_FLUID : State.IDLE);
        }

        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    private void stepProgress(int duration, java.util.function.BooleanSupplier completer) {
        totalTime = duration;
        if (progress < duration) {
            progress = Math.min(duration, progress + compressionTier.speedFactor());
            setState(State.ETCHING);
        }
        if (progress >= duration) {
            if (completer.getAsBoolean()) {
                progress = 0;
                recheck = true;
                setState(State.ETCHING);
            } else {
                setState(State.STALLED);
            }
        }
    }

    private void pickTask() {
        FluidStack fluid = activeTank().getFluid();
        if (!fluid.isEmpty()) {
            for (RecipeHolder<AcidEtchingRecipe> h : recipes()) {
                if (matchesRecipe(h.value(), fluid)) {
                    activeRecipe = h.value();
                    stripping = false;
                    return;
                }
            }
            if (isHydrochloric(fluid.getFluid()) && fluid.getAmount() >= STRIP_ACID_COST && findStripSlot() >= 0) {
                activeRecipe = null;
                stripping = true;
                return;
            }
        }
        activeRecipe = null;
        stripping = false;
    }

    private boolean hasAnyInput() {
        return !inputInv.getStackInSlot(0).isEmpty() || !inputInv.getStackInSlot(1).isEmpty();
    }

    private int findStripSlot() {
        for (int i = 0; i < inputInv.getSlots(); i++) {
            ItemStack s = inputInv.getStackInSlot(i);
            if (!s.isEmpty() && hasStrippableEnchantment(s))
                return i;
        }
        return -1;
    }

    private int @Nullable [] planItems(AcidEtchingRecipe recipe) {
        int[] used = new int[inputInv.getSlots()];
        for (Ingredient ing : recipe.getIngredients()) {
            boolean found = false;
            for (int i = 0; i < inputInv.getSlots(); i++) {
                ItemStack s = inputInv.getStackInSlot(i);
                if (s.getCount() - used[i] > 0 && ing.test(s)) {
                    used[i]++;
                    found = true;
                    break;
                }
            }
            if (!found)
                return null;
        }
        return used;
    }

    private boolean matchesRecipe(AcidEtchingRecipe recipe, FluidStack fluid) {
        SizedFluidIngredient fi = recipe.fluidInput();
        if (fluid.isEmpty() || fluid.getAmount() < fi.amount() || !fi.test(fluid))
            return false;
        return planItems(recipe) != null;
    }

    private boolean completeRecipe(AcidEtchingRecipe recipe) {
        int maxRuns = compressed ? compressionTier.batch(COMPRESSED_RUNS) : 1;
        int runs = 0;
        for (int r = 0; r < maxRuns; r++) {
            if (!matchesRecipe(recipe, activeTank().getFluid()))
                break;
            List<ItemStack> rolled = recipe.rollResults(level.random);
            if (!itemsFit(rolled))
                break;
            int[] used = planItems(recipe);
            if (used == null)
                break;
            for (int i = 0; i < used.length; i++)
                if (used[i] > 0)
                    inputInv.extractItem(i, used[i], false);
            activeTank().drain(recipe.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
            for (ItemStack out : rolled)
                ItemHandlerHelper.insertItemStacked(outputInv, out, false);
            runs++;
        }
        return runs > 0;
    }

    private boolean completeStrip(int slot) {
        ItemStack source = inputInv.getStackInSlot(slot);
        if (source.isEmpty() || !hasStrippableEnchantment(source) || activeTank().getFluidAmount() < STRIP_ACID_COST)
            return false;
        int levels = 0;
        ItemEnchantments ench = source.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (var entry : ench.entrySet()) {
            if (!entry.getKey().is(EnchantmentTags.CURSE))
                levels += entry.getIntValue();
        }
        ItemStack clean = source.copyWithCount(1);
        EnchantmentHelper.updateEnchantments(clean, m -> m.removeIf(h -> !h.is(EnchantmentTags.CURSE)));
        List<ItemStack> outs = new ArrayList<>();
        outs.add(clean);
        int nuggets = Math.min(MAX_STRIP_NUGGETS, Math.max(1, levels));
        outs.add(new ItemStack(AllItems.EXP_NUGGET.get(), nuggets));
        if (!itemsFit(outs))
            return false;
        inputInv.extractItem(slot, 1, false);
        activeTank().drain(STRIP_ACID_COST, IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack out : outs)
            ItemHandlerHelper.insertItemStacked(outputInv, out, false);
        return true;
    }

    private boolean itemsFit(List<ItemStack> stacks) {
        ItemStackHandler sim = new ItemStackHandler(outputInv.getSlots());
        for (int i = 0; i < outputInv.getSlots(); i++)
            sim.setStackInSlot(i, outputInv.getStackInSlot(i).copy());
        for (ItemStack s : stacks) {
            if (!s.isEmpty() && !ItemHandlerHelper.insertItemStacked(sim, s.copy(), false).isEmpty())
                return false;
        }
        return true;
    }

    private void setState(State next) {
        if (state != next) {
            state = next;
            markDirty();
        }
    }

    public boolean insertFromHand(ItemStack stack, boolean creative) {
        if (!canInsert(stack))
            return false;
        ItemStack copy = stack.copy();
        ItemStack rest = ItemHandlerHelper.insertItemStacked(inputInv, copy, false);
        if (rest.getCount() == copy.getCount())
            return false;
        if (!creative)
            stack.setCount(rest.getCount());
        return true;
    }

    public ItemStack takeOneOutputOrInput() {
        for (int i = 0; i < outputInv.getSlots(); i++) {
            ItemStack s = outputInv.getStackInSlot(i);
            if (!s.isEmpty())
                return outputInv.extractItem(i, s.getCount(), false);
        }
        for (int i = 0; i < inputInv.getSlots(); i++) {
            ItemStack s = inputInv.getStackInSlot(i);
            if (!s.isEmpty())
                return inputInv.extractItem(i, s.getCount(), false);
        }
        return ItemStack.EMPTY;
    }

    public int comparatorSignal() {
        return ItemHelper.calcRedstoneFromInventory(outputInv);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null) {
            ItemHelper.dropContents(level, worldPosition, inputInv);
            ItemHelper.dropContents(level, worldPosition, outputInv);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.put("Inputs", inputInv.serializeNBT(registries));
        tag.put("Outputs", outputInv.serializeNBT(registries));
        tag.putFloat("Progress", progress);
        tag.putInt("TotalTime", totalTime);
        tag.putInt("State", state.ordinal());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        inputInv.deserializeNBT(registries, tag.getCompound("Inputs"));
        outputInv.deserializeNBT(registries, tag.getCompound("Outputs"));
        progress = tag.getFloat("Progress");
        totalTime = tag.getInt("TotalTime");
        int idx = tag.getInt("State");
        state = idx >= 0 && idx < State.values().length ? State.values()[idx] : State.IDLE;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        compressionTier.addGoggleLine(tooltip);
        String key = "createevenmorerecipes.fluids.etcher.status.";
        int pct = totalTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / totalTime));
        Component line = switch (state) {
            case ETCHING -> Component.translatable(key + "etching", pct).withStyle(ChatFormatting.GREEN);
            case STALLED -> Component.translatable(key + "stalled").withStyle(ChatFormatting.GOLD);
            case MISSING_FLUID -> Component.translatable(key + "missing_fluid").withStyle(ChatFormatting.RED);
            case IDLE -> Component.translatable(key + "idle").withStyle(ChatFormatting.GRAY);
        };
        tooltip.add(Component.literal("    ").append(line));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    private final class EtcherFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return activeTank().getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return activeTank().getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return acceptsFluid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return acceptsFluid(resource) ? activeTank().fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }

    private final class EtcherItems implements IItemHandler {

        @Override
        public int getSlots() {
            return inputInv.getSlots() + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < inputInv.getSlots()
                ? inputInv.getStackInSlot(slot)
                : outputInv.getStackInSlot(slot - inputInv.getSlots());
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < inputInv.getSlots() ? inputInv.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= inputInv.getSlots()
                ? outputInv.extractItem(slot - inputInv.getSlots(), amount, simulate)
                : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < inputInv.getSlots() ? inputInv.getSlotLimit(slot) : outputInv.getSlotLimit(slot - inputInv.getSlots());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < inputInv.getSlots() && inputInv.isItemValid(slot, stack);
        }
    }
}
