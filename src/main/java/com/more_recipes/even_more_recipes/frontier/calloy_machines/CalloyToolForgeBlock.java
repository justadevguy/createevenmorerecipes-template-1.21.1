package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.frontier.calloy.CalloyMaterials;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Calloy Tool Forge: imbues Calloy tools and armor with the Self-Mending trait (using a Calloy Mechanism in offhand)
 * or repairs them by 50% durability (using a Calloy Ingot in offhand).
 */
public class CalloyToolForgeBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<CalloyToolForgeBlock> CODEC = simpleCodec(CalloyToolForgeBlock::new);
    public static final String SELF_MENDING_TAG = "CalloySelfMending";

    public CalloyToolForgeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public static boolean hasSelfMending(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBoolean(SELF_MENDING_TAG);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (hand != InteractionHand.MAIN_HAND || stack.isEmpty() || !stack.isDamageableItem())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;

        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(CalloyMaterials.CALLOY_MECHANISM.get()) && !hasSelfMending(stack)) {
            CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            tag.putBoolean(SELF_MENDING_TAG, true);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            if (!player.getAbilities().instabuild)
                offhand.shrink(1);
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8f, 1.2f);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.calloy_tool_forge.imbued")
                .withStyle(ChatFormatting.GREEN), true);
            return ItemInteractionResult.SUCCESS;
        }

        if (offhand.is(CalloyMaterials.CALLOY_INGOT.get()) && stack.isDamaged()) {
            int repair = Math.max(1, stack.getMaxDamage() / 2);
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - repair));
            if (!player.getAbilities().instabuild)
                offhand.shrink(1);
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7f, 1.0f);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.calloy_tool_forge.repaired")
                .withStyle(ChatFormatting.AQUA), true);
            return ItemInteractionResult.SUCCESS;
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
