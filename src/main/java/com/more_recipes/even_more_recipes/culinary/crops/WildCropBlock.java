package com.more_recipes.even_more_recipes.culinary.crops;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A crop grown wild: stands on grass, never spreads, gives the seed (its loot table) that starts a field. */
public class WildCropBlock extends BushBlock {

    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 13, 14);

    private final Supplier<? extends Item> seed;

    public WildCropBlock(Properties properties, Supplier<? extends Item> seed) {
        super(properties);
        this.seed = seed;
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return simpleCodec(properties -> new WildCropBlock(properties, seed));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(seed.get());
    }
}
