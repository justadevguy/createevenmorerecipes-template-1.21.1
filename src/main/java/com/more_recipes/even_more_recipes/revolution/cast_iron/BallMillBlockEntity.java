package com.more_recipes.even_more_recipes.revolution.cast_iron;

import java.util.List;
import java.util.Optional;

import com.more_recipes.even_more_recipes.util.SyncedItemHandler;
import com.more_recipes.even_more_recipes.revolution.RevolutionItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.crusher.AbstractCrushingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;

import com.more_recipes.even_more_recipes.revolution.ManualMachine;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Ball Mill BE: requires Cast Iron or Steel Grinding Balls in its media slot to grind crushing/milling recipes
 * at 1.5x (Cast Iron) or 2.0x (Steel) speed.
 */
public class BallMillBlockEntity extends KineticBlockEntity implements ManualMachine {

    public static final double STRESS_IMPACT = 8.0;

    private final ItemStackHandler media = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isMedia(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final ItemStackHandler input = new SyncedItemHandler(1, this);
    private final ItemStackHandler output = new SyncedItemHandler(4, this);
    private final IItemHandler combined = new CombinedInvWrapper(media, input, output) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot == 0) {
                return media.insertItem(0, stack, simulate);
            }
            if (slot == 1) {
                return input.insertItem(0, stack, simulate);
            }
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= 2 ? output.extractItem(slot - 2, amount, simulate) : ItemStack.EMPTY;
        }
    };

    private float progress;

    public BallMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler getItemHandler(Direction side) {
        return combined;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        float speed = Math.abs(getSpeed());
        ItemStack balls = media.getStackInSlot(0);
        ItemStack in = input.getStackInSlot(0);
        if (speed < 1f || isOverStressed() || balls.isEmpty() || in.isEmpty()) {
            progress = 0;
            return;
        }
        Optional<AbstractCrushingRecipe> recipeOpt = findRecipe(in);
        if (recipeOpt.isEmpty()) {
            progress = 0;
            return;
        }
        progress += (speed / 24f) * mediaMultiplier(balls);
        AbstractCrushingRecipe recipe = recipeOpt.get();
        int targetTime = Math.max(10, recipe.getProcessingDuration());
        if (progress >= targetTime) {
            for (int run = 0; run < batch() && !media.getStackInSlot(0).isEmpty(); run++) {
                if (!grind()) {
                    return;
                }
            }
        }
    }

    /** One item of the input slot; false when there is nothing to grind or no room. */
    private boolean grind() {
            ItemStack balls = media.getStackInSlot(0);
            Optional<AbstractCrushingRecipe> found = input.getStackInSlot(0).isEmpty()
                ? Optional.empty() : findRecipe(input.getStackInSlot(0));
            if (found.isEmpty()) {
                return false;
            }
            AbstractCrushingRecipe recipe = found.get();
            List<ProcessingOutput> results = recipe.getRollableResults();
            for (ProcessingOutput po : results) {
                ItemStack rolled = po.rollOutput(level.random);
                if (!rolled.isEmpty() && !ItemHandlerHelper.insertItemStacked(output, rolled.copy(), true).isEmpty()) {
                    return false;
                }
            }
            progress = 0;
            input.extractItem(0, 1, false);
            for (ProcessingOutput po : results) {
                ItemStack rolled = po.rollOutput(level.random);
                if (!rolled.isEmpty()) {
                    ItemHandlerHelper.insertItemStacked(output, rolled.copy(), false);
                }
            }
            wear(balls);
            return true;
    }

    protected boolean isMedia(ItemStack stack) {
        return stack.is(RevolutionItems.CAST_IRON_BALLS.get()) || stack.is(RevolutionItems.STEEL_BALLS.get());
    }

    protected float mediaMultiplier(ItemStack balls) {
        return balls.is(RevolutionItems.STEEL_BALLS.get()) ? 2.0f : 1.5f;
    }

    /** Items ground per cycle. */
    protected int batch() {
        return 1;
    }

    protected void wear(ItemStack balls) {
        if (balls.isDamageableItem()) {
            balls.setDamageValue(balls.getDamageValue() + 1);
            if (balls.getDamageValue() >= balls.getMaxDamage()) {
                media.setStackInSlot(0, ItemStack.EMPTY);
            }
        }
    }

    private Optional<AbstractCrushingRecipe> findRecipe(ItemStack stack) {
        if (level == null) {
            return Optional.empty();
        }
        RecipeInput ri = new SingleRecipeInput(stack);
        var crushing = level.getRecipeManager().getRecipeFor(AllRecipeTypes.CRUSHING.getType(), ri, level);
        if (crushing.isPresent() && crushing.get().value() instanceof AbstractCrushingRecipe cr) {
            return Optional.of(cr);
        }
        var milling = level.getRecipeManager().getRecipeFor(AllRecipeTypes.MILLING.getType(), ri, level);
        if (milling.isPresent() && milling.get().value() instanceof AbstractCrushingRecipe mr) {
            return Optional.of(mr);
        }
        return Optional.empty();
    }

    public void insertFromPlayer(Player player, InteractionHand hand, ItemStack stack) {
        ItemStack rem = media.isItemValid(0, stack)
            ? media.insertItem(0, stack.copy(), false)
            : input.insertItem(0, stack.copy(), false);
        if (!player.isCreative()) {
            player.setItemInHand(hand, rem);
        }
    }

    public void extractToPlayer(Player player) {
        for (int i = 0; i < output.getSlots(); i++) {
            ItemStack extracted = output.extractItem(i, 64, false);
            if (!extracted.isEmpty()) {
                player.getInventory().placeItemBackInInventory(extracted);
                return;
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Media", media.serializeNBT(registries));
        tag.put("Input", input.serializeNBT(registries));
        tag.put("Output", output.serializeNBT(registries));
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Media")) {
            media.deserializeNBT(registries, tag.getCompound("Media"));
        }
        if (tag.contains("Input")) {
            input.deserializeNBT(registries, tag.getCompound("Input"));
        }
        if (tag.contains("Output")) {
            output.deserializeNBT(registries, tag.getCompound("Output"));
        }
        progress = tag.getFloat("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        ItemStack balls = media.getStackInSlot(0);
        tooltip.add(Component.literal("  Media: " + (balls.isEmpty() ? "None (insert Grinding Balls)" : balls.getHoverName().getString()))
            .withStyle(balls.isEmpty() ? ChatFormatting.RED : ChatFormatting.GREEN));
        return true;
    }
}
