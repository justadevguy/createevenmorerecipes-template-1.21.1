package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import java.util.List;

import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.fan.processing.SplashingRecipe;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Calloy Ore Washer BE: 1 input slot, 9 output slots, 2000 mB water tank.
 * Consumes 50 mB water per splashing recipe at 1.5x speed (no extra metal).
 */
public class CalloyOreWasherBlockEntity extends KineticBlockEntity implements IHaveGoggleInformation {

    public static final double STRESS_IMPACT = 4.0;
    public static final int TANK_CAPACITY = 2000;
    public static final int WATER_COST = 50;
    public static final int PROCESS_TIME = 100;

    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    public final FluidTank waterTank;
    private final IItemHandler itemHandler = new WasherItems();
    private final IFluidHandler fluidHandler;
    private float progress;

    public CalloyOreWasherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inputInv = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                notifyUpdate();
            }
        };
        outputInv = new ItemStackHandler(9) {
            @Override
            protected void onContentsChanged(int slot) {
                notifyUpdate();
            }
        };
        waterTank = new FluidTank(TANK_CAPACITY, s -> s.getFluid().isSame(Fluids.WATER)) {
            @Override
            protected void onContentsChanged() {
                notifyUpdate();
            }
        };
        fluidHandler = OneTankFluidHandler.fillOnly(waterTank, TANK_CAPACITY, stack -> stack.getFluid().isSame(Fluids.WATER));
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(new DirectBeltInputBehaviour(this).onlyInsertWhen(side -> true));
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        ItemStack in = inputInv.getStackInSlot(0);
        if (in.isEmpty() || Math.abs(getSpeed()) < 8f || waterTank.getFluidAmount() < WATER_COST) {
            progress = 0;
            return;
        }

        SplashingRecipe recipe = findRecipe(in);
        if (recipe == null) {
            progress = 0;
            return;
        }

        List<ItemStack> results = recipe.rollResults(level.random);
        if (!canFitOutputs(results))
            return;

        progress += Math.abs(getSpeed()) / 16f * 1.5f;
        if (progress >= PROCESS_TIME) {
            progress = 0;
            inputInv.extractItem(0, 1, false);
            waterTank.drain(WATER_COST, IFluidHandler.FluidAction.EXECUTE);
            for (ItemStack res : results)
                ItemHandlerHelper.insertItemStacked(outputInv, res.copy(), false);
            level.playSound(null, worldPosition, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.3f, 1.2f);
            notifyUpdate();
        }
    }

    private @Nullable SplashingRecipe findRecipe(ItemStack stack) {
        if (level == null)
            return null;
        SingleRecipeInput input = new SingleRecipeInput(stack);
        net.minecraft.world.item.crafting.RecipeType<SplashingRecipe> type = AllRecipeTypes.SPLASHING.getType();
        for (RecipeHolder<SplashingRecipe> holder : level.getRecipeManager().getAllRecipesFor(type)) {
            if (holder.value().matches(input, level))
                return holder.value();
        }
        return null;
    }

    private boolean canFitOutputs(List<ItemStack> results) {
        ItemStackHandler copy = new ItemStackHandler(9);
        for (int i = 0; i < 9; i++)
            copy.setStackInSlot(i, outputInv.getStackInSlot(i).copy());
        for (ItemStack res : results) {
            if (!ItemHandlerHelper.insertItemStacked(copy, res.copy(), false).isEmpty())
                return false;
        }
        return true;
    }

    public ItemInteractionResult interact(Player player, ItemStack held) {
        if (findRecipe(held) != null) {
            ItemStack rem = ItemHandlerHelper.insertItemStacked(inputInv, held.copyWithCount(1), false);
            if (rem.isEmpty()) {
                if (!player.isCreative())
                    held.shrink(1);
                return ItemInteractionResult.SUCCESS;
            }
        }
        for (int i = 0; i < 9; i++) {
            ItemStack out = outputInv.extractItem(i, 64, false);
            if (!out.isEmpty()) {
                player.getInventory().placeItemBackInInventory(out);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public void dropContents() {
        if (level == null || level.isClientSide)
            return;
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), inputInv.getStackInSlot(0));
        for (int i = 0; i < 9; i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), outputInv.getStackInSlot(i));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Input", inputInv.serializeNBT(registries));
        tag.put("Output", outputInv.serializeNBT(registries));
        tag.put("Water", waterTank.writeToNBT(registries, new CompoundTag()));
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inputInv.deserializeNBT(registries, tag.getCompound("Input"));
        outputInv.deserializeNBT(registries, tag.getCompound("Output"));
        waterTank.readFromNBT(registries, tag.getCompound("Water"));
        progress = tag.getFloat("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (progress > 0) {
            int pct = Math.min(100, Math.round(100f * progress / PROCESS_TIME));
            tooltip.add(Component.literal("  Washing: " + pct + "%").withStyle(ChatFormatting.AQUA));
        }
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    private class WasherItems implements IItemHandler {
        @Override public int getSlots() { return 10; }
        @Override public ItemStack getStackInSlot(int slot) { return slot == 0 ? inputInv.getStackInSlot(0) : outputInv.getStackInSlot(slot - 1); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean sim) { return slot == 0 ? inputInv.insertItem(0, stack, sim) : stack; }
        @Override public ItemStack extractItem(int slot, int amount, boolean sim) { return slot == 0 ? ItemStack.EMPTY : outputInv.extractItem(slot - 1, amount, sim); }
        @Override public int getSlotLimit(int slot) { return 64; }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slot == 0; }
    }
}
