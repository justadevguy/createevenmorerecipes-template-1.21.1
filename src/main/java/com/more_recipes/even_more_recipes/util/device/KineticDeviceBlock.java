package com.more_recipes.even_more_recipes.util.device;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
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

/** The block of a {@link KineticDevice}: a horizontal kinetic block with shafts on its facing axis, plus what {@link DeviceBlock} does. */
public class KineticDeviceBlock<BE extends KineticDevice> extends HorizontalKineticBlock implements IBE<BE> {
    private final Class<BE> beClass;
    private final Supplier<BlockEntityType<? extends BE>> beType;

    public KineticDeviceBlock(Properties properties, Class<BE> beClass, Supplier<BlockEntityType<? extends BE>> beType) {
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
        return level.getBlockEntity(pos) instanceof Device device
            ? DeviceClicks.insert(device, stack, level, player, hand)
            : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return level.getBlockEntity(pos) instanceof Device device ? DeviceClicks.take(device, level, player) : InteractionResult.PASS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof Device device ? device.parts().comparatorSignal() : 0;
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return beClass;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, beType.get()); // a twin (BlockKit.twins) has its own type
    }
}
