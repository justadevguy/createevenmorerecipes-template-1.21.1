package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;

import com.more_recipes.even_more_recipes.nature.FertilizerItem;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrums;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Fertilizer Spreader: flings fertilizer from its nine-slot store onto every plant in its area that Bone Meal still
 * helps. It spends the weakest fertilizer first (Bone Meal 1 step, Rich Compost 2, then Basic 3, Nitrate 4, Phosphate 5,
 * Guano 6), so Guano is only used when nothing else is stored. Each plant fed is one job. Item capability: insert only.
 */
public class FertilizerSpreaderBlockEntity extends CropAreaBlockEntity {

    private final IItemHandler outside = restricted(inventory, true, false);

    public FertilizerSpreaderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    /** Bone Meal applications of an item, 0 if it is no fertilizer this machine takes. */
    public static int stepsOf(ItemStack stack) {
        if (stack.getItem() instanceof FertilizerItem fertilizer)
            return fertilizer.steps();
        if (stack.is(Items.BONE_MEAL))
            return 1;
        if (stack.is(ComposterDrums.RICH_COMPOST.get()))
            return 2;
        return 0;
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        return stepsOf(stack) > 0;
    }

    @Override
    public IItemHandler handler() {
        return outside;
    }

    /** The slot holding the weakest fertilizer, or -1. */
    private int weakestSlot() {
        int best = -1, bestSteps = Integer.MAX_VALUE;
        for (int i = 0; i < inventory.getSlots(); i++) {
            int steps = stepsOf(inventory.getStackInSlot(i));
            if (steps > 0 && steps < bestSteps) {
                best = i;
                bestSteps = steps;
            }
        }
        return best;
    }

    @Override
    protected void pass(ServerLevel server, int radius, int actions) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int done = 0;
        for (int dy = 0; dy >= -DEPTH && done < actions; dy--)
            for (int dx = -radius; dx <= radius && done < actions; dx++)
                for (int dz = -radius; dz <= radius && done < actions; dz++) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (!server.isLoaded(pos) || !FertilizerItem.canApply(server, pos))
                        continue;
                    int slot = weakestSlot();
                    if (slot < 0)
                        return;
                    ItemStack stack = inventory.getStackInSlot(slot);
                    if (FertilizerItem.applyAt(server, pos.immutable(), stack, stepsOf(stack), null)) {
                        inventory.setStackInSlot(slot, stack);
                        done++;
                    }
                }
        if (done > 0)
            server.playSound(null, worldPosition, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 0.6f, 1.0f);
    }

    @Override
    protected void extraGoggleLines(List<Component> tooltip) {
        int items = 0;
        for (int i = 0; i < inventory.getSlots(); i++)
            if (stepsOf(inventory.getStackInSlot(i)) > 0)
                items += inventory.getStackInSlot(i).getCount();
        tooltip.add(line(Component.translatable("createevenmorerecipes.nature.farm.fertilizer", items),
            items > 0 ? ChatFormatting.AQUA : ChatFormatting.RED));
    }
}
