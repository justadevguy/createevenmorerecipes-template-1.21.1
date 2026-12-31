package com.more_recipes.even_more_recipes.workshop.generator;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** A generator of {@link GeneratorKit}: its front faces the player, the shaft is at the back. */
public class GeneratorBlock extends HorizontalKineticBlock implements IBE<GeneratorBlockEntity> {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final GeneratorSpec spec;
    private final boolean compressed;
    private final Supplier<BlockEntityType<GeneratorBlockEntity>> type;

    GeneratorBlock(Properties properties, GeneratorSpec spec, boolean compressed, Supplier<BlockEntityType<GeneratorBlockEntity>> type) {
        super(properties);
        this.spec = spec;
        this.compressed = compressed;
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    public GeneratorSpec spec() {
        return spec;
    }

    public int factor() {
        return compressed ? GeneratorSpec.COMPRESSED_FACTOR : 1;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(LIT));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredHorizontalFacing(context);
        if (preferred != null && (context.getPlayer() == null || !context.getPlayer().isShiftKeyDown()))
            return defaultBlockState().setValue(HORIZONTAL_FACING, preferred.getOpposite());
        return super.getStateForPlacement(context);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(HORIZONTAL_FACING).getOpposite();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if ((spec.tank() > 0 || spec.exhaust() != null) && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        if (spec.itemTicks(stack) <= 0)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, generator -> {
                ItemStack rest = ItemHandlerHelper.insertItem(generator.itemHandler(), stack.copy(), false);
                if (!player.getAbilities().instabuild)
                    player.setItemInHand(hand, rest);
            });
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && (spec.source() == GeneratorSpec.Source.NONE || spec.heat()) && random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 0, 0.02, 0);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(GeneratorBlockEntity::analog).orElse(0);
    }

    @Override
    public Class<GeneratorBlockEntity> getBlockEntityClass() {
        return GeneratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GeneratorBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
