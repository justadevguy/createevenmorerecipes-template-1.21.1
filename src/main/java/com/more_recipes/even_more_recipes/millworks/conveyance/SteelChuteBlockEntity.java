package com.more_recipes.even_more_recipes.millworks.conveyance;

import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.logistics.chute.ChuteItemHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Steel Chute's block entity: Create's chute with {@link #SPEED_MULTIPLIER} times the item speed (fans and gravity)
 * and up to {@link #EXTRACTION_AMOUNT} items per extraction from an inventory. Everything else is Create's.
 */
public class SteelChuteBlockEntity extends ChuteBlockEntity {

    /** Item speed relative to Create's chute (quoted in the lang text). */
    public static final float SPEED_MULTIPLIER = 4f;
    /** Items taken per extraction (Create's chute: 16). */
    public static final int EXTRACTION_AMOUNT = 64;

    private final ChuteItemHandler handler = new ChuteItemHandler(this);

    public SteelChuteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ChuteItemHandler handler() {
        return handler;
    }

    @Override
    public float getItemMotion() {
        return super.getItemMotion() * SPEED_MULTIPLIER;
    }

    @Override
    protected int getExtractionAmount() {
        return EXTRACTION_AMOUNT;
    }
}
