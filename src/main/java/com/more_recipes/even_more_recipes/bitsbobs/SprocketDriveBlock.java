package com.more_recipes.even_more_recipes.bitsbobs;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Sprocket Chain Drive: a wheel on a shaft (the shaft runs along the block's axis). Click one with a vanilla chain,
 * then another sprocket on the same axis in a straight line within range, to link them; cut the newest link with an
 * empty hand while sneaking. A link costs {@link SprocketDrives#chainCost} chains, given back when it is cut or a
 * sprocket is broken.
 */
public class SprocketDriveBlock extends RotatedPillarKineticBlock implements IBE<SprocketDriveBlockEntity> {

    private static final String PENDING = "bitsbobs_pending_sprocket";
    private static final String PENDING_DIM = "bitsbobs_pending_sprocket_dim";

    private static final VoxelShape SHAPE_X = Shapes.or(Block.box(5, 1, 1, 11, 15, 15), Block.box(0, 6, 6, 16, 10, 10));
    private static final VoxelShape SHAPE_Y = Shapes.or(Block.box(1, 5, 1, 15, 11, 15), Block.box(6, 0, 6, 10, 16, 10));
    private static final VoxelShape SHAPE_Z = Shapes.or(Block.box(1, 1, 5, 15, 15, 11), Block.box(6, 6, 0, 10, 10, 16));

    private final SprocketDrives.Tier tier;

    public SprocketDriveBlock(Properties properties, SprocketDrives.Tier tier) {
        super(properties);
        this.tier = tier;
    }

    public SprocketDrives.Tier tier() {
        return tier;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AXIS)) {
            case X -> SHAPE_X;
            case Y -> SHAPE_Y;
            case Z -> SHAPE_Z;
        };
    }

    @Override
    public Class<SprocketDriveBlockEntity> getBlockEntityClass() {
        return SprocketDriveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SprocketDriveBlockEntity> getBlockEntityType() {
        return SprocketDrives.DRIVES.get(tier.id()).type().get();
    }

    // ---- Linking ------------------------------------------------------------------------------------------------

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.CHAIN))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;

        var data = player.getPersistentData();
        String dim = level.dimension().location().toString();
        if (!data.contains(PENDING) || !dim.equals(data.getString(PENDING_DIM))) {
            data.putLong(PENDING, pos.asLong());
            data.putString(PENDING_DIM, dim);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.sprocket.first"), true);
            return ItemInteractionResult.SUCCESS;
        }
        BlockPos first = BlockPos.of(data.getLong(PENDING));
        data.remove(PENDING);
        data.remove(PENDING_DIM);
        if (first.equals(pos)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.sprocket.cancelled"), true);
            return ItemInteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(first) instanceof SprocketDriveBlockEntity a)
            || !(level.getBlockEntity(pos) instanceof SprocketDriveBlockEntity b)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.sprocket.lost"), true);
            return ItemInteractionResult.SUCCESS;
        }
        String problem = check(a, b);
        if (problem != null) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.sprocket." + problem,
                Math.min(a.tier().range(), b.tier().range())), true);
            return ItemInteractionResult.SUCCESS;
        }
        int distance = first.distManhattan(pos);
        int cost = SprocketDrives.chainCost(distance);
        if (!player.isCreative() && stack.getCount() < cost) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.sprocket.need_chain", cost), true);
            return ItemInteractionResult.SUCCESS;
        }
        if (!player.isCreative())
            stack.shrink(cost);
        a.addLink(pos);
        b.addLink(first);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.sprocket.linked", distance), true);
        return ItemInteractionResult.SUCCESS;
    }

    /** Null when {@code a} and {@code b} can be linked, else the lang key suffix of the reason. */
    public static @Nullable String check(SprocketDriveBlockEntity a, SprocketDriveBlockEntity b) {
        BlockPos pa = a.getBlockPos(), pb = b.getBlockPos();
        Axis rotation = a.getBlockState().getValue(AXIS);
        if (b.getBlockState().getValue(AXIS) != rotation)
            return "axis";
        BlockPos diff = pb.subtract(pa);
        if (rotation.choose(diff.getX(), diff.getY(), diff.getZ()) != 0)
            return "aligned";
        int offAxes = 0;
        for (Axis axis : Axis.values())
            if (axis.choose(diff.getX(), diff.getY(), diff.getZ()) != 0)
                offAxes++;
        if (offAxes != 1)
            return "aligned";
        int distance = pa.distManhattan(pb);
        if (distance < 2)
            return "too_close";
        if (distance > Math.min(a.tier().range(), b.tier().range()))
            return "too_far";
        if (a.hasLinkTo(pb))
            return "already";
        if (!a.hasRoom() || !b.hasRoom())
            return "full";
        return null;
    }

    /** Sneak with an empty hand: cut the newest link and get its chains back. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (level.isClientSide)
            return level.getBlockEntity(pos) instanceof SprocketDriveBlockEntity be && !be.links().isEmpty()
                ? InteractionResult.SUCCESS : InteractionResult.PASS;
        if (level.getBlockEntity(pos) instanceof SprocketDriveBlockEntity be && !be.links().isEmpty()) {
            int cost = be.cutNewestLink();
            if (cost > 0 && !player.isCreative())
                player.getInventory().placeItemBackInInventory(new ItemStack(Items.CHAIN, cost));
            player.displayClientMessage(Component.translatable("createevenmorerecipes.sprocket.cut"), true);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
