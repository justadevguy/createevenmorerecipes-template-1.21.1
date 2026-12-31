package com.more_recipes.even_more_recipes.workshop.screening;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.sifter.SiftingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;

/**
 * The Deck Sifter: a Sifter with three mesh decks. A material goes through the topmost deck whose mesh takes it, and every
 * further deck fitted with the same mesh adds a share of speed (the wear goes to the freshest of them). Each item is still
 * sifted once, by one mesh, so the nugget cap is the Sifter's.
 */
public class DeckSifterBlockEntity extends SifterBlockEntity {

    private static final int[] DECKS = {MESH_SLOT, 3, 4};
    public static final MachineLayout LAYOUT = MachineLayout.items(5, 12).withInputTank(SifterBlockEntity.TANK_CAPACITY);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    private List<RecipeHolder<SiftingRecipe>> byDeck = List.of();
    private List<RecipeHolder<SiftingRecipe>> sortedFrom = List.of();
    private final Item[] sortedFor = new Item[DECKS.length];

    public DeckSifterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected int[] decks() {
        return DECKS;
    }

    /** The first deck whose mesh the recipe takes, or -1. */
    private int deckOf(SiftingRecipe recipe) {
        for (int deck : DECKS)
            if (recipe.mesh().test(inputInv.getStackInSlot(deck)))
                return deck;
        return -1;
    }

    @Override
    protected int meshFor(SiftingRecipe recipe) {
        int first = deckOf(recipe);
        if (first < 0)
            return -1;
        ItemStack best = inputInv.getStackInSlot(first);
        int slot = first;
        for (int deck : DECKS) {
            ItemStack mesh = inputInv.getStackInSlot(deck);
            if (mesh.is(best.getItem()) && mesh.getDamageValue() < inputInv.getStackInSlot(slot).getDamageValue())
                slot = deck;
        }
        return slot;
    }

    /** Recipes of the top deck first, so the deck order decides which mesh a material goes through. */
    @Override
    protected List<RecipeHolder<SiftingRecipe>> recipes() {
        List<RecipeHolder<SiftingRecipe>> all = super.recipes();
        boolean stale = all != sortedFrom;
        for (int i = 0; i < DECKS.length; i++) {
            Item fitted = inputInv.getStackInSlot(DECKS[i]).getItem();
            stale |= fitted != sortedFor[i];
            sortedFor[i] = fitted;
        }
        if (stale) {
            sortedFrom = all;
            byDeck = new ArrayList<>(all);
            byDeck.sort(Comparator.comparingInt(holder -> {
                int deck = deckOf(holder.value());
                return deck < 0 ? Integer.MAX_VALUE : deck;
            }));
        }
        return byDeck;
    }

    @Override
    protected float speedMultiplier() {
        if (currentRecipe == null)
            return super.speedMultiplier();
        int first = deckOf(currentRecipe);
        if (first < 0)
            return super.speedMultiplier();
        Item kind = inputInv.getStackInSlot(first).getItem();
        int fitted = 0;
        for (int deck : DECKS)
            if (inputInv.getStackInSlot(deck).is(kind))
                fitted++;
        return super.speedMultiplier() * fitted;
    }
}
