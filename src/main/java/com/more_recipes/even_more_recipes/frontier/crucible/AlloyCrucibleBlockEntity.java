package com.more_recipes.even_more_recipes.frontier.crucible;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Alloy Crucible BE: 4 input slots, 4 output slots, 2000 mB optional fluid input tank.
 * Needs >= 8 RPM and a Blaze Burner (or equivalent Create heater) underneath.
 * Heated (KINDLED) runs at 1x speed (20 s for Calloy); Superheated (SEETHING) runs at 2x speed (10 s).
 */
public class AlloyCrucibleBlockEntity extends KineticBlockEntity implements IHaveGoggleInformation, HeatDemander {

    public static final int INPUT_SLOTS = 4;
    public static final int OUTPUT_SLOTS = 4;
    public static final int TANK_CAPACITY = 2000;
    public static final int DEFAULT_TIME = 400;
    public static final float MIN_RPM = 8f;

    public enum State { IDLE, ALLOYING, STALLED, NEEDS_HEAT, NEEDS_SPEED }

    private record Cached(RecipeManager manager, List<RecipeHolder<CrucibleAlloyingRecipe>> recipes) {}
    private static volatile @Nullable Cached cached;

    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    public final FluidTank tank;
    private final IItemHandler itemHandler = new CrucibleItems();
    private final IFluidHandler fluidHandler;

    private float progress;
    private int totalTime = DEFAULT_TIME;
    private State state = State.IDLE;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;
    private boolean dirty;

