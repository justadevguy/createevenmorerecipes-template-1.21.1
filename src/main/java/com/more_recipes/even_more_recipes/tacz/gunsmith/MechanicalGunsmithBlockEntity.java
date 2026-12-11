package com.more_recipes.even_more_recipes.tacz.gunsmith;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.tacz.TaczCompat;
import com.more_recipes.even_more_recipes.lubrication.LubricatedMachine;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.tacz.guns.crafting.GunSmithTableIngredient;
import com.tacz.guns.crafting.GunSmithTableRecipe;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Mechanical Gunsmith: crafts a TaCZ Gun Smith Table recipe automatically.
 *
 * The filter slot on top holds what to make (a gun, ammo or attachment); every Gun Smith Table recipe whose
 * result is that item is a candidate (so recipes from any gun pack work). Belts, funnels, hoppers and chutes
 * insert materials, but only ones a candidate recipe uses, and at most {@link #BUFFERED_CRAFTS} crafts' worth.
 * A craft takes {@link #WORK_PER_CRAFT} / RPM ticks. Results go to an output buffer that funnels and hoppers
 * can pull from, or that an empty-handed click empties.
 */
public class MechanicalGunsmithBlockEntity extends KineticBlockEntity implements LubricatedMachine {

    public static final int INPUT_SLOTS = 12;
    public static final int OUTPUT_SLOTS = 9;
    /** Ticks per craft times RPM: 400 ticks (20 s) at 16 RPM, 25 ticks at 256 RPM. */
    public static final int WORK_PER_CRAFT = 6400;
    /** How many crafts' worth of each material the machine accepts. */
    public static final int BUFFERED_CRAFTS = 2;
    /** Stress per RPM (same as Create's Mechanical Press). */
    public static final double STRESS_IMPACT = 8;

    public final ItemStackHandler inputInv = new ItemStackHandler(INPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            inventoryChanged();
        }
    };
    public final ItemStackHandler outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            inventoryChanged();
        }
    };
    public final IItemHandler capability = new GunsmithInventory();

    private FilteringBehaviour filtering;
    private float progress;
    private boolean syncPending;

    /** Recipes that make the filter item, cached until the filter or the recipe set changes. */
    private @Nullable List<GunSmithTableRecipe> candidates;
    private @Nullable RecipeManager candidatesFrom;

    public MechanicalGunsmithBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<MechanicalGunsmithBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.capability);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
            .withCallback(filter -> {
                candidates = null;
                progress = 0;
            });
        behaviours.add(filtering);
        // A belt ending at the machine feeds it (through the item capability, so the same limits apply).
        behaviours.add(new DirectBeltInputBehaviour(this));
        super.addBehaviours(behaviours);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (syncPending) {
            syncPending = false;
            sendData();
        }

        float speed = Math.abs(getSpeed());
        GunSmithTableRecipe recipe = speed == 0 ? null : readyRecipe();
        if (recipe == null) {
            progress = 0;
            return;
        }
        progress += speed * Lubrications.speedFactor(this) * speedMultiplier();
        if (progress >= WORK_PER_CRAFT) {
            progress = 0;
            craft(recipe);
        }
    }

    /** Crafting speed factor (the Compressed Mechanical Gunsmith overrides it). */
    protected float speedMultiplier() {
        return 1;
    }

    /** How many crafts' worth of each material is accepted. */
    protected int bufferedCrafts() {
        return BUFFERED_CRAFTS;
    }

    /** The recipes that make the filter item (empty if the filter is empty). */
    public List<GunSmithTableRecipe> candidates() {
        if (level == null)
            return List.of();
        RecipeManager recipes = level.getRecipeManager();
        if (candidates == null || candidatesFrom != recipes) {
            ItemStack filter = filtering.getFilter();
            candidatesFrom = recipes;
            candidates = filter.isEmpty() ? List.of() : TaczCompat.gunsmithRecipes(level).stream()
                .filter(recipe -> TaczCompat.sameKind(TaczCompat.output(recipe, level.registryAccess()), filter))
                .toList();
        }
        return candidates;
    }

    /** The first candidate recipe whose materials are all here and whose result fits in the output. */
    private @Nullable GunSmithTableRecipe readyRecipe() {
        for (GunSmithTableRecipe recipe : candidates())
            if (missing(recipe).isEmpty() && outputFits(TaczCompat.output(recipe, level.registryAccess())))
                return recipe;
        return null;
    }

    private boolean outputFits(ItemStack result) {
        if (result.isEmpty())
            return false;
        return ItemHandlerHelper.insertItemStacked(outputInv, result.copy(), true).isEmpty();
    }

    private void craft(GunSmithTableRecipe recipe) {
        List<ItemStack> remainders = new ArrayList<>();
        for (GunSmithTableIngredient ingredient : recipe.getInputs()) {
            int needed = ingredient.getCount();
            for (int slot = 0; slot < inputInv.getSlots() && needed > 0; slot++) {
                ItemStack stack = inputInv.getStackInSlot(slot);
                if (stack.isEmpty() || !ingredient.getIngredient().test(stack))
                    continue;
                int taken = Math.min(needed, stack.getCount());
                ItemStack remainder = stack.getCraftingRemainingItem();
                if (!remainder.isEmpty())
                    remainders.add(remainder.copyWithCount(remainder.getCount() * taken));
                inputInv.extractItem(slot, taken, false);
                needed -= taken;
            }
        }
        ItemHandlerHelper.insertItemStacked(outputInv, TaczCompat.output(recipe, level.registryAccess()).copy(), false);
        for (ItemStack remainder : remainders)
            ItemHandlerHelper.insertItemStacked(outputInv, remainder, false);
    }

    /** Materials of a recipe that aren't in the input buffer yet: (ingredient, amount still needed). */
    public List<Missing> missing(GunSmithTableRecipe recipe) {
        List<Missing> missing = new ArrayList<>();
        for (GunSmithTableIngredient ingredient : recipe.getInputs()) {
            int have = countMatching(ingredient);
            if (have < ingredient.getCount())
                missing.add(new Missing(ingredient, ingredient.getCount() - have));
        }
        return missing;
    }

    public record Missing(GunSmithTableIngredient ingredient, int amount) {}

    private int countMatching(GunSmithTableIngredient ingredient) {
        int count = 0;
        for (int slot = 0; slot < inputInv.getSlots(); slot++) {
            ItemStack stack = inputInv.getStackInSlot(slot);
            if (!stack.isEmpty() && ingredient.getIngredient().test(stack))
                count += stack.getCount();
        }
        return count;
    }

    /** How many more of this item the input buffer takes: up to BUFFERED_CRAFTS crafts of the recipe that uses most. */
    private int acceptable(ItemStack stack) {
        int limit = 0;
        for (GunSmithTableRecipe recipe : candidates())
            for (GunSmithTableIngredient ingredient : recipe.getInputs())
                if (ingredient.getIngredient().test(stack))
                    limit = Math.max(limit, ingredient.getCount() * bufferedCrafts());
        if (limit == 0)
            return 0;
        int held = 0;
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (ItemStack.isSameItemSameComponents(inputInv.getStackInSlot(slot), stack))
                held += inputInv.getStackInSlot(slot).getCount();
        return Math.max(0, limit - held);
    }

    private void inventoryChanged() {
        setChanged();
        syncPending = true;
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inputInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Input", inputInv.serializeNBT(registries));
        compound.put("Output", outputInv.serializeNBT(registries));
        compound.putFloat("Progress", progress);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        inputInv.deserializeNBT(registries, compound.getCompound("Input"));
        outputInv.deserializeNBT(registries, compound.getCompound("Output"));
        progress = compound.getFloat("Progress");
        super.read(compound, registries, clientPacket);
    }

    /** Goggles: what it's making and which materials are still missing, then Create's kinetic stats. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable(getBlockState().getBlock().getDescriptionId())));
        ItemStack filter = filtering.getFilter();
        List<GunSmithTableRecipe> recipes = candidates();
        if (filter.isEmpty()) {
            tooltip.add(line(Component.translatable("createevenmorerecipes.gunsmith.no_filter"), ChatFormatting.GRAY));
        } else if (recipes.isEmpty()) {
            tooltip.add(line(Component.translatable("createevenmorerecipes.gunsmith.no_recipe", filter.getHoverName()), ChatFormatting.RED));
        } else {
            tooltip.add(line(Component.translatable("createevenmorerecipes.gunsmith.crafting", filter.getHoverName()), ChatFormatting.GRAY));
            // Show what the closest recipe (fewest missing materials) still needs.
            List<Missing> best = null;
            for (GunSmithTableRecipe recipe : recipes) {
                List<Missing> missing = missing(recipe);
                if (best == null || missing.size() < best.size())
                    best = missing;
            }
            if (best.isEmpty()) {
                tooltip.add(line(Component.translatable("createevenmorerecipes.gunsmith.ready"), ChatFormatting.GREEN));
            } else {
                tooltip.add(line(Component.translatable("createevenmorerecipes.gunsmith.needs"), ChatFormatting.GOLD));
                for (Missing m : best) {
                    ItemStack[] options = m.ingredient().getIngredient().getItems();
                    Component name = options.length > 0 ? options[0].getHoverName() : Component.literal("?");
                    tooltip.add(Component.literal("      " + m.amount() + " x ").append(name).withStyle(ChatFormatting.DARK_GRAY));
                }
            }
        }
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    /** Inputs (insert only, limited to what the recipe uses) followed by outputs (extract only). */
    private class GunsmithInventory extends CombinedInvWrapper {

        GunsmithInventory() {
            super(inputInv, outputInv);
        }

        private boolean isOutput(int slot) {
            return getHandlerFromIndex(getIndexForSlot(slot)) == outputInv;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !isOutput(slot) && acceptable(stack) > 0 && super.isItemValid(slot, stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || isOutput(slot))
                return stack;
            int allowed = Math.min(stack.getCount(), acceptable(stack));
            if (allowed <= 0)
                return stack;
            ItemStack leftover = super.insertItem(slot, stack.copyWithCount(allowed), simulate);
            return stack.copyWithCount(stack.getCount() - allowed + leftover.getCount());
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!isOutput(slot))
                return ItemStack.EMPTY;
            return super.extractItem(slot, amount, simulate);
        }
    }
}
