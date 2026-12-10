package com.more_recipes.even_more_recipes.hardware.kinetic;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Torsion Spring Accumulator: winds up when unpowered, discharges a kinetic burst when powered by Redstone.
 */
public class TorsionSpringBlock extends DirectionalKineticBlock implements IBE<TorsionSpringBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public enum Tier {
        IRON(400, 4.0f, 16.0f, 32.0f),
        STEEL(800, 6.0f, 32.0f, 32.0f),
        TITANIUM(1600, 8.0f, 64.0f, 64.0f);

        public final int maxTicks;
        public final float chargeImpact;
        public final float outputCapacity;
        public final float outputSpeed;

        Tier(int maxTicks, float chargeImpact, float outputCapacity, float outputSpeed) {
            this.maxTicks = maxTicks;
            this.chargeImpact = chargeImpact;
            this.outputCapacity = outputCapacity;
            this.outputSpeed = outputSpeed;
        }
    }

    private final Tier tier;

    public TorsionSpringBlock(Properties properties, Tier tier) {
        super(properties);
        this.tier = tier;
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    public Tier tier() {
        return tier;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction dir = getPreferredFacing(context);
        if (dir == null) {
            dir = context.getNearestLookingDirection().getOpposite();
        }
        return defaultBlockState()
            .setValue(FACING, dir)
            .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
            BlockPos neighborPos, boolean isMoving) {
        if (level.isClientSide) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_ALL);
            withBlockEntityDo(level, pos, TorsionSpringBlockEntity::onRedstoneChanged);
        }
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING);
    }

    @Override
    public Class<TorsionSpringBlockEntity> getBlockEntityClass() {
        return TorsionSpringBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TorsionSpringBlockEntity> getBlockEntityType() {
        return switch (tier) {
            case IRON -> HardwareKinetic.IRON_TORSION_BE.get();
            case STEEL -> HardwareKinetic.STEEL_TORSION_BE.get();
            case TITANIUM -> HardwareKinetic.TITANIUM_TORSION_BE.get();
        };
    }
}
