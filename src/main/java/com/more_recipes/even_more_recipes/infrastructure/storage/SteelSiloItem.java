package com.more_recipes.even_more_recipes.infrastructure.storage;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryWandItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Placing a silo block on the top or bottom face of a wide silo fills the whole layer, like Create's Item Vault. */
public class SteelSiloItem extends BlockItem {

    public SteelSiloItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        InteractionResult result = super.place(ctx);
        if (result.consumesAction())
            tryMultiPlace(ctx);
        return result;
    }

    private void tryMultiPlace(BlockPlaceContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null || player.isShiftKeyDown())
            return;
        Direction face = ctx.getClickedFace();
        if (!face.getAxis().isVertical())
            return;
        ItemStack stack = ctx.getItemInHand();
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockPos placedOnPos = pos.relative(face.getOpposite());
        if (!(level.getBlockState(placedOnPos).getBlock() instanceof SteelSiloBlock))
            return;
        if (SymmetryWandItem.presentInHotbar(player))
            return;
        SteelSiloBlockEntity part = ConnectivityHandler.partAt(InfraStorage.STEEL_SILO_BE.get(), level, placedOnPos);
        if (part == null)
            return;
        SteelSiloBlockEntity controller = part.getControllerBE();
        if (controller == null)
            return;
        int width = controller.getWidth();
        if (width == 1)
            return;

        BlockPos start = face == Direction.UP ? controller.getBlockPos().above(controller.getHeight())
            : controller.getBlockPos().below();
        if (start.getY() != pos.getY())
            return;

        int toPlace = 0;
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < width; z++) {
                BlockState state = level.getBlockState(start.offset(x, 0, z));
                if (state.getBlock() instanceof SteelSiloBlock)
                    continue;
                if (!state.canBeReplaced())
                    return;
                toPlace++;
            }
        }
        if (!player.isCreative() && stack.getCount() < toPlace)
            return;

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < width; z++) {
                BlockPos offsetPos = start.offset(x, 0, z);
                if (level.getBlockState(offsetPos).getBlock() instanceof SteelSiloBlock)
                    continue;
                super.place(BlockPlaceContext.at(ctx, offsetPos, face));
            }
        }
    }
}
