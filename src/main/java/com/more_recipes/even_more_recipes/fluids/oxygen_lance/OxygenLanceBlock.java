package com.more_recipes.even_more_recipes.fluids.oxygen_lance;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Oxygen Lance: a directional nozzle that injects Oxygen or Liquid Oxygen into an adjacent {@link OxygenBoostTarget}
 * (Blast Furnace Tuyere, Bessemer Converter, Steel Crucible, Hot Blast Stove) to raise temperature and processing speed.
 */
public class OxygenLanceBlock extends Block implements IBE<OxygenLanceBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = DirectionalBlock.FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public OxygenLanceBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace().getOpposite();
        if (context.getLevel().getBlockEntity(context.getClickedPos().relative(clicked)) instanceof OxygenBoostTarget)
            return defaultBlockState().setValue(FACING, clicked);
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection());
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof OxygenLanceBlockEntity lance)
            lance.onNeighbourChanged();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.SUCCESS;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT) || random.nextInt(3) != 0)
            return;
        Direction dir = state.getValue(FACING);
        double x = pos.getX() + 0.5 + dir.getStepX() * 0.45;
        double y = pos.getY() + 0.5 + dir.getStepY() * 0.45;
        double z = pos.getZ() + 0.5 + dir.getStepZ() * 0.45;
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, dir.getStepX() * 0.04, dir.getStepY() * 0.04, dir.getStepZ() * 0.04);
    }

    @Override
    public Class<OxygenLanceBlockEntity> getBlockEntityClass() {
        return OxygenLanceBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends OxygenLanceBlockEntity> getBlockEntityType() {
        return OxygenLances.BE.get();
    }
}
