package com.more_recipes.even_more_recipes.infrastructure.water;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * A sprinkler head on a floor (FACING up) or under a ceiling (FACING down). ACTIVE is set by the block entity while it
 * sprays (splash particles), POWERED mirrors the redstone signal. Buckets and tanks fill it with a click.
 */
public class SprinklerBlock extends DirectionalBlock implements IBE<SprinklerBlockEntity> {

    /** Hides {@link DirectionalBlock#FACING}: a sprinkler only stands on a floor (UP) or hangs from a ceiling (DOWN). */
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING =
        net.minecraft.world.level.block.state.properties.DirectionProperty.create("facing", Direction.UP, Direction.DOWN);

    public static final MapCodec<SprinklerBlock> CODEC = simpleCodec(p -> new SprinklerBlock(p, SprinklerTier.BRONZE,
        () -> WaterDevices.SPRINKLER_BE.get()));
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private static final VoxelShaper BRONZE_SHAPE = VoxelShaper.forDirectional(Block.box(4, 0, 4, 12, 8, 12), Direction.UP);
    private static final VoxelShaper STEEL_SHAPE = VoxelShaper.forDirectional(Block.box(3, 0, 3, 13, 11, 13), Direction.UP);

    private final SprinklerTier tier;
    private final Supplier<? extends BlockEntityType<? extends SprinklerBlockEntity>> type;

    public SprinklerBlock(Properties properties, SprinklerTier tier, Supplier<? extends BlockEntityType<? extends SprinklerBlockEntity>> type) {
        super(properties);
        this.tier = tier;
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP).setValue(ACTIVE, false).setValue(POWERED, false));
    }

    public SprinklerTier tier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, ACTIVE, POWERED));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        Direction facing = face.getAxis().isVertical() ? face : Direction.UP;
        BlockState state = defaultBlockState().setValue(FACING, facing)
            .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
        return canSurvive(state, context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return Block.canSupportCenter(level, pos.relative(facing.getOpposite()), facing);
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
        return (tier == SprinklerTier.STEEL ? STEEL_SHAPE : BRONZE_SHAPE).get(state.getValue(FACING));
    }

    /** Fluid containers pour in with a click. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Splash around the head, client only and only while ACTIVE. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVE))
            return;
        boolean up = state.getValue(FACING) == Direction.UP;
        double y = pos.getY() + (up ? .7 : .3);
        for (int i = 0; i < 6; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = .05 + random.nextDouble() * .06 * tier.radius / 3;
            level.addParticle(ParticleTypes.SPLASH, pos.getX() + .5, y, pos.getZ() + .5,
                Math.cos(angle) * speed, up ? .12 : -.02, Math.sin(angle) * speed);
        }
    }

    @Override
    public Class<SprinklerBlockEntity> getBlockEntityClass() {
        return SprinklerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SprinklerBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
