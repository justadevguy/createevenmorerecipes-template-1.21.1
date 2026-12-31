package com.more_recipes.even_more_recipes.pyro.heat;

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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * One block class for the Pyro burners (see {@link BurnerKind}). Reuses Create's {@link BlazeBurnerBlock#HEAT_LEVEL} so a Basin, a
 * boiler or a Stirling Engine above reads its heat; only NONE, KINDLED and (Oil Burner) SEETHING are ever set. {@code facing} is the
 * door. A click with fuel loads it; an empty hand takes the Pellet Burner's fuel back.
 */
public class BurnerBlock extends HorizontalDirectionalBlock implements IBE<BurnerBlockEntity> {

    private final BurnerKind kind;
    private final boolean compressed;

    public BurnerBlock(Properties properties, BurnerKind kind) {
        this(properties, kind, false);
    }

    public BurnerBlock(Properties properties, BurnerKind kind, boolean compressed) {
        super(properties);
        this.kind = kind;
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    public BurnerKind kind() {
        return kind;
    }

    public boolean compressed() {
        return compressed;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new BurnerBlock(p, kind, compressed));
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

    public static int light(BlockState state) {
        HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
        return heat == HeatLevel.SEETHING ? 15 : heat == HeatLevel.KINDLED ? 13 : 0;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (kind.hasTank() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.SUCCESS;
        if (!kind.itemFuel() || !BurnerBlockEntity.isFuelItem(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, be -> {
            ItemStack rest = ItemHandlerHelper.insertItem(be.fuelSlot(), stack.copy(), false);
            if (!player.getAbilities().instabuild)
                player.setItemInHand(hand, rest);
        });
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!kind.itemFuel() || !player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, be -> {
            ItemStack taken = be.fuelSlot().extractItem(0, BurnerKind.SLOT_LIMIT, false);
            if (!taken.isEmpty())
                player.getInventory().placeItemBackInInventory(taken);
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
        if (heat != HeatLevel.KINDLED && heat != HeatLevel.SEETHING)
            return;
        boolean seething = heat == HeatLevel.SEETHING;
        Direction front = state.getValue(FACING);
        if (random.nextInt(seething ? 3 : 6) == 0)
            level.addParticle(seething ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                pos.getX() + 0.5 + front.getStepX() * 0.55 + (random.nextDouble() - 0.5) * 0.4 * Math.abs(front.getStepZ()),
                pos.getY() + 0.25 + random.nextDouble() * 0.25,
                pos.getZ() + 0.5 + front.getStepZ() * 0.55 + (random.nextDouble() - 0.5) * 0.4 * Math.abs(front.getStepX()), 0, 0.01, 0);
        if (kind == BurnerKind.PELLET && random.nextInt(60) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS,
                0.5f, 0.9f + random.nextFloat() * 0.3f, false);
        else if (kind != BurnerKind.PELLET && random.nextInt(80) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS,
                0.4f, 1.2f + random.nextFloat() * 0.3f, false);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(BurnerBlockEntity::analog).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<BurnerBlockEntity> getBlockEntityClass() {
        return BurnerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BurnerBlockEntity> getBlockEntityType() {
        return PyroHeat.BURNER_BE.get();
    }
}
