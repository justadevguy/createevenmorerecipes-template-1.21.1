package com.more_recipes.even_more_recipes.parallel.routing;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.parallel.ParallelRow;
import com.more_recipes.even_more_recipes.parallel.deployer.ParallelDeployerBlockEntity;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItem;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

/**
 * Routed Deployers on packages. Create's belt callbacks ask the deployer for a recipe for the item below without
 * saying which lane it is on, so {@code BeltDeployerCallbacksMixin} records the belt or depot being asked about in
 * {@link #lane} for the duration of the callback. When that lane's route accepts the package, the search answers with
 * {@link RoutedPackageRecipe}, and {@link #activate} then deploys the held item onto the package's contents.
 */
public final class RoutedDeploying {

    /** The belt segment or depot whose item Create's deployer callbacks are handling (server thread), or null. */
    @Nullable
    public static BlockPos lane;

    private RoutedDeploying() {}

    /** Answers Create's deployer recipe search with the package marker when the current lane accepts the package. */
    public static void onDeployerRecipeSearch(DeployerRecipeSearchEvent event) {
        if (!(event.getBlockEntity() instanceof ParallelDeployerBlockEntity deployer) || !deployer.isRouted() || lane == null)
            return;
        if (!event.shouldAddRecipeWithPriority(RoutedPackageRecipe.PRIORITY))
            return;
        int index = ParallelRow.laneIndexBelow(deployer.getBlockState(), deployer.getBlockPos(), lane);
        if (index < 0)
            return;
        ItemStack stack = event.getInventory().getItem(0);
        if (PackageProcessing.accepts(stack, deployer.route(index), deployer.getBlockPos(), processor(deployer)))
            event.addRecipe(() -> Optional.of(RoutedPackageRecipe.HOLDER), RoutedPackageRecipe.PRIORITY);
    }

    /** Deploys onto the held package (one stack, or all of them on a Compressed Parallel Deployer). */
    public static void activate(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler,
                                ParallelDeployerBlockEntity deployer) {
        int index = ParallelRow.laneIndexBelow(deployer.getBlockState(), deployer.getBlockPos(), handler.getPos());
        if (index < 0)
            return;
        List<ItemStack> packages = PackageProcessing.stroke(transported.stack, deployer.route(index),
            deployer.getBlockPos(), processor(deployer), deployer.isCompressed());

        transported.clearFanProcessingData();
        List<TransportedItemStack> converted = packages.stream().map(stack -> {
            TransportedItemStack copy = transported.copy();
            copy.stack = stack;
            copy.locked = true;
            copy.angle = BeltHelper.isItemUpright(stack) ? 180 : Create.RANDOM.nextInt(360);
            return copy;
        }).toList();
        handler.handleProcessingOnItem(transported, converted.isEmpty()
            ? TransportedResult.removeItem() : TransportedResult.convertTo(converted));

        Level level = deployer.getLevel();
        level.playSound(null, deployer.getBlockPos(), SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, .25f, .75f);
        deployer.notifyUpdate();
    }

    /** The deployer's processing of one stack: its held item applied to as many items as it can cover. */
    static PackageProcessing.Processor processor(ParallelDeployerBlockEntity deployer) {
        return new PackageProcessing.Processor() {
            @Override
            public boolean canProcess(ItemStack stack) {
                return recipe(deployer, stack) != null;
            }

            @Override
            public PackageProcessing.Processed process(ItemStack stack) {
                Recipe<?> recipe = recipe(deployer, stack);
                Player player = deployer.getPlayer();
                if (recipe == null || player == null)
                    return new PackageProcessing.Processed(List.of(), stack);
                ItemStack held = player.getMainHandItem();
                boolean keepHeld = recipe instanceof ItemApplicationRecipe application && application.shouldKeepHeldItem();
                int count = stack.getCount();
                if (!keepHeld)
                    count = Math.min(count, held.isDamageableItem() ? held.getMaxDamage() - held.getDamageValue() : held.getCount());
                if (count <= 0)
                    return new PackageProcessing.Processed(List.of(), stack);

                List<ItemStack> results = new ArrayList<>(
                    RecipeApplier.applyRecipeOn(deployer.getLevel(), stack.copyWithCount(count), recipe, true));
                if (!keepHeld)
                    useHeld(player, held, count);
                return new PackageProcessing.Processed(results, stack.copyWithCount(stack.getCount() - count));
            }

            @Override
            public boolean waiting() {
                Player player = deployer.getPlayer();
                return player == null || player.getMainHandItem().isEmpty();
            }
        };
    }

    /** Uses up the held item {@code count} times, as Create's belt deploying does once per item. */
    private static void useHeld(Player player, ItemStack held, int count) {
        if (held.isDamageableItem()) {
            held.hurtAndBreak(count, player, EquipmentSlot.MAINHAND);
            return;
        }
        ItemStack leftover = held.getCraftingRemainingItem();
        held.shrink(count);
        if (!leftover.isEmpty())
            leftover.setCount(count);
        if (held.isEmpty())
            player.setItemInHand(InteractionHand.MAIN_HAND, leftover);
        else if (!leftover.isEmpty() && !player.getInventory().add(leftover))
            player.drop(leftover, false);
    }

    /**
     * The deploying recipe for {@code stack} with the deployer's held item: Create's own lookup in
     * {@code DeployerBlockEntity.getRecipe} (sandpaper polishing, sequenced assembly steps, deploying, item
     * application), done on a separate inventory because Create's search reuses one shared inventory.
     */
    @Nullable
    private static Recipe<?> recipe(ParallelDeployerBlockEntity deployer, ItemStack stack) {
        Level level = deployer.getLevel();
        Player player = deployer.getPlayer();
        if (level == null || player == null || PackageItem.isPackage(stack))
            return null;
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty())
            return null;
        if (held.getItem() instanceof SandPaperItem) {
            Optional<RecipeHolder<Recipe<SingleRecipeInput>>> polishing =
                AllRecipeTypes.SANDPAPER_POLISHING.find(new SingleRecipeInput(stack), level);
            if (polishing.filter(AllRecipeTypes.CAN_BE_AUTOMATED).isPresent())
                return polishing.get().value();
        }
        ItemStackHandler inv = new ItemStackHandler(2);
        inv.setStackInSlot(0, stack);
        inv.setStackInSlot(1, held);
        RecipeWrapper wrapper = new RecipeWrapper(inv);
        Optional<? extends RecipeHolder<?>> found = SequencedAssemblyRecipe.getRecipe(level, wrapper,
            AllRecipeTypes.DEPLOYING.getType(), DeployerApplicationRecipe.class);
        if (found.isEmpty())
            found = AllRecipeTypes.DEPLOYING.<RecipeInput, Recipe<RecipeInput>>find(wrapper, level).filter(AllRecipeTypes.CAN_BE_AUTOMATED);
        if (found.isEmpty())
            found = AllRecipeTypes.ITEM_APPLICATION.<RecipeInput, Recipe<RecipeInput>>find(wrapper, level).filter(AllRecipeTypes.CAN_BE_AUTOMATED);
        return found.<Recipe<?>>map(RecipeHolder::value).orElse(null);
    }
}
