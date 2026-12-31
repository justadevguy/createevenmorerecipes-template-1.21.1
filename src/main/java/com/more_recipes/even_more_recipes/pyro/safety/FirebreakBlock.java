package com.more_recipes.even_more_recipes.pyro.safety;

import java.util.List;

import com.mojang.serialization.MapCodec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Firebreak: a fire-retardant brick. While it is loaded, fire cannot live, spread or burn anything within {@link Firebreaks#RADIUS}
 * blocks (a cube): a fire block there goes out on its next tick, fire never spreads into the cube and no block in it burns away
 * ({@code FireBlockFirebreakMixin}). Campfires, our open fires and furnaces are not fire blocks and keep burning.
 */
public class FirebreakBlock extends BaseEntityBlock {

    public static final MapCodec<FirebreakBlock> CODEC = simpleCodec(FirebreakBlock::new);

    public FirebreakBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FirebreakBlockEntity(PyroSafety.FIREBREAK_BE.get(), pos, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("createevenmorerecipes.pyro.firebreak_radius", Firebreaks.RADIUS).withStyle(ChatFormatting.GRAY));
    }
}
