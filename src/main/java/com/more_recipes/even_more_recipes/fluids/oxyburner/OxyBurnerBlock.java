package com.more_recipes.even_more_recipes.fluids.oxyburner;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * Oxy-Hydrogen Burner. Lit it is SEETHING with {@link ExtremeBlazeBurnerBlock#ULTRA} set, so Basins, {@code AutoclaveHeat}
 * and every Ultra check count it; unlit it is NONE.
 */
public class OxyBurnerBlock extends Block implements IBE<OxyBurnerBlockEntity> {

    public static final MapCodec<OxyBurnerBlock> CODEC = simpleCodec(OxyBurnerBlock::new);

    public OxyBurnerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE)
            .setValue(ExtremeBlazeBurnerBlock.ULTRA, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(BlazeBurnerBlock.HEAT_LEVEL, ExtremeBlazeBurnerBlock.ULTRA));
    }

    public static boolean isLit(BlockState state) {
        return state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL) && state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.SEETHING;
    }

    /** Cylinders and nozzles go into their slots with a click; other fluid containers fill the tanks (fill only). */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemInteractionResult inserted = onBlockEntityUseItemOn(level, pos, burner -> {
            ItemStack left = burner.insert(stack.copy());
            if (left.getCount() == stack.getCount())
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!player.isCreative())
                stack.setCount(left.getCount());
            return ItemInteractionResult.SUCCESS;
        });
        if (inserted != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION)
            return inserted;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.SUCCESS;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** An empty hand takes back the last cylinder, else the last nozzle. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        return onBlockEntityUse(level, pos, burner -> {
            ItemStack out = burner.takeBack();
            if (out.isEmpty())
                return InteractionResult.PASS;
            player.getInventory().placeItemBackInInventory(out);
            return InteractionResult.SUCCESS;
        });
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isLit(state))
            return;
        double x = pos.getX() + 0.25 + random.nextDouble() * 0.5;
        double z = pos.getZ() + 0.25 + random.nextDouble() * 0.5;
        if (random.nextInt(2) == 0)
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, pos.getY() + 1.0, z, 0, 0.03, 0);
        if (random.nextInt(5) == 0)
            level.addParticle(ParticleTypes.END_ROD, x, pos.getY() + 1.05, z, 0, 0.04, 0);
        if (random.nextInt(60) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FIRE_AMBIENT,
                SoundSource.BLOCKS, 0.4f, 1.4f + random.nextFloat() * 0.3f, false);
    }

    @Override
    public Class<OxyBurnerBlockEntity> getBlockEntityClass() {
        return OxyBurnerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends OxyBurnerBlockEntity> getBlockEntityType() {
        return OxyBurners.OXY_BURNER_BE.get();
    }
}
