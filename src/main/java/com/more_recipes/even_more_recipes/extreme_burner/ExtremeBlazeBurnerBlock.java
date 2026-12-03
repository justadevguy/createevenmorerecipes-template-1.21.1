package com.more_recipes.even_more_recipes.extreme_burner;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.HitResult;

/**
 * Extreme Blaze Burner: a Blaze Burner that is always at least Heated. Normal fuel makes it Superheated, and a
 * Blaze Cake makes it Ultra-heated (purple flames), the only heat a compressed-tier tank's boiler runs on.
 *
 * Create's heat levels stop at Superheated, so Ultra is an extra block state flag: Create's machines see an
 * Ultra-heated burner as Superheated.
 */
public class ExtremeBlazeBurnerBlock extends BlazeBurnerBlock {

    public static final MapCodec<ExtremeBlazeBurnerBlock> CODEC = simpleCodec(ExtremeBlazeBurnerBlock::new);
    public static final BooleanProperty ULTRA = BooleanProperty.create("ultra");

    public ExtremeBlazeBurnerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HEAT_LEVEL, HeatLevel.KINDLED).setValue(ULTRA, false));
    }

    /** True if this block state is an Ultra-heated Extreme Blaze Burner. */
    public static boolean isUltra(BlockState state) {
        return state.hasProperty(ULTRA) && state.getValue(ULTRA);
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ULTRA);
    }

    /** Always placed lit (Create's version reads the heat from its own burner items). */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return getBlockEntityType().create(pos, state);
    }

    @Override
    public BlockEntityType<? extends BlazeBurnerBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER_BE.get();
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        return new ItemStack(this);
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, @Nullable BlockEntity blockEntity) {
        return new ItemRequirement(ItemUseType.CONSUME, new ItemStack(this));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }
}
