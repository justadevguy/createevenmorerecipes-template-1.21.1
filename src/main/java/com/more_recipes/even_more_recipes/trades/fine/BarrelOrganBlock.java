package com.more_recipes.even_more_recipes.trades.fine;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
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
 * The Barrel Organ (chat 8, Brass): a kinetic music box. A shaft through the block (the facing axis) drives it; with a punched Music
 * Roll inside it plays the next note every {@code 160 / RPM} ticks. Right-click with a roll to load it, sneak with an empty hand to take
 * it out. A redstone signal pauses it; a comparator reads how far into the tune it is.
 */
public class BarrelOrganBlock extends HorizontalKineticBlock implements IBE<BarrelOrganBlockEntity> {

    public BarrelOrganBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof BarrelOrganBlockEntity be ? be.progress() : 0;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof MusicRollItem))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BarrelOrganBlockEntity be) {
            if (!be.roll().isEmpty()) {
                player.displayClientMessage(Component.translatable("createevenmorerecipes.barrel_organ.full"), true);
            } else {
                be.insert(stack.copyWithCount(1));
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.barrel_organ.loaded",
                    Component.translatable("createevenmorerecipes.trades.tune." + OrganTunes.name(be.roll()))), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BarrelOrganBlockEntity be) {
            if (be.roll().isEmpty()) {
                player.displayClientMessage(Component.translatable("createevenmorerecipes.barrel_organ.empty"), true);
            } else if (player.isShiftKeyDown()) {
                player.getInventory().placeItemBackInInventory(be.take());
            } else {
                player.displayClientMessage(Component.translatable("createevenmorerecipes.barrel_organ.loaded",
                    Component.translatable("createevenmorerecipes.trades.tune." + OrganTunes.name(be.roll()))), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<BarrelOrganBlockEntity> getBlockEntityClass() {
        return BarrelOrganBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BarrelOrganBlockEntity> getBlockEntityType() {
        return Finecraft.BARREL_ORGAN_BE.get();
    }
}