    public AlloyCrucibleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inputInv = new ItemStackHandler(INPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                notifyUpdate();
            }
        };
        outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                notifyUpdate();
            }
        };
        tank = new FluidTank(TANK_CAPACITY) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                notifyUpdate();
            }
        };
        fluidHandler = OneTankFluidHandler.fillOnly(tank, TANK_CAPACITY, stack -> true);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(new DirectBeltInputBehaviour(this).onlyInsertWhen((side) -> true));
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    @Override
    public HeatCondition heatDemand() {
        if (state == State.STALLED)
            return HeatCondition.NONE;
        CrucibleAlloyingRecipe r = findRecipe();
        return r != null ? r.requiredHeat() : HeatCondition.NONE;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        if (heatScanRequested) {
            heatScanRequested = false;
            heat = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        }

        CrucibleAlloyingRecipe recipe = findRecipe();
        if (recipe == null) {
            if (progress != 0 || state != State.IDLE) {
                progress = 0;
                setState(State.IDLE);
                setLit(false);
            }
            return;
        }

        totalTime = recipe.time();
        if (Math.abs(getSpeed()) < MIN_RPM) {
            setState(State.NEEDS_SPEED);
            setLit(false);
            return;
        }

        if (!heatSatisfied(recipe.requiredHeat())) {
            setState(State.NEEDS_HEAT);
            setLit(false);
            return;
        }

        if (!canFitOutputs(recipe.itemResults())) {
            setState(State.STALLED);
            setLit(false);
            return;
        }

        setState(State.ALLOYING);
        setLit(true);

        float rate = heat.level() == HeatLevel.SEETHING ? 2.0f : 1.0f;
        progress += rate;

        if (progress >= totalTime) {
            progress = 0;
            consumeInputs(recipe);
            insertOutputs(recipe.itemResults());
            level.playSound(null, worldPosition, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.3f, 1.1f);
            dirty = true;
            notifyUpdate();
        }
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        heatScanRequested = true;
    }

    private void setState(State next) {
        if (state != next) {
            state = next;
            dirty = true;
            notifyUpdate();
        }
    }

    private void setLit(boolean lit) {
        if (level == null)
            return;
        BlockState current = getBlockState();
        if (current.hasProperty(AlloyCrucibleBlock.LIT) && current.getValue(AlloyCrucibleBlock.LIT) != lit)
            level.setBlock(worldPosition, current.setValue(AlloyCrucibleBlock.LIT, lit), Block.UPDATE_CLIENTS);
    }

    private boolean heatSatisfied(HeatCondition req) {
        if (req == HeatCondition.SUPERHEATED)
            return heat.level().isAtLeast(HeatLevel.SEETHING);
        if (req == HeatCondition.HEATED)
            return heat.level().isAtLeast(HeatLevel.KINDLED);
        return true;
    }

    private List<RecipeHolder<CrucibleAlloyingRecipe>> recipes() {
        if (level == null)
            return List.of();
        RecipeManager mgr = level.getRecipeManager();
        Cached c = cached;
        if (c == null || c.manager() != mgr) {
            List<RecipeHolder<CrucibleAlloyingRecipe>> list = mgr.getAllRecipesFor(AlloyCrucibles.ALLOYING.getType());
            c = new Cached(mgr, list);
            cached = c;
        }
        return c.recipes();
    }

    private @Nullable CrucibleAlloyingRecipe findRecipe() {
        for (RecipeHolder<CrucibleAlloyingRecipe> holder : recipes()) {
            CrucibleAlloyingRecipe r = holder.value();
            if (matchesRecipe(r))
                return r;
        }
        return null;
    }

    private boolean matchesRecipe(CrucibleAlloyingRecipe recipe) {
        List<SizedFluidIngredient> fReqs = recipe.fluidIngredients();
        if (!fReqs.isEmpty()) {
            SizedFluidIngredient freq = fReqs.get(0);
            if (!freq.test(tank.getFluid()) || tank.getFluidAmount() < freq.amount())
                return false;
        }

        int[] counts = new int[INPUT_SLOTS];
        for (int i = 0; i < INPUT_SLOTS; i++)
            counts[i] = inputInv.getStackInSlot(i).getCount();

        for (Ingredient ing : recipe.itemIngredients()) {
            boolean matched = false;
            for (int i = 0; i < INPUT_SLOTS; i++) {
                if (counts[i] > 0 && ing.test(inputInv.getStackInSlot(i))) {
                    counts[i]--;
                    matched = true;
                    break;
                }
            }
            if (!matched)
                return false;
        }
        return true;
    }

    private void consumeInputs(CrucibleAlloyingRecipe recipe) {
        List<SizedFluidIngredient> fReqs = recipe.fluidIngredients();
        if (!fReqs.isEmpty())
            tank.drain(fReqs.get(0).amount(), IFluidHandler.FluidAction.EXECUTE);

        for (Ingredient ing : recipe.itemIngredients()) {
            for (int i = 0; i < INPUT_SLOTS; i++) {
                ItemStack s = inputInv.getStackInSlot(i);
                if (!s.isEmpty() && ing.test(s)) {
                    inputInv.extractItem(i, 1, false);
                    break;
                }
            }
        }
    }

    private boolean canFitOutputs(List<ItemStack> results) {
        ItemStackHandler copy = new ItemStackHandler(OUTPUT_SLOTS);
        for (int i = 0; i < OUTPUT_SLOTS; i++)
            copy.setStackInSlot(i, outputInv.getStackInSlot(i).copy());
        for (ItemStack res : results) {
            ItemStack rem = ItemHandlerHelper.insertItemStacked(copy, res.copy(), false);
            if (!rem.isEmpty())
                return false;
        }
        return true;
    }

    private void insertOutputs(List<ItemStack> results) {
        for (ItemStack res : results)
            ItemHandlerHelper.insertItemStacked(outputInv, res.copy(), false);
    }

    public ItemInteractionResult interact(Player player, InteractionHand hand, ItemStack held) {
        if (FluidUtil.interactWithFluidHandler(player, hand, tank))
            return ItemInteractionResult.SUCCESS;

        if (!held.isEmpty() && isValidInput(held)) {
            ItemStack rem = ItemHandlerHelper.insertItemStacked(inputInv, held.copyWithCount(1), false);
            if (rem.isEmpty()) {
                if (!player.isCreative())
                    held.shrink(1);
                return ItemInteractionResult.SUCCESS;
            }
        }

        if (held.isEmpty() || player.isShiftKeyDown()) {
            for (int i = 0; i < OUTPUT_SLOTS; i++) {
                ItemStack out = outputInv.extractItem(i, 64, false);
                if (!out.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(out);
                    return ItemInteractionResult.SUCCESS;
                }
            }
            if (player.isShiftKeyDown()) {
                for (int i = 0; i < INPUT_SLOTS; i++) {
                    ItemStack in = inputInv.extractItem(i, 64, false);
                    if (!in.isEmpty()) {
                        player.getInventory().placeItemBackInInventory(in);
                        return ItemInteractionResult.SUCCESS;
                    }
                }
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private boolean isValidInput(ItemStack stack) {
        for (RecipeHolder<CrucibleAlloyingRecipe> holder : recipes()) {
            for (Ingredient ing : holder.value().itemIngredients()) {
                if (ing.test(stack))
                    return true;
            }
        }
        return false;
    }

    public void dropContents() {
        if (level == null || level.isClientSide)
            return;
        for (int i = 0; i < INPUT_SLOTS; i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), inputInv.getStackInSlot(i));
        for (int i = 0; i < OUTPUT_SLOTS; i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), outputInv.getStackInSlot(i));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Input", inputInv.serializeNBT(registries));
        tag.put("Output", outputInv.serializeNBT(registries));
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putFloat("Progress", progress);
        tag.putInt("TotalTime", totalTime);
        tag.putInt("State", state.ordinal());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inputInv.deserializeNBT(registries, tag.getCompound("Input"));
        outputInv.deserializeNBT(registries, tag.getCompound("Output"));
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        progress = tag.getFloat("Progress");
        totalTime = tag.contains("TotalTime") ? tag.getInt("TotalTime") : DEFAULT_TIME;
        int ord = tag.getInt("State");
        State[] vals = State.values();
        state = ord >= 0 && ord < vals.length ? vals[ord] : State.IDLE;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.translatable("createevenmorerecipes.crucible.status." + state.name().toLowerCase())
            .withStyle(state == State.ALLOYING ? ChatFormatting.GREEN
                : state == State.IDLE ? ChatFormatting.GRAY : ChatFormatting.GOLD));
        if (state == State.ALLOYING && totalTime > 0) {
            int pct = Math.min(100, Math.round(100f * progress / totalTime));
            tooltip.add(Component.literal("  " + pct + "%").withStyle(ChatFormatting.AQUA));
        }
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    private class CrucibleItems implements IItemHandler {
        @Override
        public int getSlots() {
            return INPUT_SLOTS + OUTPUT_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < INPUT_SLOTS ? inputInv.getStackInSlot(slot) : outputInv.getStackInSlot(slot - INPUT_SLOTS);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= INPUT_SLOTS || !isValidInput(stack))
                return stack;
            return inputInv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < INPUT_SLOTS)
                return ItemStack.EMPTY;
            return outputInv.extractItem(slot - INPUT_SLOTS, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < INPUT_SLOTS && isValidInput(stack);
        }
    }
}
