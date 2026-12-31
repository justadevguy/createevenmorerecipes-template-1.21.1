package com.more_recipes.even_more_recipes.fluids3.power;

import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Heat Pump: a kinetic machine (shaft along FACING's axis) that, like the Heat Exchanger, reuses Create's
 * {@link BlazeBurnerBlock#HEAT_LEVEL}: {@link HeatLevel#KINDLED} (Heated) while it is lifting heat out of Warm Water for a hungry
 * machine above, {@link HeatLevel#NONE} otherwise. It never gives Superheated.
 */
public class HeatPumpBlock extends HorizontalKineticBlock implements IBE<HeatPumpBlockEntity>, Tiered {

    private final boolean compressed;

    public HeatPumpBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlazeBurnerBlock.HEAT_LEVEL);
        super.createBlockStateDefinition(builder);
    }

    public static HeatLevel heatOf(BlockState state) {
        return state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (heatOf(state) != HeatLevel.KINDLED || random.nextInt(6) != 0)
            return;
        if (level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 1.0,
                pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0.03, 0);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean compressedTier() {
        return compressed;
    }

    @Override
    public Class<HeatPumpBlockEntity> getBlockEntityClass() {
        return HeatPumpBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HeatPumpBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, compressed ? Power.COMPRESSED_HEAT_PUMP.type().get() : Power.HEAT_PUMP.type().get());
    }
}
