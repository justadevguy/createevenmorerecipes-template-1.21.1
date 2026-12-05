package com.more_recipes.even_more_recipes.industry.extractor;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Enchantment Extractor: moves every non-curse enchantment of an item onto an Enchanted Book, at the same levels.
 * Slot 0 holds the enchanted item (one at a time; anything with enchantments except an Enchanted Book, and at least one
 * must not be a curse), slot 1 the Books and slot 2 the Lapis Lazuli. A run takes the item, one Book and one Lapis
 * Lazuli per extracted enchantment, and gives the item without those enchantments (curses stay, as with a grindstone,
 * and the repair cost is reset) and the Enchanted Book. 200 ticks at 64 RPM. An item with only curses doesn't run.
 * <p>
 * It sits on the Workshop machine base for the shaft, buffers, goggles and capabilities, but matches by its own rules
 * ({@link #matches}, {@link #consume}, {@link #rollItemResults}); the one {@code enchantment_extracting} recipe only
 * sets the time and describes the process for JEI.
 */
public class EnchantmentExtractorBlockEntity extends WorkshopMachineBlockEntity<ExtractingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 8;
    public static final MachineLayout LAYOUT = MachineLayout.items(3, 4);

    public static final int ITEM_SLOT = 0, BOOK_SLOT = 1, LAPIS_SLOT = 2;

    public EnchantmentExtractorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Extractors.EXTRACTING;
    }

    // ---- The rules ----------------------------------------------------------------------------------------------

    /** The non-curse enchantments of an item (not an Enchanted Book), or an empty list. */
    public static List<Holder<Enchantment>> extractable(ItemStack stack) {
        List<Holder<Enchantment>> found = new ArrayList<>();
        if (stack.isEmpty() || stack.is(Items.ENCHANTED_BOOK))
            return found;
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (Holder<Enchantment> holder : enchantments.keySet())
            if (!holder.is(EnchantmentTags.CURSE))
                found.add(holder);
        return found;
    }

    /** The item without its non-curse enchantments and the Enchanted Book holding them. */
    public static List<ItemStack> extract(ItemStack stack) {
        ItemStack clean = stack.copyWithCount(1);
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments.Mutable moved = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (Holder<Enchantment> holder : extractable(stack))
            moved.set(holder, enchantments.getLevel(holder));
        EnchantmentHelper.updateEnchantments(clean, mutable -> mutable.removeIf(holder -> !holder.is(EnchantmentTags.CURSE)));
        if (clean.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty())
            clean.remove(DataComponents.ENCHANTMENTS);
        clean.remove(DataComponents.REPAIR_COST);
        book.set(DataComponents.STORED_ENCHANTMENTS, moved.toImmutable());
        return List.of(clean, book);
    }

    @Override
    protected boolean matches(ExtractingRecipe recipe) {
        List<Holder<Enchantment>> found = extractable(inputInv.getStackInSlot(ITEM_SLOT));
        if (found.isEmpty())
            return false;
        return inputInv.getStackInSlot(BOOK_SLOT).is(Items.BOOK)
            && inputInv.getStackInSlot(LAPIS_SLOT).is(Items.LAPIS_LAZULI)
            && inputInv.getStackInSlot(LAPIS_SLOT).getCount() >= found.size();
    }

    @Override
    protected List<ItemStack> consume(ExtractingRecipe recipe) {
        int lapis = extractable(inputInv.getStackInSlot(ITEM_SLOT)).size();
        inputInv.extractItem(ITEM_SLOT, 1, false);
        inputInv.extractItem(BOOK_SLOT, 1, false);
        inputInv.extractItem(LAPIS_SLOT, lapis, false);
        return List.of();
    }

    @Override
    protected List<ItemStack> remainders(ExtractingRecipe recipe) {
        return List.of();
    }

    @Override
    protected List<ItemStack> rollItemResults(ExtractingRecipe recipe) {
        return extract(inputInv.getStackInSlot(ITEM_SLOT));
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        return switch (slot) {
            case ITEM_SLOT -> !extractable(stack).isEmpty();
            case BOOK_SLOT -> stack.is(Items.BOOK);
            case LAPIS_SLOT -> stack.is(Items.LAPIS_LAZULI);
            default -> false;
        };
    }

    @Override
    protected int inputSlotLimit(int slot) {
        return slot == ITEM_SLOT ? 1 : 64;
    }

    // ---- Effects --------------------------------------------------------------------------------------------------

    @Override
    protected void onRunsCompleted(ExtractingRecipe recipe, int runs) {
        if (level instanceof ServerLevel server)
            server.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.8f,
                0.9f + level.random.nextFloat() * 0.2f);
    }

    /** Enchant glyphs drifting down into the lectern while it runs. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(2) != 0)
            return;
        double cx = worldPosition.getX() + 0.5;
        double cz = worldPosition.getZ() + 0.5;
        double y = worldPosition.getY();
        level.addParticle(ParticleTypes.ENCHANT, cx, y + 0.95, cz,
            (random.nextDouble() - 0.5) * 1.6, 0.6 + random.nextDouble() * 0.5, (random.nextDouble() - 0.5) * 1.6);
    }
}
