package com.more_recipes.even_more_recipes.foundry.firebox;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Coke Firebox: a firebrick box with a cast iron door that burns Coke under a Basin or boiler. Like the Lava
 * Heater it reuses Create's {@link BlazeBurnerBlock#HEAT_LEVEL} so Basins read the heat of the block below, but it
 * is only ever NONE (no fuel), KINDLED (Heated) or SEETHING (Superheated, with a hot blast). {@code facing} is the
 * side the door is on.
 */
public class CokeFireboxBlock extends Block implements IBE<CokeFireboxBlockEntity> {

    public static final MapCodec<CokeFireboxBlock> CODEC = simpleCodec(CokeFireboxBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public CokeFireboxBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH)
            .setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, BlazeBurnerBlock.HEAT_LEVEL));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    public static boolean isLit(BlockState state) {
        HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
        return heat == HeatLevel.KINDLED || heat == HeatLevel.SEETHING;
    }

    /** Coke (or a Block of Coke) in hand goes into the fuel slot. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!CokeFireboxBlockEntity.isFuel(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, be -> {
            ItemStack left = ItemHandlerHelper.insertItem(be.itemHandler(), stack.copy(), false);
            int moved = stack.getCount() - left.getCount();
            if (moved > 0 && !player.isCreative())
                stack.shrink(moved);
        });
        return ItemInteractionResult.SUCCESS;
    }

    /** An empty hand takes the fuel back out. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, be -> {
            ItemStack taken = be.takeFuel();
            if (!taken.isEmpty())
                player.getInventory().placeItemBackInInventory(taken);
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isLit(state))
            return;
        boolean seething = state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.SEETHING;
        Direction front = state.getValue(FACING);
        if (random.nextInt(seething ? 4 : 8) == 0)
            level.addParticle(seething ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                pos.getX() + 0.5 + front.getStepX() * 0.55 + (random.nextDouble() - 0.5) * 0.4,
                pos.getY() + 0.35 + random.nextDouble() * 0.2,
                pos.getZ() + 0.5 + front.getStepZ() * 0.55 + (random.nextDouble() - 0.5) * 0.4, 0, 0.01, 0);
        if (random.nextInt(8) == 0 && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 1.0,
                pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0.03, 0);
        if (random.nextInt(50) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FURNACE_FIRE_CRACKLE,
                SoundSource.BLOCKS, 0.6f, 0.9f + random.nextFloat() * 0.3f, false);
    }

    @Override
    public Class<CokeFireboxBlockEntity> getBlockEntityClass() {
        return CokeFireboxBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CokeFireboxBlockEntity> getBlockEntityType() {
        return Fireboxes.COKE_FIREBOX_BE.get();
    }
}
