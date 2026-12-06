package com.more_recipes.even_more_recipes.industry.exchanger;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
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
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A heater for basins, machines and boilers that burns a fuel from the {@link HeatExchangerFuel} table (lava,
 * Molten Blaze, Fuel Oil, Fuel Gas) piped (or poured) into it. Like the Lava
 * Heater it reuses Create's {@link BlazeBurnerBlock#HEAT_LEVEL} property, because Create's basins (and our Autoclave
 * and Crucible) read the heat of the block below through it: {@link HeatLevel#NONE} with no fuel,
 * {@link HeatLevel#KINDLED} (Heated) on a Heated fuel and {@link HeatLevel#SEETHING} (Superheated) on a
 * Superheated one.
 */
public class HeatExchangerBlock extends Block implements IBE<HeatExchangerBlockEntity> {

    public static final MapCodec<HeatExchangerBlock> CODEC = simpleCodec(HeatExchangerBlock::new);

    public HeatExchangerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(BlazeBurnerBlock.HEAT_LEVEL));
    }

    public static HeatLevel heatOf(BlockState state) {
        return state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
    }

    public static boolean isLit(BlockState state) {
        HeatLevel level = heatOf(state);
        return level == HeatLevel.KINDLED || level == HeatLevel.SEETHING;
    }

    /** Fluid containers pour in with a click (fill only); an empty hand takes the byproducts. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty()) {
            if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, exchanger -> {
            ItemStackHandler inv = exchanger.outputInv;
            for (int slot = 0; slot < inv.getSlots(); slot++) {
                ItemStack inSlot = inv.getStackInSlot(slot);
                if (inSlot.isEmpty())
                    continue;
                player.getInventory().placeItemBackInInventory(inSlot.copy());
                inv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        });
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isLit(state))
            return;
        boolean blaze = heatOf(state) == HeatLevel.SEETHING;
        if (random.nextInt(8) == 0)
            level.addParticle(blaze ? ParticleTypes.FLAME : ParticleTypes.LAVA, pos.getX() + random.nextDouble(),
                pos.getY() + 1.0, pos.getZ() + random.nextDouble(), 0, blaze ? 0.02 : 0, 0);
        if (random.nextInt(6) == 0 && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 1.0,
                pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0.03, 0);
        if (random.nextInt(60) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                blaze ? SoundEvents.FIRE_AMBIENT : SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 0.3f,
                0.8f + random.nextFloat() * 0.4f, false);
    }

    @Override
    public Class<HeatExchangerBlockEntity> getBlockEntityClass() {
        return HeatExchangerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HeatExchangerBlockEntity> getBlockEntityType() {
        return HeatExchangers.HEAT_EXCHANGER_BE.get();
    }
}
