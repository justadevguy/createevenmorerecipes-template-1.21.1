package com.more_recipes.even_more_recipes.fluids.loading;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.millworks.railway.StackedBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * A two-tall loading arm: the bottom part holds the tank and the block entity, the top part is the swivel post (the arm itself
 * is drawn by a renderer). A wrench flips MODE (LOAD / UNLOAD) on both parts.
 */
public class FluidLoadingArmBlock extends StackedBlock implements IBE<FluidLoadingArmBlockEntity>, IWrenchable {

    public static final MapCodec<FluidLoadingArmBlock> CODEC = simpleCodec(FluidLoadingArmBlock::new);
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);

    private static final VoxelShape BOTTOM = Block.box(1, 0, 1, 15, 16, 15);
    private static final VoxelShaper TOP = VoxelShaper.forHorizontal(
        Shapes.or(Block.box(4, 0, 4, 12, 12, 12), Block.box(5, 6, 0, 11, 12, 4)), Direction.NORTH);

    public FluidLoadingArmBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(PART, Part.BOTTOM)
            .setValue(MODE, Mode.LOAD));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, MODE);
    }

    @Override
    protected int parts() {
        return 2;
    }

    @Override
    protected int partOf(BlockState state) {
        return state.getValue(PART).ordinal();
    }

    @Override
    protected BlockState withPart(BlockState state, int part) {
        return state.setValue(PART, Part.values()[part]);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(PART) == Part.BOTTOM ? BOTTOM : TOP.get(state.getValue(FACING));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return partOf(state) == 0 ? IBE.super.newBlockEntity(pos, state) : null;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            BlockPos base = context.getClickedPos().below(partOf(state));
            for (int i = 0; i < parts(); i++) {
                BlockState part = level.getBlockState(base.above(i));
                if (part.is(this))
                    level.setBlock(base.above(i), part.cycle(MODE), Block.UPDATE_ALL);
            }
            IWrenchable.playRotateSound(level, context.getClickedPos());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The default dismantle would drop nothing from the top part, so it always works on the bottom part. */
    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel serverLevel))
            return InteractionResult.SUCCESS;
        BlockPos base = context.getClickedPos().below(partOf(state));
        BlockState baseState = level.getBlockState(base);
        Player player = context.getPlayer();
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(level, base, baseState, player);
        NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled())
            return InteractionResult.SUCCESS;
        if (player != null && !player.isCreative())
            Block.getDrops(baseState, serverLevel, base, level.getBlockEntity(base), player, context.getItemInHand())
                .forEach(stack -> player.getInventory().placeItemBackInInventory(stack));
        level.setBlock(base.above(), Blocks.AIR.defaultBlockState(),
            Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_KNOWN_SHAPE);
        level.destroyBlock(base, false);
        IWrenchable.playRemoveSound(level, base);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockPos base = pos.below(partOf(state));
        return getBlockEntityOptional(level, base).map(FluidLoadingArmBlockEntity::signal).orElse(0);
    }

    @Override
    public Class<FluidLoadingArmBlockEntity> getBlockEntityClass() {
        return FluidLoadingArmBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FluidLoadingArmBlockEntity> getBlockEntityType() {
        return FluidLoadingArms.FLUID_LOADING_ARM_BE.get();
    }

    public enum Part implements StringRepresentable {
        BOTTOM, TOP;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** LOAD moves fluid from the arm's tank into the carriages, UNLOAD the other way. */
    public enum Mode implements StringRepresentable {
        LOAD, UNLOAD;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }
}
