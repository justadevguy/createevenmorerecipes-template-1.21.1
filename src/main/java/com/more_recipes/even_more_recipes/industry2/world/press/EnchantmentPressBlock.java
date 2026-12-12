package com.more_recipes.even_more_recipes.industry2.world.press;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Enchantment Press (see {@link EnchantmentPressBlockEntity}). */
public class EnchantmentPressBlock extends WorkshopMachineBlock<EnchantmentPressBlockEntity> {

    public EnchantmentPressBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<EnchantmentPressBlockEntity> getBlockEntityClass() {
        return EnchantmentPressBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends EnchantmentPressBlockEntity> getBlockEntityType() {
        return EnchantmentPresses.PRESS.type().get();
    }
}
