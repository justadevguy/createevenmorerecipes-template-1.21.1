package com.more_recipes.even_more_recipes.revolution.bronze;

import java.util.List;
import java.util.Optional;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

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
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Rolling Mill BE: continuously rolls ingots into sheets/plates using Create pressing recipes.
 * Optional 1000 mB Coolant tank doubles rolling speed (drains 1 mB per operation).
 */
public class RollingMillBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 6.0;
    public static final int COOLANT_CAPACITY = 1000;

    private final ItemStackHandler input = new ItemStackHandler(1) {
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
            return slot == 0 ? input.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot > 0 ? output.extractItem(slot - 1, amount, simulate) : ItemStack.EMPTY;
        }
    };
    private final SmartFluidTank coolantTank = new SmartFluidTank(COOLANT_CAPACITY, f -> {
        setChanged();
        sendData();
    }) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return stack.getFluid().isSame(IndustryFluids.COOLANT.source().get());
        }
    };

    private float progress;
    private ItemStack cachedInput = ItemStack.EMPTY;
    private Optional<RecipeHolder<PressingRecipe>> cachedRecipe = Optional.empty();

    public RollingMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler getItemHandler(Direction side) {
        return combined;
    }

    public IFluidHandler getFluidHandler(Direction side) {
        return coolantTank;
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
        Optional<RecipeHolder<PressingRecipe>> recipeOpt = lookupRecipe(in);
        if (recipeOpt.isEmpty()) {
            progress = 0;
            return;
        }
        boolean cooled = coolantTank.getFluidAmount() >= 1;
        progress += (speed / 16f) * (cooled ? 2.0f : 1.0f);
        if (progress >= 20f) {
            List<ItemStack> results = recipeOpt.get().value().rollResults(level.random);
            for (ItemStack res : results) {
                if (!ItemHandlerHelper.insertItemStacked(output, res.copy(), true).isEmpty()) {
                    return;
                }
            }
            progress = 0;
            input.extractItem(0, 1, false);
            if (cooled) {
                coolantTank.drain(1, IFluidHandler.FluidAction.EXECUTE);
            }
            for (ItemStack res : results) {
                ItemHandlerHelper.insertItemStacked(output, res.copy(), false);
            }
        }
    }

    private Optional<RecipeHolder<PressingRecipe>> lookupRecipe(ItemStack in) {
        if (!ItemStack.isSameItemSameComponents(in, cachedInput)) {
            cachedInput = in.copyWithCount(1);
            cachedRecipe = level.getRecipeManager()
                .getRecipeFor(AllRecipeTypes.PRESSING.getType(), new SingleRecipeInput(in), level);
        }
        return cachedRecipe;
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
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Input", input.serializeNBT(registries));
        tag.put("Output", output.serializeNBT(registries));
        tag.put("Coolant", coolantTank.writeToNBT(registries, new CompoundTag()));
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
        if (tag.contains("Coolant")) {
            coolantTank.readFromNBT(registries, tag.getCompound("Coolant"));
        }
        progress = tag.getFloat("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("  Coolant: " + coolantTank.getFluidAmount() + " / " + COOLANT_CAPACITY + " mB")
            .withStyle(ChatFormatting.AQUA));
        return true;
    }
}
