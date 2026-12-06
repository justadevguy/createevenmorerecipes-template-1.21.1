package com.more_recipes.even_more_recipes.infrastructure.smokestack;

import java.util.Locale;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaceControllerBlock;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvenControllerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Smokestack: a 10 px column that stacks. {@code shape} joins it to the stacks above and below: {@code single}
 * (collar and flared cap), {@code bottom} (collar), {@code middle} and {@code top} (flared cap). The Compressed one is
 * the same block with its own kind (only blocks of the same kind join). The top block puffs campfire smoke while the
 * host under the column burns. The draft itself is applied by the hosts ({@link SmokestackDraft}).
 */
public class SmokestackBlock extends Block {

    public enum Shape implements StringRepresentable {
        SINGLE, BOTTOM, MIDDLE, TOP;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        static Shape of(boolean joinedBelow, boolean joinedAbove) {
            if (joinedBelow)
                return joinedAbove ? MIDDLE : TOP;
            return joinedAbove ? BOTTOM : SINGLE;
        }

        boolean hasCap() {
            return this == SINGLE || this == TOP;
        }
    }

    public static final EnumProperty<Shape> SHAPE = EnumProperty.create("shape", Shape.class);

    private static final TagKey<Block> BF_SHELL = tag("blast_furnace_shell");
    private static final TagKey<Block> BF_COMPRESSED_SHELL = tag("compressed_blast_furnace_shell");

    private static final VoxelShape COLUMN = Block.box(3, 0, 3, 13, 16, 13);
    private static final VoxelShape COLLAR = Block.box(2, 0, 2, 14, 3, 14);
    private static final VoxelShape CAP = Block.box(2, 12, 2, 14, 16, 14);
    private static final VoxelShape[] SHAPES = {
        Shapes.or(COLUMN, COLLAR, CAP),   // single
        Shapes.or(COLUMN, COLLAR),        // bottom
        COLUMN,                           // middle
        Shapes.or(COLUMN, CAP),           // top
    };

    public final boolean compressed;

    public SmokestackBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
        registerDefaultState(stateDefinition.any().setValue(SHAPE, Shape.SINGLE));
    }

    private static TagKey<Block> tag(String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE);
    }

    private boolean joins(BlockState other) {
        return other.is(this);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        return defaultBlockState().setValue(SHAPE, Shape.of(joins(context.getLevel().getBlockState(pos.below())),
            joins(context.getLevel().getBlockState(pos.above()))));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        if (direction.getAxis() != Direction.Axis.Y)
            return state;
        Shape current = state.getValue(SHAPE);
        boolean below = direction == Direction.DOWN ? joins(neighbour) : current == Shape.MIDDLE || current == Shape.TOP;
        boolean above = direction == Direction.UP ? joins(neighbour) : current == Shape.MIDDLE || current == Shape.BOTTOM;
        return state.setValue(SHAPE, Shape.of(below, above));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(SHAPE).ordinal()];
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    // ---- Boiler refresh -----------------------------------------------------------------------------------------

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this))
            SmokestackDraft.notifyBoiler(level, pos, this);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!newState.is(this))
            SmokestackDraft.notifyBoiler(level, pos, this);
    }

    // ---- Smoke --------------------------------------------------------------------------------------------------

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(SHAPE).hasCap() || random.nextInt(3) != 0)
            return;
        BlockPos.MutableBlockPos bottom = pos.mutable();
        int guard = 0;
        while (guard++ < SmokestackDraft.COMPRESSED_CAP && level.getBlockState(bottom.below()).is(this))
            bottom.move(Direction.DOWN);
        if (!hostBurns(level, bottom.below(), random))
            return;
        level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
            pos.getX() + 0.5 + random.nextDouble() / 3 * (random.nextBoolean() ? 1 : -1), pos.getY() + 1,
            pos.getZ() + 0.5 + random.nextDouble() / 3 * (random.nextBoolean() ? 1 : -1), 0, 0.07, 0);
    }

    /** Whether the host under the column is lit: LIT or a heat level on the block, or a lit controller in a shell below. */
    private static boolean hostBurns(Level level, BlockPos below, RandomSource random) {
        BlockState state = level.getBlockState(below);
        if (state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT))
            return true;
        if (state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL) && state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != HeatLevel.NONE)
            return true;
        // A Blast Furnace / Coke Oven shell: look for its lit controller (their LIT is the glow state).
        boolean shell = state.is(BF_SHELL) || state.is(BF_COMPRESSED_SHELL)
            || state.getBlock() instanceof com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvenBricksBlock;
        if (!shell)
            return false;
        for (BlockPos p : BlockPos.betweenClosed(below.offset(-4, -6, -4), below.offset(4, 0, 4))) {
            BlockState other = level.getBlockState(p);
            if ((other.getBlock() instanceof BlastFurnaceControllerBlock || other.getBlock() instanceof CokeOvenControllerBlock)
                && other.getValue(BlockStateProperties.LIT))
                return true;
        }
        return false;
    }
}
