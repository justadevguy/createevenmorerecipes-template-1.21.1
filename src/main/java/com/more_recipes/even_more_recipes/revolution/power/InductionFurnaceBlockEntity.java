package com.more_recipes.even_more_recipes.revolution.power;

import java.util.List;
import java.util.Optional;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Induction Arc Furnace BE: smelts/blasts items at high speed using 32 SU/RPM (requires 64+ RPM),
 * with zero fuel items. Never consumes Blazesteel Blend/Crystal (Blazesteel gate).
 */
public class InductionFurnaceBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 32.0;
    public static final float MIN_RPM = 64.0f;

    private final ItemStackHandler input = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final ItemStackHandler output = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final IItemHandler combined = new CombinedInvWrapper(input, output) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < 2 ? input.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= 2 ? output.extractItem(slot - 2, amount, simulate) : ItemStack.EMPTY;
        }
    };

    private float progress;

    public InductionFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        if (speed < MIN_RPM || isOverStressed()) {
            progress = 0;
            return;
        }
        int activeSlot = -1;
        ItemStack result = ItemStack.EMPTY;
        for (int i = 0; i < input.getSlots(); i++) {
            ItemStack in = input.getStackInSlot(i);
            if (!in.isEmpty() && !isBlazesteelBlocked(in)) {
                ItemStack res = findSmeltResult(in);
                if (!res.isEmpty()) {
                    activeSlot = i;
                    result = res;
                    break;
                }
            }
        }
        if (activeSlot < 0) {
            progress = 0;
            return;
        }
        progress += speed / 32f;
        if (progress >= 25f) {
            if (!ItemHandlerHelper.insertItemStacked(output, result.copy(), true).isEmpty()) {
                return;
            }
            progress = 0;
            input.extractItem(activeSlot, 1, false);
            ItemHandlerHelper.insertItemStacked(output, result.copy(), false);
        }
    }

    private boolean isBlazesteelBlocked(ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.contains("blazesteel_blend") || path.contains("blazesteel_crystal");
    }

    private ItemStack findSmeltResult(ItemStack stack) {
        if (level == null) {
            return ItemStack.EMPTY;
        }
        SingleRecipeInput ri = new SingleRecipeInput(stack);
        Optional<RecipeHolder<BlastingRecipe>> blast = level.getRecipeManager().getRecipeFor(RecipeType.BLASTING, ri, level);
        if (blast.isPresent()) {
            return blast.get().value().getResultItem(level.registryAccess());
        }
        Optional<RecipeHolder<SmeltingRecipe>> smelt = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, ri, level);
        return smelt.map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    public void insertFromPlayer(Player player, InteractionHand hand, ItemStack stack) {
        ItemStack rem = ItemHandlerHelper.insertItem(input, stack.copy(), false);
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
        tag.put("Input", input.serializeNBT(registries));
        tag.put("Output", output.serializeNBT(registries));
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Input")) input.deserializeNBT(registries, tag.getCompound("Input"));
        if (tag.contains("Output")) output.deserializeNBT(registries, tag.getCompound("Output"));
        progress = tag.getFloat("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (Math.abs(getSpeed()) < MIN_RPM) {
            tooltip.add(Component.literal("  Requires 64+ RPM").withStyle(ChatFormatting.RED));
        }
        return true;
    }
}
