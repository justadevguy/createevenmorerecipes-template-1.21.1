package com.more_recipes.even_more_recipes.revolution.bronze;

import java.util.List;
import java.util.Optional;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.crusher.AbstractCrushingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Bronze-tier Cone Crusher BE: processes Create crushing/milling recipes in bulk (up to 4 items/cycle).
 * Fineness setting (1=Coarse, 2=Standard, 3=Fine) trades batch size for speed.
 */
public class ConeCrusherBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 8.0;

    private final ItemStackHandler input = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final ItemStackHandler output = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final IItemHandler combinedHandler = new CombinedInvWrapper(input, output) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? input.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot > 0 ? output.extractItem(slot - 1, amount, simulate) : ItemStack.EMPTY;
        }
    };

    private ScrollValueBehaviour fineness;
    private float progress;

    public ConeCrusherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        fineness = new ScrollValueBehaviour(
            Component.translatable("createevenmorerecipes.cone_crusher.fineness"),
            this,
            new CenteredSideValueBoxTransform((state, dir) -> dir.getAxis().isHorizontal())
        );
        fineness.between(1, 3);
        fineness.value = 2;
        behaviours.add(fineness);
    }

    public IItemHandler getItemHandler(Direction side) {
        return combinedHandler;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        float speed = Math.abs(getSpeed());
        if (speed < 1f || isOverStressed()) {
            return;
        }
        ItemStack in = input.getStackInSlot(0);
        if (in.isEmpty()) {
            progress = 0;
            return;
        }
        Optional<AbstractCrushingRecipe> recipeOpt = findRecipe(in);
        if (recipeOpt.isEmpty()) {
            progress = 0;
            return;
        }
        AbstractCrushingRecipe recipe = recipeOpt.get();
        int setting = fineness != null ? fineness.getValue() : 2;
        float speedFactor = (speed / 32f) * (setting == 1 ? 1.5f : setting == 3 ? 0.85f : 1.15f);
        progress += speedFactor;
        int targetTime = Math.max(10, recipe.getProcessingDuration());
        if (progress >= targetTime) {
            progress = 0;
            int batch = Math.min(in.getCount(), setting == 1 ? 4 : setting == 2 ? 2 : 1);
            for (int i = 0; i < batch; i++) {
                if (!tryProcessOne(recipe)) {
                    break;
                }
                input.extractItem(0, 1, false);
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

    private boolean tryProcessOne(AbstractCrushingRecipe recipe) {
        if (level == null) {
            return false;
        }
        List<ProcessingOutput> results = recipe.getRollableResults();
        for (ProcessingOutput po : results) {
            ItemStack rolled = po.rollOutput(level.random);
            if (!rolled.isEmpty()) {
                ItemStack rem = ItemHandlerHelper.insertItemStacked(output, rolled.copy(), true);
                if (!rem.isEmpty()) {
                    return false;
                }
            }
        }
        for (ProcessingOutput po : results) {
            ItemStack rolled = po.rollOutput(level.random);
            if (!rolled.isEmpty()) {
                ItemHandlerHelper.insertItemStacked(output, rolled.copy(), false);
            }
        }
        return true;
    }

    public void insertFromPlayer(Player player, InteractionHand hand, ItemStack stack) {
        ItemStack rem = input.insertItem(0, stack.copy(), false);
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
        ItemStack in = input.extractItem(0, 64, false);
        if (!in.isEmpty()) {
            player.getInventory().placeItemBackInInventory(in);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Input", input.serializeNBT(registries));
        tag.put("Output", output.serializeNBT(registries));
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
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
        ItemStack in = input.getStackInSlot(0);
        if (!in.isEmpty()) {
            tooltip.add(Component.literal("  Input: " + in.getCount() + "x " + in.getHoverName().getString())
                .withStyle(ChatFormatting.GRAY));
        }
        return true;
    }
}
