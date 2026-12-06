package com.more_recipes.even_more_recipes.infrastructure.water;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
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
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Faucet: a spout on the side of any fluid-handler block. FACING points away from the host. It pours while OPEN
 * (right-click) or POWERED (redstone); an empty bucket or glass bottle takes water straight from the host.
 */
public class FaucetBlock extends HorizontalDirectionalBlock implements IBE<FaucetBlockEntity> {

    public static final MapCodec<FaucetBlock> CODEC = simpleCodec(FaucetBlock::new);
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private static final VoxelShaper SHAPE = VoxelShaper.forHorizontal(Block.box(4, 2, 3, 12, 15, 16), Direction.NORTH);

    public FaucetBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(OPEN, false).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, OPEN, POWERED));
    }

    static IFluidHandler hostOf(Level level, BlockPos pos, Direction facing) {
        return level.getCapability(Capabilities.FluidHandler.BLOCK, pos.relative(facing.getOpposite()), facing);
    }

    private static boolean hasHost(LevelReader level, BlockPos pos, Direction facing) {
        return !(level instanceof Level l) || hostOf(l, pos, facing) != null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        BlockPos pos = context.getClickedPos();
        if (clicked.getAxis().isHorizontal() && hasHost(context.getLevel(), pos, clicked))
            return defaultBlockState().setValue(FACING, clicked)
                .setValue(POWERED, context.getLevel().hasNeighborSignal(pos));
        for (Direction direction : context.getNearestLookingDirections())
            if (direction.getAxis().isHorizontal() && hostOf(context.getLevel(), pos, direction.getOpposite()) != null)
                return defaultBlockState().setValue(FACING, direction.getOpposite())
                    .setValue(POWERED, context.getLevel().hasNeighborSignal(pos));
        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return hasHost(level, pos, state.getValue(FACING));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (direction == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moved) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED))
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    /** An empty bucket takes 1000 mB, a glass bottle 250 mB, of water from the host. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        boolean bucket = stack.is(Items.BUCKET);
        boolean bottle = stack.is(Items.GLASS_BOTTLE);
        if (!bucket && !bottle)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        IFluidHandler host = hostOf(level, pos, state.getValue(FACING));
        if (host == null)
            return ItemInteractionResult.CONSUME;
        int amount = bucket ? 1000 : 250;
        FluidStack taken = host.drain(amount, IFluidHandler.FluidAction.SIMULATE);
        if (taken.getAmount() < amount || !WaterArea.isWater(taken))
            return ItemInteractionResult.CONSUME;
        if (bucket) {
            if (!FluidUtil.interactWithFluidHandler(player, hand, host))
                return ItemInteractionResult.CONSUME;
        } else {
            host.drain(amount, IFluidHandler.FluidAction.EXECUTE);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player,
                PotionContents.createItemStack(Items.POTION, Potions.WATER)));
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 1f);
        }
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            level.setBlock(pos, state.cycle(OPEN), Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, .5f, state.getValue(OPEN) ? .5f : .6f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Falling water at the nozzle while the faucet is open (client only, while the blockstate says so). */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(OPEN) && !state.getValue(POWERED))
            return;
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + .5 + facing.getStepX() * .25;
        double z = pos.getZ() + .5 + facing.getStepZ() * .25;
        level.addParticle(ParticleTypes.FALLING_WATER, x + (random.nextDouble() - .5) * .08, pos.getY() + .2,
            z + (random.nextDouble() - .5) * .08, 0, -.1, 0);
    }

    @Override
    public Class<FaucetBlockEntity> getBlockEntityClass() {
        return FaucetBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FaucetBlockEntity> getBlockEntityType() {
        return WaterDevices.FAUCET_BE.get();
    }
}
