package com.more_recipes.even_more_recipes.ironworks.mechanics;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Cast Iron Welder (durability 64): repairs fatigued or cracked Cast Iron machines on right-click.
 */
public class CastIronWelderItem extends Item {

    public static final BooleanProperty CRACKED = BooleanProperty.create("cracked");

    public CastIronWelderItem(Properties properties) {
        super(properties.durability(64));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (state.hasProperty(CRACKED) && state.getValue(CRACKED)) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(CRACKED, false), 3);
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7f, 1.3f);
                if (context.getPlayer() != null) {
                    context.getItemInHand().hurtAndBreak(1, context.getPlayer(), EquipmentSlot.MAINHAND);
                    context.getPlayer().displayClientMessage(
                        Component.translatable("item.createevenmorerecipes.cast_iron_welder.repaired"), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof FatigueableMachine machine && machine.isFatigued()) {
            if (!level.isClientSide) {
                machine.repairFatigue();
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7f, 1.3f);
                if (context.getPlayer() != null) {
                    context.getItemInHand().hurtAndBreak(1, context.getPlayer(), EquipmentSlot.MAINHAND);
                    context.getPlayer().displayClientMessage(
                        Component.translatable("item.createevenmorerecipes.cast_iron_welder.repaired"), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    /** Optional interface for Cast Iron block entities that track thermal/mechanical fatigue. */
    public interface FatigueableMachine {
        boolean isFatigued();
        void repairFatigue();
    }
}
