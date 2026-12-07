package com.more_recipes.even_more_recipes.lubrication.central;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * Central Lubricator: a steel-cased tank on a shaft ({@code AXIS}) that oils every machine on its network within 16
 * blocks and, on Gear Oil or Synthetic Lubricant, the network's stress like a Lubricator. {@code OILED} is set while
 * it works. Fill it by pipe or Fluid Canister; Spent Oil comes out of the same faces.
 */
public class CentralLubricatorBlock extends RotatedPillarKineticBlock implements IBE<CentralLubricatorBlockEntity> {

    public static final BooleanProperty OILED = BooleanProperty.create("oiled");

    public CentralLubricatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OILED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OILED);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.SUCCESS;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(OILED) || random.nextInt(4) != 0)
            return;
        double x = pos.getX() + .2 + random.nextDouble() * .6;
        double z = pos.getZ() + .2 + random.nextDouble() * .6;
        level.addParticle(ParticleTypes.DRIPPING_HONEY, x, pos.getY() - .02, z, 0, 0, 0);
    }

    @Override
    public Class<CentralLubricatorBlockEntity> getBlockEntityClass() {
        return CentralLubricatorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CentralLubricatorBlockEntity> getBlockEntityType() {
        return CentralLubricators.CENTRAL_LUBRICATOR_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
