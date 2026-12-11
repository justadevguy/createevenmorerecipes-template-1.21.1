package com.more_recipes.even_more_recipes.homestead.herbalism;

import com.more_recipes.even_more_recipes.homestead.HomesteadAdvancements;
import com.more_recipes.even_more_recipes.homestead.materials.HomesteadMaterials;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Kinetic sharpening bench: right-click with a tool/sword while spinning (>= 8 RPM) to apply 128 Honed uses.
 */
public class WhetstoneBenchBlock extends HorizontalKineticBlock implements IBE<WhetstoneBenchBlockEntity> {

    public WhetstoneBenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof DiggerItem || stack.getItem() instanceof SwordItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(level.getBlockEntity(pos) instanceof WhetstoneBenchBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (Math.abs(be.getSpeed()) < 8.0f || be.isOverStressed()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.whetstone.too_slow"), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            stack.set(HomesteadMaterials.HONED_USES.get(), 128);
            level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0f, 1.1f);
            if (player instanceof ServerPlayer sp) {
                HomesteadAdvancements.TOOL_HONED.get().trigger(sp);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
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
    public Class<WhetstoneBenchBlockEntity> getBlockEntityClass() {
        return WhetstoneBenchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WhetstoneBenchBlockEntity> getBlockEntityType() {
        return HomesteadHerbalism.WHETSTONE_BENCH_BE.get();
    }
}
