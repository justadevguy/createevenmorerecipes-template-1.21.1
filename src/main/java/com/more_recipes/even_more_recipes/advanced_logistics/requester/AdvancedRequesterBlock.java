package com.more_recipes.even_more_recipes.advanced_logistics.requester;

import java.util.List;

import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.content.logistics.redstoneRequester.AutoRequestData;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlock;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Create's requester with our block entity type; placing it copies the item's encoded orders into its slots. */
public class AdvancedRequesterBlock extends RedstoneRequesterBlock {

    public AdvancedRequesterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends RedstoneRequesterBlockEntity> getBlockEntityType() {
        return AdvancedLogistics.ADVANCED_REDSTONE_REQUESTER_BE.get();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        List<AutoRequestData> orders = stack.get(AdvancedLogistics.REQUEST_ORDERS.get());
        if (orders == null || orders.isEmpty() || !(level.getBlockEntity(pos) instanceof AdvancedRequesterBlockEntity be))
            return;

        boolean allValid = true;
        for (int i = 0; i < orders.size() && i < AdvancedRequester.ORDERS; i++) {
            AutoRequestData data = orders.get(i);
            be.setOrder(i, data.encodedRequest(), data.encodedTargetAddress());
            // Create's rule: the ticker that encoded it within 128 blocks, in the same dimension.
            // Measured globally, so a requester or ticker on a Sable sub-level counts where it actually is.
            allValid &= SableCompat.distanceSqr(level, Vec3.atLowerCornerOf(data.targetOffset()), Vec3.atLowerCornerOf(pos)) < 128 * 128
                && data.targetDim().equals(level.dimension().location().toString());
        }
        if (placer instanceof Player player)
            CreateLang.translate(allValid ? "redstone_requester.keeper_connected" : "redstone_requester.keeper_too_far_away")
                .style(allValid ? ChatFormatting.WHITE : ChatFormatting.RED)
                .sendStatus(player);
    }
}
