package com.more_recipes.even_more_recipes.awayfactory;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.jetbrains.annotations.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;

/** The Factory Ledger: measures a factory while it is loaded and pays its work out of real inputs after its chunks were away. */
public class FactoryLedgerBlock extends HorizontalFacingBlock implements IBE<FactoryLedgerBlockEntity>, IWrenchable {

    public final LedgerTier tier;

    public FactoryLedgerBlock(Properties properties, LedgerTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player && !(player instanceof FakePlayer))
            withBlockEntityDo(level, pos, be -> be.setOwner(player));
    }

    /** An empty hand starts (or restarts) the measurement. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(FactoryLedgerBlockEntity.TIME_UPGRADE) && !stack.is(FactoryLedgerBlockEntity.EFFICIENCY_UPGRADE))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> {
                Component refused = be.install(stack);
                if (refused != null)
                    player.displayClientMessage(refused.copy().withStyle(ChatFormatting.RED), true);
                else if (!player.getAbilities().instabuild)
                    stack.shrink(1);
            });
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(FactoryLedgerBlockEntity::comparatorLevel).orElse(0);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> player.displayClientMessage(be.startMeasuring(), true));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, FactoryLedgerBlockEntity::dismantle);
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<FactoryLedgerBlockEntity> getBlockEntityClass() {
        return FactoryLedgerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FactoryLedgerBlockEntity> getBlockEntityType() {
        return AwayFactory.ledgerType(tier);
    }
}
