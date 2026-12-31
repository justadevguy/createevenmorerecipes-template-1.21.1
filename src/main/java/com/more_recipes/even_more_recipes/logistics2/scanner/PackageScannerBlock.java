package com.more_recipes.even_more_recipes.logistics2.scanner;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.more_recipes.even_more_recipes.logistics2.inline.InlineBlock;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Package Scanner: packages pass through it (belt, chute, funnel, port) and it reports them: a redstone pulse or a held
 * strength, and a Display Link source. The lens on its front glows while the signal is above 0.
 */
public class PackageScannerBlock extends InlineBlock<PackageScannerBlockEntity> {

    public static final MapCodec<PackageScannerBlock> CODEC = simpleCodec(PackageScannerBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public PackageScannerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(POWERED));
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof PackageScannerBlockEntity scanner ? scanner.signal() : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PackageScannerBlockEntity scanner ? scanner.signal() : 0;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown())
            return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PackageScannerBlockEntity scanner) {
            scanner.resetCount();
            player.displayClientMessage(Component.translatable("message.createevenmorerecipes.package_scanner.reset"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The scheduled end of a pulse. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof PackageScannerBlockEntity scanner)
            scanner.endPulse();
    }

    @Override
    public Class<PackageScannerBlockEntity> getBlockEntityClass() {
        return PackageScannerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PackageScannerBlockEntity> getBlockEntityType() {
        return Logistics2.PACKAGE_SCANNER_BE.get();
    }
}
