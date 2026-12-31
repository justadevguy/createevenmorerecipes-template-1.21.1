package com.more_recipes.even_more_recipes.fan_extension;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.extension.ExtensionBlock;
import com.more_recipes.even_more_recipes.extension.ExtensionBlockEntity;
import com.more_recipes.even_more_recipes.extension.ExtensionKind;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Encased Fan Extension: the {@link ExtensionKind#FAN} extension. FACING points at the fan it boosts, the shaft input is on
 * the opposite face, so rotation goes in the back and the front sits flat against the side of an Encased Fan. Its boost is
 * read by {@link FanBoost}; the Thermal Fan Extension is this class with the Thermal tier flag.
 */
public class FanExtensionBlock extends ExtensionBlock {

    public FanExtensionBlock(Properties properties) {
        this(properties, false, () -> CreateEvenMoreRecipes.FAN_EXTENSION_BE.get());
    }

    protected FanExtensionBlock(Properties properties, boolean thermal,
                                Supplier<? extends BlockEntityType<? extends ExtensionBlockEntity>> type) {
        super(properties, ExtensionKind.FAN, thermal, type);
    }
}
