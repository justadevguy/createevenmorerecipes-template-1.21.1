package com.more_recipes.even_more_recipes.fluids2.cask;

import java.util.function.Supplier;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * A Wooden Cask of one wood ({@code oak}, {@code spruce}, {@code dark_oak}, {@code cherry}, {@code acacia}). Buckets and
 * other fluid containers fill and empty it; a click with a recipe item puts it in a slot, an empty-handed click takes the
 * items back out. The wood decides which aging recipes the cask runs.
 */
public class CaskBlock extends Block implements IBE<CaskBlockEntity> {

    private final String wood;
    private final Supplier<? extends BlockEntityType<? extends CaskBlockEntity>> type;

    public CaskBlock(Properties properties, String wood, Supplier<? extends BlockEntityType<? extends CaskBlockEntity>> type) {
        super(properties);
        this.wood = wood;
        this.type = type;
    }

    public String wood() {
        return wood;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        CaskBlockEntity cask = getBlockEntity(level, pos);
        if (cask == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, cask.fluidHandler()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        if (!cask.core().isRecipeItem(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemStack rest = stack.copy();
        for (int slot = 0; slot < cask.core().items.getSlots() && !rest.isEmpty(); slot++)
            rest = cask.core().items.insertItem(slot, rest, false);
        if (rest.getCount() != stack.getCount() && !player.getAbilities().instabuild)
            player.setItemInHand(hand, rest);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, cask -> {
            for (int slot = 0; slot < cask.core().items.getSlots(); slot++) {
                ItemStack inSlot = cask.core().items.getStackInSlot(slot);
                if (inSlot.isEmpty())
                    continue;
                player.getInventory().placeItemBackInInventory(inSlot.copy());
                cask.core().items.setStackInSlot(slot, ItemStack.EMPTY);
            }
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<CaskBlockEntity> getBlockEntityClass() {
        return CaskBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CaskBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
