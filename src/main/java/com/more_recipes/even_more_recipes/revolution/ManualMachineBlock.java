package com.more_recipes.even_more_recipes.revolution;

import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Base of the Revolution kinetic machines a player feeds by hand: a horizontal-facing shaft block (shafts on both ends of
 * the facing axis) that forwards clicks to its {@link ManualMachine} block entity. Each machine keeps its <b>own</b>
 * {@code BlockEntityType} (passed as a supplier, resolved lazily) and only adds what differs.
 */
public abstract class ManualMachineBlock<BE extends KineticBlockEntity & ManualMachine> extends HorizontalKineticBlock
    implements IBE<BE> {

    private final Class<BE> beClass;
    private final Supplier<BlockEntityType<? extends BE>> beType;

    protected ManualMachineBlock(Properties properties, Class<BE> beClass, Supplier<BlockEntityType<? extends BE>> beType) {
        super(properties);
        this.beClass = beClass;
        this.beType = beType;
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        return ManualMachine.insert(this, stack, level, pos, player, hand);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return ManualMachine.extract(this, level, pos, player);
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return beClass;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return beType.get();
    }
}
