package com.more_recipes.even_more_recipes.industry2.world.press;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Enchantment Press: two Enchanted Books carrying the same enchantment at the same level L and 3 Lapis Lazuli make
 * one Enchanted Book with that enchantment at level L+1, never above the enchantment's maximum level. The pair is
 * the first enchantment of the first book that the second book also has at the same level (and below its maximum);
 * the result holds only that enchantment. Slots 0 and 1 hold the books, slot 2 the Lapis. 150 ticks at 64 RPM.
 */
public class EnchantmentPressBlockEntity extends WorkshopMachineBlockEntity<EnchantPressingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 16;
    public static final int LAPIS_COST = 3;
    public static final MachineLayout LAYOUT = MachineLayout.items(3, 4);

    public static final int BOOK_A = 0, BOOK_B = 1, LAPIS_SLOT = 2;

    /** One enchantment and the level both books carry it at. */
    public record Pair(Holder<Enchantment> enchantment, int level) {}

    public EnchantmentPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return EnchantmentPresses.PRESSING;
    }

    private static ItemEnchantments stored(ItemStack book) {
        return book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
    }

    /** The enchantment to raise, or null if the two books share none at the same level below its maximum. */
    public static @Nullable Pair pairOf(ItemStack first, ItemStack second) {
        if (!first.is(Items.ENCHANTED_BOOK) || !second.is(Items.ENCHANTED_BOOK))
            return null;
        ItemEnchantments a = stored(first);
        ItemEnchantments b = stored(second);
        for (Holder<Enchantment> holder : a.keySet()) {
            int level = a.getLevel(holder);
            if (level > 0 && level == b.getLevel(holder) && level + 1 <= holder.value().getMaxLevel())
                return new Pair(holder, level);
        }
        return null;
    }

    /** The book one level higher. */
    public static ItemStack press(Pair pair) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        ItemEnchantments.Mutable result = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        result.set(pair.enchantment(), pair.level() + 1);
        book.set(DataComponents.STORED_ENCHANTMENTS, result.toImmutable());
        return book;
    }

    @Override
    protected boolean matches(EnchantPressingRecipe recipe) {
        return inputInv.getStackInSlot(LAPIS_SLOT).is(Items.LAPIS_LAZULI)
            && inputInv.getStackInSlot(LAPIS_SLOT).getCount() >= LAPIS_COST
            && pairOf(inputInv.getStackInSlot(BOOK_A), inputInv.getStackInSlot(BOOK_B)) != null;
    }

    @Override
    protected List<ItemStack> consume(EnchantPressingRecipe recipe) {
        inputInv.extractItem(BOOK_A, 1, false);
        inputInv.extractItem(BOOK_B, 1, false);
        inputInv.extractItem(LAPIS_SLOT, LAPIS_COST, false);
        return List.of();
    }

    @Override
    protected List<ItemStack> remainders(EnchantPressingRecipe recipe) {
        return List.of();
    }

    /** Called after {@link #consume}? No: before it (the books are still in their slots). */
    @Override
    protected List<ItemStack> rollItemResults(EnchantPressingRecipe recipe) {
        Pair pair = pairOf(inputInv.getStackInSlot(BOOK_A), inputInv.getStackInSlot(BOOK_B));
        return pair == null ? List.of() : List.of(press(pair));
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        return switch (slot) {
            case BOOK_A, BOOK_B -> stack.is(Items.ENCHANTED_BOOK);
            case LAPIS_SLOT -> stack.is(Items.LAPIS_LAZULI);
            default -> false;
        };
    }

    @Override
    protected int inputSlotLimit(int slot) {
        return slot == LAPIS_SLOT ? 64 : 1;
    }

    @Override
    protected void onRunsCompleted(EnchantPressingRecipe recipe, int runs) {
        if (level != null && !level.isClientSide)
            machineSound(SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.4f);
    }

    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(2) != 0)
            return;
        level.addParticle(ParticleTypes.ENCHANT, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
            worldPosition.getZ() + 0.5, (random.nextDouble() - 0.5) * 1.6, 0.6 + random.nextDouble() * 0.5,
            (random.nextDouble() - 0.5) * 1.6);
    }
}
