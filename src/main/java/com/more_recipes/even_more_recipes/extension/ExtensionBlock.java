package com.more_recipes.even_more_recipes.extension;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import com.more_recipes.even_more_recipes.industry4.Industry4;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An Extension: bolts onto the side of a host machine ({@link ExtensionKind}) and, turning faster, makes it work faster.
 * FACING points at the host, the shaft input is on the back. One class for every host: the kind says what it attaches
 * to, {@code thermal} is the forged tier (1.5x the boost for 2x the stress). Each registered block has its own
 * {@code BlockEntityType} (see {@link Extensions}); the Fan Extensions subclass this with their own block entity.
 */
public class ExtensionBlock extends DirectionalKineticBlock implements IBE<ExtensionBlockEntity> {

    private final ExtensionKind kind;
    private final boolean thermal;
    private final java.util.function.Supplier<? extends BlockEntityType<? extends ExtensionBlockEntity>> type;

    public ExtensionBlock(Properties properties, ExtensionKind kind, boolean thermal,
                          java.util.function.Supplier<? extends BlockEntityType<? extends ExtensionBlockEntity>> type) {
        super(properties);
        this.kind = kind;
        this.thermal = thermal;
        this.type = type;
    }

    public ExtensionKind kind() {
        return kind;
    }

    public boolean thermal() {
        return thermal;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        if (!sneaking) {
            LevelReader level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            // Prefer the machine that was clicked on, then any other host touching this spot.
            Direction towardsClicked = context.getClickedFace().getOpposite();
            if (kind.hasHost(level, pos, towardsClicked))
                return defaultBlockState().setValue(FACING, towardsClicked);
            for (Direction direction : Direction.values())
                if (kind.hasHost(level, pos, direction))
                    return defaultBlockState().setValue(FACING, direction);
        }
        // No host nearby (or sneaking): Create's normal directional placement (turns towards a neighbouring shaft).
        return super.getStateForPlacement(context);
    }

    /** A Carbon Steel Saw Blade fits a Saw and Drill Extension (Industry IV); the item is used up. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (kind != ExtensionKind.CUTTER || !stack.is(Industry4.CARBON_STEEL_SAW_BLADE.get()))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        ExtensionBlockEntity extension = at(level, pos);
        if (extension == null || !extension.canFitBlade())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            extension.setBlade(true);
            if (!player.getAbilities().instabuild)
                stack.shrink(1);
            level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.5f, 1.4f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Sneak + empty hand takes the blade back out. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        ExtensionBlockEntity extension = kind == ExtensionKind.CUTTER && player.isShiftKeyDown() ? at(level, pos) : null;
        if (extension == null || !extension.hasBlade())
            return super.useWithoutItem(state, level, pos, player, hit);
        if (!level.isClientSide) {
            extension.setBlade(false);
            player.getInventory().placeItemBackInInventory(new ItemStack(Industry4.CARBON_STEEL_SAW_BLADE.get()));
            level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4f, 1.0f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
                                boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ExtensionBlockEntity extension)
            extension.refreshHost();
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ExtensionBlockEntity extension ? extension.signal() : 0;
    }

    @Override
    public Class<ExtensionBlockEntity> getBlockEntityClass() {
        return ExtensionBlockEntity.class;
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntityType<? extends ExtensionBlockEntity> getBlockEntityType() {
        return type.get();
    }

    /** The block entity of {@code state}'s block at {@code pos}, if it is one of ours. */
    public static @Nullable ExtensionBlockEntity at(LevelReader level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof ExtensionBlockEntity extension ? extension : null;
    }
}
