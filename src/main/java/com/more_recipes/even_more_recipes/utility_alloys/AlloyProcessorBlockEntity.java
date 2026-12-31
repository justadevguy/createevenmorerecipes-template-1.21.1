package com.more_recipes.even_more_recipes.utility_alloys;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Shared machine of the Alloy Hearth and the Tempering Bath (and their Compressed versions): input slots and a tank
 * into an output buffer, one {@code R} recipe at a time. A Compressed one runs twice as fast and 16 recipes per cycle.
 * Each machine keeps its own block entity class and type.
 */
public abstract class AlloyProcessorBlockEntity<R extends StandardProcessingRecipe<SingleRecipeInput>>
    extends KineticBlockEntity {

    public static final float MIN_RPM = 32f;

    private final boolean compressed;
    private final ItemStackHandler inputInv;
    private final ItemStackHandler outputInv;
    private final FluidTank inputTank;
    private final IItemHandler combinedItemHandler;

    private float progress;
    private int totalDuration;
    private State state = State.IDLE;

    public enum State {
        IDLE, RUNNING, TOO_SLOW, NEEDS_HEAT, STALLED
    }

    protected AlloyProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed,
                                        int inSlots) {
        super(type, pos, state);
        this.compressed = compressed;
        int outSlots = compressed ? 8 : 4;
        int tankCap = compressed ? 16000 : 4000;

        this.inputInv = new ItemStackHandler(inSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
                notifyUpdate();
            }
        };
        this.outputInv = new ItemStackHandler(outSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
                notifyUpdate();
            }
        };
        this.inputTank = new FluidTank(tankCap) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                notifyUpdate();
            }
        };
        this.combinedItemHandler = new IItemHandler() {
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
                if (slot >= inputInv.getSlots())
                    return stack;
                return inputInv.insertItem(slot, stack, simulate);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (slot < inputInv.getSlots())
                    return ItemStack.EMPTY;
                return outputInv.extractItem(slot - inputInv.getSlots(), amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return slot < inputInv.getSlots()
                    ? inputInv.getSlotLimit(slot)
                    : outputInv.getSlotLimit(slot - inputInv.getSlots());
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot < inputInv.getSlots();
            }
        };
    }

    public static <T extends AlloyProcessorBlockEntity<?>> void registerCapabilities(RegisterCapabilitiesEvent event,
                                                                                    BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type,
            (be, side) -> ((AlloyProcessorBlockEntity<?>) be).combinedItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type,
            (be, side) -> ((AlloyProcessorBlockEntity<?>) be).inputTank);
    }

    /** The recipe type this machine runs. */
    protected abstract RecipeType<R> recipeType();

    /** The {@code <key>} of its {@code createevenmorerecipes.<key>.status.<state>} lang keys. */
    protected abstract String statusKey();

    /** False stalls the recipe in {@link State#NEEDS_HEAT}; only machines that take heat override it. */
    protected boolean hasRequiredHeat(R recipe) {
        return true;
    }

    public boolean isCompressed() {
        return compressed;
    }

    public State state() {
        return state;
    }

    public int progressPercent() {
        if (totalDuration <= 0)
            return 0;
        return Math.min(100, Math.round(progress * 100f / totalDuration));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        R recipe = findMatchingRecipe();
        if (recipe == null) {
            progress = 0;
            totalDuration = 0;
            state = State.IDLE;
            return;
        }

        if (!hasRequiredHeat(recipe)) {
            state = State.NEEDS_HEAT;
            return;
        }

        float absSpeed = Math.abs(getSpeed());
        if (isOverStressed() || absSpeed < MIN_RPM) {
            state = State.TOO_SLOW;
            return;
        }

        if (!canFitOutputs(recipe)) {
            state = State.STALLED;
            return;
        }

        totalDuration = Math.max(1, recipe.getProcessingDuration());
        float rate = (absSpeed / 32f) * (compressed ? 2f : 1f);
        progress += rate;
        state = State.RUNNING;

        if (progress >= totalDuration) {
            int maxRuns = compressed ? 16 : 1;
            int runs = 0;
            while (runs < maxRuns && matchesInputs(recipe) && canFitOutputs(recipe)) {
                consumeInputs(recipe);
                produceOutputs(recipe);
                runs++;
            }
            progress = 0;
            setChanged();
            notifyUpdate();
        }
    }

    private R findMatchingRecipe() {
        if (level == null)
            return null;
        List<RecipeHolder<R>> recipes = level.getRecipeManager().getAllRecipesFor(recipeType());
        for (RecipeHolder<R> holder : recipes) {
            if (matchesInputs(holder.value()))
                return holder.value();
        }
        return null;
    }

    private boolean matchesInputs(R recipe) {
        if (!recipe.getFluidIngredients().isEmpty()) {
            SizedFluidIngredient fi = recipe.getFluidIngredients().get(0);
            FluidStack tankFluid = inputTank.getFluid();
            if (!fi.test(tankFluid) || tankFluid.getAmount() < fi.amount())
                return false;
        }
        List<ItemStack> available = new ArrayList<>();
        for (int i = 0; i < inputInv.getSlots(); i++) {
            ItemStack s = inputInv.getStackInSlot(i);
            if (!s.isEmpty())
                available.add(s.copy());
        }
        for (Ingredient ing : recipe.getIngredients()) {
            boolean matched = false;
            for (ItemStack s : available) {
                if (!s.isEmpty() && ing.test(s)) {
                    s.shrink(1);
                    matched = true;
                    break;
                }
            }
            if (!matched)
                return false;
        }
        return true;
    }

    private void consumeInputs(R recipe) {
        if (!recipe.getFluidIngredients().isEmpty()) {
            SizedFluidIngredient fi = recipe.getFluidIngredients().get(0);
            inputTank.drain(fi.amount(), IFluidHandler.FluidAction.EXECUTE);
        }
        for (Ingredient ing : recipe.getIngredients()) {
            for (int i = 0; i < inputInv.getSlots(); i++) {
                ItemStack s = inputInv.getStackInSlot(i);
                if (!s.isEmpty() && ing.test(s)) {
                    inputInv.extractItem(i, 1, false);
                    break;
                }
            }
        }
    }

    private boolean canFitOutputs(R recipe) {
        List<ItemStack> sim = new ArrayList<>();
        for (int i = 0; i < outputInv.getSlots(); i++)
            sim.add(outputInv.getStackInSlot(i).copy());
        for (ItemStack out : recipe.getRollableResultsAsItemStacks()) {
            ItemStack rem = out.copy();
            for (int i = 0; i < sim.size() && !rem.isEmpty(); i++) {
                ItemStack slot = sim.get(i);
                if (slot.isEmpty()) {
                    sim.set(i, rem.copy());
                    rem = ItemStack.EMPTY;
                } else if (ItemStack.isSameItemSameComponents(slot, rem)) {
                    int space = Math.min(slot.getMaxStackSize(), outputInv.getSlotLimit(i)) - slot.getCount();
                    if (space > 0) {
                        int move = Math.min(space, rem.getCount());
                        slot.grow(move);
                        rem.shrink(move);
                    }
                }
            }
            if (!rem.isEmpty())
                return false;
        }
        return true;
    }

    private void produceOutputs(R recipe) {
        for (ItemStack out : recipe.rollResults(level.random)) {
            ItemStack rem = out.copy();
            for (int i = 0; i < outputInv.getSlots() && !rem.isEmpty(); i++)
                rem = outputInv.insertItem(i, rem, false);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("InputInv", inputInv.serializeNBT(registries));
        tag.put("OutputInv", outputInv.serializeNBT(registries));
        tag.put("Tank", inputTank.writeToNBT(registries, new CompoundTag()));
        tag.putFloat("Progress", progress);
        tag.putInt("Duration", totalDuration);
        tag.putString("State", state.name());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("InputInv"))
            inputInv.deserializeNBT(registries, tag.getCompound("InputInv"));
        if (tag.contains("OutputInv"))
            outputInv.deserializeNBT(registries, tag.getCompound("OutputInv"));
        if (tag.contains("Tank"))
            inputTank.readFromNBT(registries, tag.getCompound("Tank"));
        progress = tag.getFloat("Progress");
        totalDuration = tag.getInt("Duration");
        try {
            state = State.valueOf(tag.getString("State"));
        } catch (IllegalArgumentException ignored) {
            state = State.IDLE;
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        String key = "createevenmorerecipes." + statusKey() + ".status." + state.name().toLowerCase(Locale.ROOT);
        ChatFormatting color = switch (state) {
            case RUNNING -> ChatFormatting.GREEN;
            case NEEDS_HEAT, TOO_SLOW -> ChatFormatting.GOLD;
            case STALLED -> ChatFormatting.RED;
            case IDLE -> ChatFormatting.GRAY;
        };
        Component line = state == State.RUNNING
            ? Component.translatable(key, progressPercent())
            : Component.translatable(key);
        tooltip.add(Component.literal("    ").append(line.copy().withStyle(color)));
        return true;
    }
}
