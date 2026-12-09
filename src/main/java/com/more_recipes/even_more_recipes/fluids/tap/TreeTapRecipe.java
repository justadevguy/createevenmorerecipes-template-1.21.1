package com.more_recipes.even_more_recipes.fluids.tap;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Tree tapping ({@code createevenmorerecipes:tree_tapping}): which fluid a Tree Tap draws from which log. JSON:
 * <pre>{"type": "createevenmorerecipes:tree_tapping", "log": "#minecraft:jungle_logs",
 *  "result": {"id": "createevenmorerecipes:latex", "amount": 25}}</pre>
 * {@code log} is a block, a list of blocks or a block tag; {@code result.amount} is what one 200-tick cycle gives
 * (dry weather; the Tap multiplies it in rain).
 */
public record TreeTapRecipe(HolderSet<Block> log, FluidStack result) implements Recipe<SingleRecipeInput> {

    public static final MapCodec<TreeTapRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("log").forGetter(TreeTapRecipe::log),
        FluidStack.CODEC.fieldOf("result").forGetter(TreeTapRecipe::result)
    ).apply(i, TreeTapRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TreeTapRecipe> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.holderSet(Registries.BLOCK), TreeTapRecipe::log,
        FluidStack.STREAM_CODEC, TreeTapRecipe::result,
        TreeTapRecipe::new);

    /** True if this recipe taps the given log. */
    public boolean taps(BlockState log) {
        return this.log.contains(log.getBlockHolder());
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TreeTaps.TREE_TAPPING.getSerializer();
    }

    @Override
    public RecipeType<?> getType() {
        return TreeTaps.TREE_TAPPING.getType();
    }

    public static class Serializer implements RecipeSerializer<TreeTapRecipe> {
        @Override
        public MapCodec<TreeTapRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, TreeTapRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
