package com.more_recipes.even_more_recipes.deepfreeze;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Ice Chest: an item-fed cold source. It shares the Cold Plate's {@code cold} property (so every cold reader and the Cold
 * Manifold see it) and burns Ice, Packed Ice, Blue Ice (chilled) or Dry Ice (frozen) only while a machine asks for cold.
 * Click with a fuel to load it, click with an empty hand to take the contents back.
 */
public class IceChestBlock extends Block implements IBE<IceChestBlockEntity> {
    public static final MapCodec<IceChestBlock> CODEC = simpleCodec(IceChestBlock::new);
    public static final EnumProperty<ColdLevel> COLD = ColdPlateBlock.COLD;

    public IceChestBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(COLD, ColdLevel.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(COLD));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || IceChestBlockEntity.fuelOf(stack) == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, chest -> chest.load(player, stack));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, chest -> chest.giveBack(player));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide)
            withBlockEntityDo(level, pos, chest -> chest.dropContents(level, pos));
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(COLD) == ColdLevel.NONE || random.nextInt(10) != 0)
            return;
        level.addParticle(ParticleTypes.SNOWFLAKE, pos.getX() + random.nextDouble(), pos.getY() + 1.0,
            pos.getZ() + random.nextDouble(), 0, -0.01, 0);
    }

    @Override
    public Class<IceChestBlockEntity> getBlockEntityClass() {
        return IceChestBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends IceChestBlockEntity> getBlockEntityType() {
        return DeepFreeze.ICE_CHEST_BE.get();
    }
}
