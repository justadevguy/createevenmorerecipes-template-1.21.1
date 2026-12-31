package com.more_recipes.even_more_recipes.util;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The shared body of {@code getControllerBE()} for Create-style connected block entities that keep their own type. */
public final class ControllerLookup {

    /** {@code self} when it is the controller, else the block entity at {@code controller} if it is a {@code type}. */
    @Nullable
    public static <T extends BlockEntity> T of(T self, boolean isController, @Nullable BlockPos controller, Class<T> type) {
        if (isController)
            return self;
        if (self.getLevel() == null || controller == null)
            return null;
        BlockEntity be = self.getLevel().getBlockEntity(controller);
        return type.isInstance(be) ? type.cast(be) : null;
    }

    private ControllerLookup() {
    }
}
