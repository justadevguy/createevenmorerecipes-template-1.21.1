package com.more_recipes.even_more_recipes.compressed_kinetics.millstone;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

/**
 * Create's millstone, {@value #SPEED_MULTIPLIER}x faster, grinding up to {@value #ITEMS_PER_CYCLE} items per cycle
 * instead of one (as long as the results fit in the output slots).
 */
public class CompressedMillstoneBlockEntity extends MillstoneBlockEntity implements CompressedMachine {

    public static final int SPEED_MULTIPLIER = 4;
    public static final int ITEMS_PER_CYCLE = 64;

    public CompressedMillstoneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Create registers the item handler for its own block entity type only. */
    public static <T extends CompressedMillstoneBlockEntity> void registerCapabilities(RegisterCapabilitiesEvent event,
                                                                                         BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, context) -> be.capability);
    }

    @Override
    public boolean isCompressed() {
        return true;
    }

    @Override
    public CompressionTier compressionTier() {
        return CompressionTier.COMPRESSED;
    }

    /** Working speed compared to Create's millstone, at the same RPM. */
    protected int speedMultiplier() {
        return SPEED_MULTIPLIER;
    }

    @Override
    public int getProcessingSpeed() {
        return super.getProcessingSpeed() * speedMultiplier();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        compressionTier().addGoggleLine(tooltip);
        return true;
    }

    @Override
    public void tick() {
        int before = inputInv.getStackInSlot(0).getCount();
        super.tick();
        if (level == null || level.isClientSide)
            return;
        // Create's (private) process() grinds one item when the timer runs out; grind the rest of the batch here.
        int ground = before - inputInv.getStackInSlot(0).getCount();
        if (ground > 0)
            grindMore(ITEMS_PER_CYCLE - ground);
    }

    private void grindMore(int max) {
        RecipeWrapper input = new RecipeWrapper(inputInv);
        Optional<RecipeHolder<MillingRecipe>> holder = AllRecipeTypes.MILLING.find(input, level);
        if (holder.isEmpty())
            return;
        MillingRecipe recipe = holder.get().value();

        boolean changed = false;
        for (int i = 0; i < max; i++) {
            ItemStack stack = inputInv.getStackInSlot(0);
            if (stack.isEmpty() || !recipe.matches(input, level))
                break;
            List<ItemStack> results = new ArrayList<>(recipe.rollResults(level.random));
            ItemStack remainder = stack.getCraftingRemainingItem();
            if (!remainder.isEmpty())
                results.add(remainder);
            if (!fitsInOutput(results))
                break;
            stack.shrink(1);
            inputInv.setStackInSlot(0, stack);
            for (ItemStack result : results)
                ItemHandlerHelper.insertItemStacked(outputInv, result, false);
            changed = true;
        }
        if (changed) {
            sendData();
            setChanged();
        }
    }

    private boolean fitsInOutput(List<ItemStack> results) {
        ItemStackHandler test = new ItemStackHandler(outputInv.getSlots());
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            test.setStackInSlot(slot, outputInv.getStackInSlot(slot).copy());
        for (ItemStack result : results)
            if (!ItemHandlerHelper.insertItemStacked(test, result.copy(), false).isEmpty())
                return false;
        return true;
    }
}
