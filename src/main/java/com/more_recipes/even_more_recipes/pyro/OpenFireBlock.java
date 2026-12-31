package com.more_recipes.even_more_recipes.pyro;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Fire Pit, Bonfire and Fireplace: one block class, {@link Kind} sets the numbers. One fuel slot (right-click with a fuel, an empty
 * hand takes it back out, sneaking too), lit by an ignition tool ({@link Ignitable}), Flint and Steel or a Fire Charge. The Bonfire sets
 * your respawn point while lit (empty hand) and respawns you beside it only while it still burns.
 */
public class OpenFireBlock extends Block implements EntityBlock, Ignitable {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    /** Per kind: id, light, warmth radius, fuel ticks spent per tick, goes out in rain, sets entities alight, Regeneration, shape. */
    public enum Kind {
        FIRE_PIT("fire_pit", 13, 4, 1f, true, true, false, Block.box(0, 0, 0, 16, 5, 16)),
        BONFIRE("bonfire", 15, 8, 2f, true, true, true, Block.box(1, 0, 1, 15, 14, 15)),
        FIREPLACE("fireplace", 14, 6, 0.5f, false, false, false, Block.box(0, 0, 0, 16, 16, 16));

        private final String id;
        private final int light;
        private final double radius;
        private final float burnRate;
        private final boolean rainSensitive, burnsEntities, regeneration;
        private final VoxelShape shape;

        Kind(String id, int light, double radius, float burnRate, boolean rainSensitive, boolean burnsEntities, boolean regeneration,
             VoxelShape shape) {
            this.id = id;
            this.light = light;
            this.radius = radius;
            this.burnRate = burnRate;
            this.rainSensitive = rainSensitive;
            this.burnsEntities = burnsEntities;
            this.regeneration = regeneration;
            this.shape = shape;
        }

        public String id() { return id; }
        public int light() { return light; }
        public double radius() { return radius; }
        public float burnRate() { return burnRate; }
        public boolean rainSensitive() { return rainSensitive; }
        public boolean burnsEntities() { return burnsEntities; }
        public boolean regeneration() { return regeneration; }
    }

    private final Kind kind;

    public OpenFireBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(BlockStateProperties.LIT, false));
    }

    public Kind kind() {
        return kind;
    }

    /** What may go into the fuel slot: anything that burns and leaves no container behind (not a lava bucket). */
    public static boolean isFuel(ItemStack stack) {
        return !stack.isEmpty() && !stack.hasCraftingRemainingItem() && PyroFuels.burnTime(stack) > 0;
    }

    public static int lightOf(BlockState state, Kind kind) {
        return state.getValue(BlockStateProperties.LIT) ? kind.light() : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BlockStateProperties.LIT);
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
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return kind.shape;
    }

    // ---- Lighting --------------------------------------------------------------------------------------------------------

    @Override
    public boolean canIgnite(Level level, BlockPos pos, BlockState state) {
        return !state.getValue(BlockStateProperties.LIT) && level.getBlockEntity(pos) instanceof OpenFireBlockEntity fire && fire.hasFuel()
            && !(kind.rainSensitive && level.isRainingAt(pos.above()));
    }

    @Override
    public boolean ignite(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
        level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1f, 1f);
        level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), 11);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return true;
    }

    // ---- Use -------------------------------------------------------------------------------------------------------------

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof OpenFireBlockEntity fire))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) {
            if (!canIgnite(level, pos, state))
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!level.isClientSide) {
                ignite(level, pos, state, player);
                if (stack.is(Items.FIRE_CHARGE))
                    stack.consume(1, player);
                else
                    stack.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!isFuel(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            int inserted = stack.getCount() - fire.fuel().insertItem(0, stack.copy(), false).getCount();
            if (inserted > 0) {
                if (!player.isCreative())
                    stack.shrink(inserted);
                fire.sync();
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (kind == Kind.BONFIRE && state.getValue(BlockStateProperties.LIT) && !player.isShiftKeyDown()) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                serverPlayer.setRespawnPosition(level.dimension(), pos, serverPlayer.getYRot(), false, true);
                level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 0.6f, 1.4f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.getBlockEntity(pos) instanceof OpenFireBlockEntity fire) {
            ItemStack taken = fire.fuel().extractItem(0, 64, false);
            if (taken.isEmpty())
                return InteractionResult.PASS;
            if (!level.isClientSide) {
                player.getInventory().placeItemBackInInventory(taken);
                fire.sync();
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    /** A lit Bonfire respawns you beside it (NeoForge calls this when your spawn point is a Bonfire); an unlit one does not. */
    @Override
    public Optional<ServerPlayer.RespawnPosAngle> getRespawnPosition(BlockState state, EntityType<?> type, LevelReader level, BlockPos pos,
                                                                     float orientation) {
        if (kind != Kind.BONFIRE || !state.getValue(BlockStateProperties.LIT))
            return Optional.empty();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos spot = pos.relative(dir);
            if (level.getBlockState(spot.below()).isFaceSturdy(level, spot.below(), Direction.UP) && level.getBlockState(spot).getCollisionShape(level, spot).isEmpty()
                && level.getBlockState(spot.above()).getCollisionShape(level, spot.above()).isEmpty())
                return Optional.of(ServerPlayer.RespawnPosAngle.of(Vec3.atBottomCenterOf(spot), pos));
        }
        return Optional.empty();
    }

    // ---- Comparator, drops, ticking --------------------------------------------------------------------------------------

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof OpenFireBlockEntity fire ? fire.comparator() : 0;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof OpenFireBlockEntity fire)
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), fire.fuel().getStackInSlot(0));
        super.onRemove(state, level, pos, newState, moving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OpenFireBlockEntity(Pyro.OPEN_FIRE_BE.get(), pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != Pyro.OPEN_FIRE_BE.get() ? null : (lvl, pos, st, be) -> ((OpenFireBlockEntity) be).serverTick();
    }

    // ---- Client ----------------------------------------------------------------------------------------------------------

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(BlockStateProperties.LIT))
            return;
        double x = pos.getX() + 0.5, z = pos.getZ() + 0.5;
        double top = pos.getY() + (kind == Kind.BONFIRE ? 0.9 : kind == Kind.FIRE_PIT ? 0.4 : 0.3);
        if (random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.FLAME, x + (random.nextDouble() - 0.5) * 0.5, top, z + (random.nextDouble() - 0.5) * 0.5, 0, 0.03, 0);
        if (random.nextInt(kind == Kind.FIREPLACE ? 6 : 4) == 0)
            level.addParticle(kind == Kind.BONFIRE ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.SMOKE, x, top + 0.3, z, 0, 0.06, 0);
        if (random.nextInt(kind == Kind.BONFIRE ? 6 : 30) == 0)
            level.addParticle(ParticleTypes.LAVA, x, top, z, 0, 0, 0);
        if (random.nextInt(60) == 0)
            level.playLocalSound(x, pos.getY() + 0.5, z, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6f,
                0.9f + random.nextFloat() * 0.3f, false);
    }
}
