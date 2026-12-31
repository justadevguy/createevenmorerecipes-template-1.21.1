package com.more_recipes.even_more_recipes.workshop.screening;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;

public class DeckSifterBlock extends SifterBlock {

    public DeckSifterBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public BlockEntityType<? extends SifterBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? Screening.COMPRESSED_DECK_SIFTER.type().get()
            : Screening.DECK_SIFTER.type().get());
    }
}
