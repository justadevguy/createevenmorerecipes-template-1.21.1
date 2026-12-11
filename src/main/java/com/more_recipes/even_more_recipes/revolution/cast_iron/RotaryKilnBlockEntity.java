package com.more_recipes.even_more_recipes.revolution.cast_iron;

import java.util.List;
import java.util.Optional;

import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.recipe.HeatCondition;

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
 * Rotary Kiln BE: processes blasting/smelting recipes continuously when heated from below.
 * Never consumes Blazesteel Blend/Crystal (Blazesteel gate). Up to 2 Rotary Kiln Drums boost speed.
 */
public class RotaryKilnBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 10.0;

    private final ItemStackHandler input = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final ItemStackHandler output = new ItemStackHandler(4) {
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

    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private int drums;
    private boolean scanRequested = true;
    private int scanTimer;
    private float progress;

    public RotaryKilnBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void requestScan() {
        scanRequested = true;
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
        if (scanRequested || ++scanTimer >= 20) {
            scanTimer = 0;
            scanRequested = false;
            heat = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
            drums = countDrums();
        }
        float speed = Math.abs(getSpeed());
        if (speed < 1f || isOverStressed() || !heat.satisfies(HeatCondition.HEATED)) {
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
        float heatMult = heat.satisfies(HeatCondition.SUPERHEATED) ? 2.0f : 1.0f;
        float drumMult = 1.0f + 0.5f * drums;
        progress += (speed / 32f) * heatMult * drumMult;
        if (progress >= 40f) {
            if (!ItemHandlerHelper.insertItemStacked(output, result.copy(), true).isEmpty()) {
                return;
            }
            progress = 0;
            input.extractItem(activeSlot, 1, false);
            ItemHandlerHelper.insertItemStacked(output, result.copy(), false);
        }
    }

    private int countDrums() {
        if (level == null) {
            return 0;
        }
        Direction facing = getBlockState().getValue(RotaryKilnBlock.HORIZONTAL_FACING);
        int count = 0;
        for (int i = 1; i <= 2; i++) {
            if (level.getBlockState(worldPosition.relative(facing, i)).is(CastIronMachines.ROTARY_KILN_DRUM.get())) {
                count++;
            } else {
                break;
            }
        }
        return count;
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
        tag.putInt("Drums", drums);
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
        drums = tag.getInt("Drums");
        progress = tag.getFloat("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("  Kiln Drums: " + drums + " / 2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  Heat: " + (heat.satisfies(HeatCondition.HEATED) ? "Heated" : "Needs Heat"))
            .withStyle(heat.satisfies(HeatCondition.HEATED) ? ChatFormatting.GOLD : ChatFormatting.RED));
        return true;
    }
}
