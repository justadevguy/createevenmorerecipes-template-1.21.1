package com.more_recipes.even_more_recipes.tacz.ammobox;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/** A shaped recipe whose result keeps the ammo of the box it is crafted from. */
public class AmmoBoxUpgradeRecipe extends ShapedRecipe {

    private final ShapedRecipePattern shape;
    private final ItemStack output;

    public AmmoBoxUpgradeRecipe(String group, CraftingBookCategory category, ShapedRecipePattern shape, ItemStack output) {
        super(group, category, shape, output);
        this.shape = shape;
        this.output = output;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);
        for (ItemStack stack : input.items())
            if (stack.getItem() instanceof AmmoBoxItem) {
                CustomData data = stack.get(DataComponents.CUSTOM_DATA);
                if (data != null)
                    result.set(DataComponents.CUSTOM_DATA, data);
            }
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AmmoBoxes.UPGRADE.get();
    }

    public static class Serializer implements RecipeSerializer<AmmoBoxUpgradeRecipe> {
        private static final MapCodec<AmmoBoxUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(r -> r.getGroup()),
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC).forGetter(r -> r.category()),
            ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.shape),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.output)
        ).apply(i, AmmoBoxUpgradeRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, AmmoBoxUpgradeRecipe> STREAM = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, r -> r.getGroup(),
            CraftingBookCategory.STREAM_CODEC, r -> r.category(),
            ShapedRecipePattern.STREAM_CODEC, r -> r.shape,
            ItemStack.STREAM_CODEC, r -> r.output,
            AmmoBoxUpgradeRecipe::new);

        @Override
        public MapCodec<AmmoBoxUpgradeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AmmoBoxUpgradeRecipe> streamCodec() {
            return STREAM;
        }
    }
}
