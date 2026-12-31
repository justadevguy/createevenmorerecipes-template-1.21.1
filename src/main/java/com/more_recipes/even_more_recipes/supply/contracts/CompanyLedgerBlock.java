package com.more_recipes.even_more_recipes.supply.contracts;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** A wall ledger of the server's companies: every player who filled a contract, best reputation first. */
public class CompanyLedgerBlock extends ContractBoardBlock {
    public static final MapCodec<CompanyLedgerBlock> COMPANY_CODEC = simpleCodec(CompanyLedgerBlock::new);

    public CompanyLedgerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return COMPANY_CODEC;
    }

    @Override
    public BlockEntityType<? extends ContractBoardBlockEntity> getBlockEntityType() {
        return Contracts.COMPANY.type();
    }
}
