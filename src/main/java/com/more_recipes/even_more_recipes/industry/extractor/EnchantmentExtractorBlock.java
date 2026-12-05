package com.more_recipes.even_more_recipes.industry.extractor;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Enchantment Extractor (see {@link EnchantmentExtractorBlockEntity}). */
public class EnchantmentExtractorBlock extends WorkshopMachineBlock<EnchantmentExtractorBlockEntity> {

    public EnchantmentExtractorBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<EnchantmentExtractorBlockEntity> getBlockEntityClass() {
        return EnchantmentExtractorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends EnchantmentExtractorBlockEntity> getBlockEntityType() {
        return Extractors.EXTRACTOR.type().get();
    }
}
