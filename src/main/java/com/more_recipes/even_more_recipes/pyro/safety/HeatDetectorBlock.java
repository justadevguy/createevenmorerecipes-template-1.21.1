package com.more_recipes.even_more_recipes.pyro.safety;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.pyro.OpenFireBlock;
import com.more_recipes.even_more_recipes.pyro.heat.HeatWork;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Heat Detector: the analogue sibling of the Smoke Detector. Every {@link #INTERVAL} ticks it reads the hottest thing within
 * {@link #RADIUS} (a 7x7x7 cube) and gives that as a redstone strength on every side: lava {@link #LAVA}, a fire block or a burning
 * mob {@link #FIRE}, a lit campfire or open fire {@link #OPEN_FLAME}, a lit furnace {@link #FURNACE}, a magma block {@link #MAGMA},
 * a heater its Burner Gauge value ({@link HeatWork#comparator}: smouldering 4, kindled 8, seething 12, Ultra 15). One cached
 * reading per interval, loaded chunks only; the mob box is taken in the world frame ({@link SableCompat}).
 */
public class HeatDetectorBlock extends FaceAttachedHorizontalDirectionalBlock {

    public static final MapCodec<HeatDetectorBlock> CODEC = simpleCodec(HeatDetectorBlock::new);
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    public static final BooleanProperty HOT = BooleanProperty.create("hot");

    public static final int INTERVAL = 40;
    public static final int RADIUS = 3;
    public static final int LAVA = 15, FIRE = 12, OPEN_FLAME = 8, FURNACE = 6, MAGMA = 4;

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(4, 0, 4, 12, 3, 12), Direction.UP);

    public HeatDetectorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FACE, AttachFace.CEILING)
            .setValue(POWER, 0).setValue(HOT, false));
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE, POWER, HOT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(getConnectedDirection(state));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this))
            level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int now = reading(level, pos), before = state.getValue(POWER);
        if (now != before) {
            level.setBlock(pos, state.setValue(POWER, now).setValue(HOT, now > 0), Block.UPDATE_ALL);
            if (before == 0)
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.8f, 1.6f);
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.relative(getConnectedDirection(state).getOpposite()), this);
        }
        level.scheduleTick(pos, this, INTERVAL);
    }

    /** The hottest reading around {@code pos}, 0-15. */
    public static int reading(ServerLevel level, BlockPos pos) {
        BlockPos min = pos.offset(-RADIUS, -RADIUS, -RADIUS), max = pos.offset(RADIUS, RADIUS, RADIUS);
        if (!level.hasChunksAt(min, max))
            return 0;
        int best = 0;
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            BlockState s = level.getBlockState(p);
            if (s.isAir())
                continue;
            best = Math.max(best, heatOf(s));
            if (best >= LAVA)
                return LAVA;
        }
        if (best < FIRE) {
            Vec3 centre = SableCompat.toGlobal(level, pos, Vec3.atCenterOf(pos));
            if (!level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(RADIUS + 0.5), LivingEntity::isOnFire).isEmpty())
                best = FIRE;
        }
        return best;
    }

    private static int heatOf(BlockState s) {
        if (s.getFluidState().is(FluidTags.LAVA))
            return LAVA;
        if (s.is(BlockTags.FIRE))
            return FIRE;
        int heat = HeatWork.comparator(s);
        if (s.hasProperty(BlockStateProperties.LIT) && s.getValue(BlockStateProperties.LIT)) {
            if (s.is(BlockTags.CAMPFIRES) || s.getBlock() instanceof OpenFireBlock)
                heat = Math.max(heat, OPEN_FLAME);
            else if (s.getBlock() instanceof AbstractFurnaceBlock)
                heat = Math.max(heat, FURNACE);
        }
        if (s.is(Blocks.MAGMA_BLOCK))
            heat = Math.max(heat, MAGMA);
        return heat;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.heat_detector_reading", state.getValue(POWER)), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWER);
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWER);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!movedByPiston && !state.is(newState.getBlock()) && state.getValue(POWER) > 0) {
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.relative(getConnectedDirection(state).getOpposite()), this);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
