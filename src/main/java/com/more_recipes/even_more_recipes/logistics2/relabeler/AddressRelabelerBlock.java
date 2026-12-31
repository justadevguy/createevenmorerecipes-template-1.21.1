package com.more_recipes.even_more_recipes.logistics2.relabeler;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.more_recipes.even_more_recipes.logistics2.inline.InlineBlock;
import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Address Relabeler: packages pass through and leave with a new address (see {@link AddressRelabelerBlockEntity}). */
public class AddressRelabelerBlock extends InlineBlock<AddressRelabelerBlockEntity> {

    public static final MapCodec<AddressRelabelerBlock> CODEC = simpleCodec(AddressRelabelerBlock::new);

    public AddressRelabelerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public Class<AddressRelabelerBlockEntity> getBlockEntityClass() {
        return AddressRelabelerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AddressRelabelerBlockEntity> getBlockEntityType() {
        return Logistics2.ADDRESS_RELABELER_BE.get();
    }
}
