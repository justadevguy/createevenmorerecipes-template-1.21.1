package com.more_recipes.even_more_recipes.trolley.kit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.trolley.ExitSwitchBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** A junction that sends the trolleys its rule accepts out of the marked side, and all others past it. */
public class RuleSwitchBlock extends ExitSwitchBlock<RuleSwitchBlockEntity> {

    private final CargoRule rule;
    private final Supplier<? extends BlockEntityType<? extends RuleSwitchBlockEntity>> type;

    public RuleSwitchBlock(Properties properties, CargoRule rule,
                           Supplier<? extends BlockEntityType<? extends RuleSwitchBlockEntity>> type) {
        super(properties);
        this.rule = rule;
        this.type = type;
    }

    public CargoRule rule() {
        return rule;
    }

    @Override
    public Class<RuleSwitchBlockEntity> getBlockEntityClass() {
        return RuleSwitchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RuleSwitchBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
