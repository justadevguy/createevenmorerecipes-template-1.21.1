package com.more_recipes.even_more_recipes.ruins;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.mobkit.MobPowers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.ItemAbilities;

/**
 * A crystal of the Thaw Puzzle: heat the crystals near each other in the order they hold, and the seals around melt. A wrong one
 * freezes them all again and chills whoever tried. The order is in the state, so it survives the room being turned.
 */
public class ThawCrystalBlock extends Block {
    public static final MapCodec<ThawCrystalBlock> CODEC = simpleCodec(ThawCrystalBlock::new);
    public static final IntegerProperty ORDER = IntegerProperty.create("order", 1, 4);
    public static final BooleanProperty THAWED = BooleanProperty.create("thawed");
    private static final int REACH = 14, UP = 3, MELT = 12;

    public ThawCrystalBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ORDER, 1).setValue(THAWED, false));
    }

    @Override
    protected MapCodec<ThawCrystalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ORDER, THAWED);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.thaw_crystal.cold"), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(THAWED) || !(stack.canPerformAction(ItemAbilities.FIRESTARTER_LIGHT) || stack.is(Items.FIRE_CHARGE)))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        if (stack.is(Items.FIRE_CHARGE))
            stack.consume(1, player);
        else
            stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        heat((ServerLevel) level, pos, player);
        return ItemInteractionResult.CONSUME;
    }

    /** Heats the crystal at pos: thawed if it is the next one, otherwise every crystal freezes again. */
    public static void heat(ServerLevel level, BlockPos pos, Player player) {
        List<BlockPos> crystals = new ArrayList<>();
        int thawed = 0;
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-REACH, -UP, -REACH), pos.offset(REACH, UP, REACH))) {
            BlockState other = level.getBlockState(at);
            if (other.getBlock() instanceof ThawCrystalBlock) {
                crystals.add(at.immutable());
                if (other.getValue(THAWED))
                    thawed++;
            }
        }
        BlockState state = level.getBlockState(pos);
        if (state.getValue(ORDER) != thawed + 1) {
            for (BlockPos at : crystals)
                level.setBlockAndUpdate(at, level.getBlockState(at).setValue(THAWED, false));
            level.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0F, 0.6F);
            MobPowers.chill(player, 5);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.thaw_crystal.wrong"), true);
            return;
        }
        level.setBlockAndUpdate(pos, state.setValue(THAWED, true));
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 2.0F, 1.0F + thawed * 0.15F);
        level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 12, 0.2, 0.3, 0.2, 0.01);
        if (thawed + 1 == crystals.size()) {
            RimeBrazierBlock.melt(level, pos, MELT);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.thaw_crystal.open"), true);
        }
    }
}
