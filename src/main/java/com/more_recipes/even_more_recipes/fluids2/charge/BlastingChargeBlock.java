package com.more_recipes.even_more_recipes.fluids2.charge;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.Tags;

/**
 * The Blasting Charge: stuck to a face ({@code facing} is the face it was placed on). A normal placement lights a 3 s
 * fuse; placed while sneaking (or by a Dispenser) it stays unlit until it gets a redstone signal. It then mines a 3x3x3
 * block of non-ore stone-like blocks into the wall behind it and, along the middle line only, ore (normal drops: no loot
 * multiplication); blocks in {@code createevenmorerecipes:charge_immune} and the blocks of Create and this mod are
 * never broken. Entities within 3 blocks take {@link ChargeConfig#entityDamage()}. It never calls Level#explode.
 */
public class BlastingChargeBlock extends Block {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final int FUSE_TICKS = 60;
    public static final double DAMAGE_RADIUS = 3;
    /** Blocks mined deep into the wall. */
    public static final int DEPTH = 3;

    public static final TagKey<Block> IMMUNE = TagKey.create(Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "charge_immune"));

    /** The charge hugs its support: the shape of the facing UP charge turned to each face. */
    private static final VoxelShape[] SHAPES = new VoxelShape[6];
    static {
        SHAPES[Direction.UP.get3DDataValue()] = Block.box(4, 0, 4, 12, 8, 12);
        SHAPES[Direction.DOWN.get3DDataValue()] = Block.box(4, 8, 4, 12, 16, 12);
        SHAPES[Direction.NORTH.get3DDataValue()] = Block.box(4, 4, 8, 12, 12, 16);
        SHAPES[Direction.SOUTH.get3DDataValue()] = Block.box(4, 4, 0, 12, 12, 8);
        SHAPES[Direction.EAST.get3DDataValue()] = Block.box(0, 4, 4, 8, 12, 12);
        SHAPES[Direction.WEST.get3DDataValue()] = Block.box(8, 4, 4, 16, 12, 12);
    }

    public BlastingChargeBlock(Properties properties) {
        super(properties.pushReaction(PushReaction.DESTROY));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(FACING).get3DDataValue()];
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction face = state.getValue(FACING);
        BlockPos support = pos.relative(face.getOpposite());
        return level.getBlockState(support).isFaceSturdy(level, support, face);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        return !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState()
            : super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer != null && !placer.isShiftKeyDown())
            ignite(level, pos, state);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (!level.isClientSide && !state.getValue(LIT) && level.hasNeighborSignal(pos))
            ignite(level, pos, state);
    }

    private void ignite(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(LIT))
            return;
        level.setBlock(pos, state.setValue(LIT, true), 3);
        level.scheduleTick(pos, this, FUSE_TICKS);
        level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1f, 1f);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT))
            detonate(level, pos, state.getValue(FACING));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT))
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 0, 0.05, 0);
    }

    // ---- The blast ----------------------------------------------------------------------------------------------

    /** The blocks this charge would mine: 3x3 across, {@link #DEPTH} deep behind the supporting face, ore on the middle line only. */
    public static List<BlockPos> targets(Level level, BlockPos charge, Direction face) {
        List<BlockPos> out = new ArrayList<>();
        Direction in = face.getOpposite();
        BlockPos start = charge.relative(in); // the supporting block: layer 0
        Direction.Axis axis = face.getAxis();
        for (int d = 0; d < DEPTH; d++) {
            BlockPos layer = start.relative(in, d);
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    BlockPos p = layer;
                    if (axis == Direction.Axis.X)
                        p = layer.offset(0, a, b);
                    else if (axis == Direction.Axis.Y)
                        p = layer.offset(a, 0, b);
                    else
                        p = layer.offset(a, b, 0);
                    boolean middle = a == 0 && b == 0;
                    BlockState state = level.getBlockState(p);
                    if (mineable(state, middle))
                        out.add(p);
                }
            }
        }
        return out;
    }

    /** True for a block a charge may break: pickaxe or shovel material, no block entity, not immune, and ore only on the middle line. */
    public static boolean mineable(BlockState state, boolean middleLine) {
        if (state.isAir() || !state.getFluidState().isEmpty() || state.is(IMMUNE) || state.hasBlockEntity())
            return false;
        if (state.getDestroySpeed(null, BlockPos.ZERO) < 0 || state.getBlock() instanceof BlastingChargeBlock)
            return false;
        String namespace = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace();
        if (namespace.equals("create") || namespace.equals("createevenmorerecipes"))
            return false;
        if (!state.is(BlockTags.MINEABLE_WITH_PICKAXE) && !state.is(BlockTags.MINEABLE_WITH_SHOVEL))
            return false;
        if (state.is(Tags.Blocks.ORES))
            return middleLine;
        return true;
    }

    private static void detonate(ServerLevel level, BlockPos pos, Direction face) {
        level.removeBlock(pos, false);
        Vec3 centre = Vec3.atCenterOf(pos);
        level.sendParticles(ParticleTypes.EXPLOSION, centre.x, centre.y, centre.z, 3, 0.4, 0.4, 0.4, 0);
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.2f, 1.1f);
        if (ChargeConfig.breaksBlocks()) {
            for (BlockPos target : targets(level, pos, face))
                level.destroyBlock(target, true);
        }
        float damage = ChargeConfig.entityDamage();
        if (damage > 0) {
            AABB box = new AABB(pos).inflate(DAMAGE_RADIUS);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box)) {
                if (SableCompat.distanceSqr(level, centre, entity.position()) <= DAMAGE_RADIUS * DAMAGE_RADIUS)
                    entity.hurt(level.damageSources().explosion(null, null), damage);
            }
        }
    }
}
