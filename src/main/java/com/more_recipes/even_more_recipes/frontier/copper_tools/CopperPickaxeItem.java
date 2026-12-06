package com.more_recipes.even_more_recipes.frontier.copper_tools;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** The Copper Pickaxe: a vanilla {@link PickaxeItem} of the Copper tier that oxidises (see {@link CopperTool}). */
public class CopperPickaxeItem extends PickaxeItem implements CopperTool {

    public CopperPickaxeItem(Item.Properties properties) {
        super(CopperTools.TIER, properties.attributes(PickaxeItem.createAttributes(CopperTools.TIER, 1.0F, -2.8F)));
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return super.getDestroySpeed(stack, state) * CopperTool.speedFactor(stack);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        boolean result = super.mineBlock(stack, level, state, pos, miner);
        CopperTool.afterMine(stack, level, state, pos, miner);
        return result;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        CopperTool.rollOxidation(stack, attacker);
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        CopperTool.appendTooltip(stack, tooltip);
    }
}
