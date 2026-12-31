package com.more_recipes.even_more_recipes.supply.tracking;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.logistics2.inline.InlineBlock;
import com.more_recipes.even_more_recipes.supply.SupplyChain;
import com.simibubi.create.content.logistics.box.PackageItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Scan Post: an inline machine that records every tracked package passing it under its name. Right-click with a
 * package to scan it by hand (numbering it if needed), with a name tag to name the post. Comparator 15 just after a scan.
 */
public class ScanPostBlock extends InlineBlock<ScanPostBlockEntity> {

    public static final MapCodec<ScanPostBlock> CODEC = simpleCodec(ScanPostBlock::new);

    public ScanPostBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        boolean tag = stack.is(Items.NAME_TAG);
        if (!tag && !PackageItem.isPackage(stack))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof ScanPostBlockEntity post) {
            if (tag) {
                post.setName(Tracking.name(stack, ""));
            } else {
                int number = post.scanByHand(server, stack);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.scan_post.scanned", number), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ScanPostBlockEntity post ? post.signal() : 0;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.updateNeighbourForOutputSignal(pos, this);
    }

    @Override
    public Class<ScanPostBlockEntity> getBlockEntityClass() {
        return ScanPostBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ScanPostBlockEntity> getBlockEntityType() {
        return SupplyChain.SCAN_POST_BE.get();
    }
}
