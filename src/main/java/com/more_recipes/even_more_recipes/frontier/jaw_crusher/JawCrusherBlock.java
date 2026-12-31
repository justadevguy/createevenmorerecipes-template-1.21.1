package com.more_recipes.even_more_recipes.frontier.jaw_crusher;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Jaw Crusher, Calloy Jaw Crusher, and Compressed Jaw Crusher (see {@link JawCrusherBlockEntity}). */
public class JawCrusherBlock extends WorkshopMachineBlock<JawCrusherBlockEntity> {

    private final FrontierTier tier;

    public JawCrusherBlock(Properties properties, FrontierTier tier) {
        super(properties, tier.isCompressed());
        this.tier = tier;
    }

    @Override
    public Class<JawCrusherBlockEntity> getBlockEntityClass() {
        return JawCrusherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends JawCrusherBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, switch (tier) {
            case BASE -> JawCrushers.CRUSHER.type().get();
            case CALLOY -> JawCrushers.CALLOY_CRUSHER.type().get();
            case COMPRESSED -> JawCrushers.COMPRESSED_CRUSHER.type().get();
        });
    }
}
