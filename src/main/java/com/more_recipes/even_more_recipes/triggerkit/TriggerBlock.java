package com.more_recipes.even_more_recipes.triggerkit;

import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.core.Direction;
import com.more_recipes.even_more_recipes.court.BoundVex;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TriggerBlock extends Block implements IBE<TriggerBlockEntity>, SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty ON = BooleanProperty.create("on");
    public static final IntegerProperty ORDER = IntegerProperty.create("order", 1, 4);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public final TriggerSpec spec;
    private final VoxelShape[] shapes = new VoxelShape[4];

    public TriggerBlock(Properties properties, TriggerSpec spec) {
        super(properties);
        this.spec = spec;
        for (int turn = 0; turn < 4; turn++) {
            VoxelShape all = Shapes.empty();
            for (double[] box : spec.boxes()) {
                double[] at = { box[0], box[2], box[3], box[5] }; // x1 z1 x2 z2, turned a quarter at a time
                for (int i = 0; i < turn; i++)
                    at = new double[] { 16 - at[3], at[0], 16 - at[1], at[2] };
                all = Shapes.or(all, Block.box(at[0], Math.max(box[1], 0), at[1], at[2], box[4], at[3]));
            }
            shapes[turn] = all;
        }
        registerDefaultState(stateDefinition.any().setValue(ON, false).setValue(ORDER, 1).setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ON, ORDER, FACING, WATERLOGGED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes[(state.getValue(FACING).get2DDataValue() + 2) % 4];
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, spec.facing() ? context.getHorizontalDirection().getOpposite() : Direction.NORTH)
            .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos,
                                     BlockPos otherPos) {
        if (state.getValue(WATERLOGGED))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return super.updateShape(state, side, other, level, pos, otherPos);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (spec.collide().equals("none"))
            return Shapes.empty();
        VoxelShape shape = getShape(state, level, pos, context);
        return spec.collide().equals("tall") ? Shapes.or(shape, shape.move(0, 0.5, 0)) : shape;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return !spec.collide().equals("tall") && super.isPathfindable(state, type);
    }

    /** Whether "near", "step", "touch" and "slow" notice this one. */
    boolean notices(Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive() || entity.isSpectator())
            return false;
        boolean player = entity instanceof Player;
        boolean enemy = entity instanceof Enemy && !BoundVex.isBound(entity);
        return switch (spec.who()) {
            case "enemy" -> enemy;
            case "any" -> player || enemy;
            default -> player;
        };
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (spec.slow() <= 0 && spec.when() != TriggerSpec.When.TOUCH || !notices(entity))
            return;
        if (spec.slow() > 0)
            entity.makeStuckInBlock(state, new Vec3(spec.slow(), spec.slow(), spec.slow()));
        if (!level.isClientSide && spec.when() == TriggerSpec.When.TOUCH)
            withBlockEntityDo(level, pos, be -> be.touched((LivingEntity) entity));
    }

    private void setOff(Level level, BlockPos pos, Player player) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.activate(player));
    }

    private boolean takes(ItemStack stack) {
        String item = spec.item();
        if (item.startsWith("#"))
            return stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(item.substring(1))));
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(item);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (spec.when() != TriggerSpec.When.USE || !spec.item().isEmpty())
            return InteractionResult.PASS;
        setOff(level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (spec.when() != TriggerSpec.When.USE || spec.item().isEmpty() || !takes(stack) || state.getValue(ON))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && spec.consume()) {
            if (stack.isDamageableItem())
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            else
                stack.consume(1, player);
        }
        setOff(level, pos, player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && spec.when() == TriggerSpec.When.STEP && notices(entity) && !entity.isSteppingCarefully())
            withBlockEntityDo(level, pos, be -> be.touched((LivingEntity) entity));
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (spec.when() == TriggerSpec.When.SHOT)
            setOff(level, hit.getBlockPos(), projectile.getOwner() instanceof Player player ? player : null);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (spec.when() == TriggerSpec.When.BREAK && level instanceof ServerLevel && !player.isCreative())
            setOff(level, pos, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public Class<TriggerBlockEntity> getBlockEntityClass() {
        return TriggerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TriggerBlockEntity> getBlockEntityType() {
        return TriggerKit.BLOCKS.get(spec.id()).type();
    }
}
