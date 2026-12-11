package com.more_recipes.even_more_recipes.revolution.cast_iron;

import java.util.List;
import java.util.Optional;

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
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Hydraulic Drop Hammer BE: processes up to 4 items per strike when pressurized with fluid (Water/Oil).
 */
public class HydraulicHammerBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 12.0;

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
    private final SmartFluidTank hydraulicFluid = new SmartFluidTank(2000, f -> {
        setChanged();
        sendData();
    });

    private float progress;
    private int cachedSlot = -1;
    private ItemStack cachedInput = ItemStack.EMPTY;
    private Optional<PressingRecipe> cachedRecipe = Optional.empty();

    public HydraulicHammerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler getItemHandler(Direction side) {
        return combined;
    }

    public IFluidHandler getFluidHandler(Direction side) {
        return hydraulicFluid;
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
        int activeSlot = findActiveSlot();
        Optional<PressingRecipe> recipeOpt = activeSlot >= 0 ? cachedRecipe : Optional.empty();
        if (activeSlot < 0 || recipeOpt.isEmpty()) {
            progress = 0;
            return;
        }
        boolean pressurized = hydraulicFluid.getFluidAmount() >= 20;
        progress += (speed / 20f) * (pressurized ? 1.75f : 1.0f);
        if (progress >= 25f) {
            progress = 0;
            int batch = pressurized ? Math.min(4, input.getStackInSlot(activeSlot).getCount()) : 1;
            PressingRecipe recipe = recipeOpt.get();
            for (int b = 0; b < batch; b++) {
                List<ItemStack> results = recipe.rollResults(level.random);
                boolean fits = true;
                for (ItemStack res : results) {
                    if (!ItemHandlerHelper.insertItemStacked(output, res.copy(), true).isEmpty()) {
                        fits = false;
                        break;
                    }
                }
                if (!fits) {
                    break;
                }
                input.extractItem(activeSlot, 1, false);
                for (ItemStack res : results) {
                    ItemHandlerHelper.insertItemStacked(output, res.copy(), false);
                }
            }
            if (pressurized) {
                hydraulicFluid.drain(20, IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    private int findActiveSlot() {
        if (cachedSlot >= 0 && cachedSlot < input.getSlots()) {
            ItemStack in = input.getStackInSlot(cachedSlot);
            if (!in.isEmpty() && ItemStack.isSameItemSameComponents(in, cachedInput) && cachedRecipe.isPresent()) {
                return cachedSlot;
            }
        }
        for (int i = 0; i < input.getSlots(); i++) {
            ItemStack in = input.getStackInSlot(i);
            if (!in.isEmpty()) {
                var opt = level.getRecipeManager().getRecipeFor(AllRecipeTypes.PRESSING.getType(), new SingleRecipeInput(in), level);
                if (opt.isPresent() && opt.get().value() instanceof PressingRecipe pr) {
                    cachedSlot = i;
                    cachedInput = in.copyWithCount(1);
                    cachedRecipe = Optional.of(pr);
                    return i;
                }
            }
        }
        cachedSlot = -1;
        cachedInput = ItemStack.EMPTY;
        cachedRecipe = Optional.empty();
        return -1;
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
        tag.put("Fluid", hydraulicFluid.writeToNBT(registries, new CompoundTag()));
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
        if (tag.contains("Fluid")) {
            hydraulicFluid.readFromNBT(registries, tag.getCompound("Fluid"));
        }
        progress = tag.getFloat("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("  Hydraulic Fluid: " + hydraulicFluid.getFluidAmount() + " / 2000 mB")
            .withStyle(ChatFormatting.AQUA));
        return true;
    }
}
