package com.more_recipes.even_more_recipes.workshop.grinding;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerHeads;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammerBlockEntity;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammerBlock;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Grinding Wheel: right-click a Trip Hammer (any face, sneaking or not) to fit it; the item is used up and the
 * hammer grinds instead of forging. A wrench click on the hammer gives it back.
 */
public class GrindingWheelItem extends Item {

    public GrindingWheelItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        net.minecraft.core.BlockPos pos = context.getClickedPos();
        net.minecraft.world.level.block.state.BlockState clicked = level.getBlockState(pos);
        // A Parallel Trip Hammer's side lane fits the wheel onto its master (it grinds on every lane).
        if (clicked.getBlock() instanceof com.more_recipes.even_more_recipes.parallel.ParallelPartBlock)
            pos = com.more_recipes.even_more_recipes.parallel.ParallelPartBlock.masterPos(clicked, pos);
        if (!(level.getBlockState(pos).getBlock() instanceof TripHammerBlock))
            return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof TripHammerBlockEntity hammer))
            return InteractionResult.PASS;
        Player player = context.getPlayer();
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (hammer.head() != HammerHeads.HAMMER) {
            if (player != null)
                player.displayClientMessage(Component.translatable("createevenmorerecipes.grinding.already_fitted"), true);
            return InteractionResult.SUCCESS;
        }
        hammer.setHead(GrindingWheels.HEAD);
        if (player == null || !player.isCreative())
            stack.shrink(1);
        level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, .8f, 1.2f);
        if (level instanceof ServerLevel server)
            FanAdvancements.awardNear(server, Vec3.atCenterOf(pos), "workshop/grinding_wheel");
        return InteractionResult.SUCCESS;
    }
}
