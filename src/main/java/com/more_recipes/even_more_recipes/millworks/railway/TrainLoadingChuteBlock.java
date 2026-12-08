package com.more_recipes.even_more_recipes.millworks.railway;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A Steel chute that hangs over a track and loads or unloads the stopped carriage below it; a wrench flips MODE. */
public class TrainLoadingChuteBlock extends Block implements IBE<TrainLoadingChuteBlockEntity>, IWrenchable {

    public static final MapCodec<TrainLoadingChuteBlock> CODEC = simpleCodec(TrainLoadingChuteBlock::new);
    public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);

    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 6, 2, 14, 16, 14), Block.box(3, 0, 3, 13, 6, 13));

    public TrainLoadingChuteBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(MODE, Mode.LOAD));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MODE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            level.setBlockAndUpdate(context.getClickedPos(), state.cycle(MODE));
            IWrenchable.playRotateSound(level, context.getClickedPos());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(TrainLoadingChuteBlockEntity::signal).orElse(0);
    }

    @Override
    public Class<TrainLoadingChuteBlockEntity> getBlockEntityClass() {
        return TrainLoadingChuteBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TrainLoadingChuteBlockEntity> getBlockEntityType() {
        return RailWorks.TRAIN_LOADING_CHUTE_BE.get();
    }

    /** LOAD moves items from the inventory above into the carriage, UNLOAD the other way. */
    public enum Mode implements StringRepresentable {
        LOAD, UNLOAD;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }
}
