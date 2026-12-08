package com.more_recipes.even_more_recipes.kinetic.wireless;

import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Kinetic Transmitter and Kinetic Receiver: a steel casing on a horizontal shaft ({@code HORIZONTAL_AXIS}) with an
 * antenna on its top deck, between the two frequency slots. The shaft is horizontal so the antenna and the slots always
 * face up; a vertical line reaches it through a gearbox. {@code LINKED} lights the lamp on the deck.
 */
public abstract class KineticWirelessBlock<T extends KineticBlockEntity> extends HorizontalAxisKineticBlock implements IBE<T> {

    public static final BooleanProperty LINKED = BooleanProperty.create("linked");

    /** The casing's top deck, in pixels: the frequency slots lie on it and the antenna stands on it. */
    public static final float DECK = 12;

    private static final VoxelShape SHAPE = Shapes.or(
        Block.box(0, 0, 0, 16, DECK, 16),
        Block.box(6, DECK, 6, 10, 16, 10));

    protected KineticWirelessBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LINKED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LINKED);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Both blocks' stress (or capacity) is whatever the link carries, so item tooltips don't quote one. */
    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** Sets the lamp, only when it changes (a property change keeps the block entity and its kinetics). */
    public static void setLinked(KineticBlockEntity be, boolean linked) {
        BlockState state = be.getBlockState();
        if (be.getLevel() != null && state.hasProperty(LINKED) && state.getValue(LINKED) != linked)
            be.getLevel().setBlock(be.getBlockPos(), state.setValue(LINKED, linked), Block.UPDATE_ALL);
    }

    public static class Transmitter extends KineticWirelessBlock<KineticTransmitterBlockEntity> {

        public Transmitter(Properties properties) {
            super(properties);
        }

        @Override
        public Class<KineticTransmitterBlockEntity> getBlockEntityClass() {
            return KineticTransmitterBlockEntity.class;
        }

        @Override
        public net.minecraft.world.level.block.entity.BlockEntityType<? extends KineticTransmitterBlockEntity> getBlockEntityType() {
            return KineticWireless.TRANSMITTER_BE.get();
        }
    }

    public static class Receiver extends KineticWirelessBlock<KineticReceiverBlockEntity> {

        public Receiver(Properties properties) {
            super(properties);
        }

        /** Quartz Q9: an Ender Amplifier is fitted by right-click (one per receiver). */
        @Override
        protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state,
                net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.world.entity.player.Player player,
                net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
            if (!com.more_recipes.even_more_recipes.quartz.ender.EnderAmplifier.matches(stack))
                return super.useItemOn(stack, state, level, pos, player, hand, hit);
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof KineticReceiverBlockEntity receiver
                && receiver.fitEnderAmplifier()) {
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 0.6f);
            }
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public Class<KineticReceiverBlockEntity> getBlockEntityClass() {
            return KineticReceiverBlockEntity.class;
        }

        @Override
        public net.minecraft.world.level.block.entity.BlockEntityType<? extends KineticReceiverBlockEntity> getBlockEntityType() {
            return KineticWireless.RECEIVER_BE.get();
        }
    }
}
