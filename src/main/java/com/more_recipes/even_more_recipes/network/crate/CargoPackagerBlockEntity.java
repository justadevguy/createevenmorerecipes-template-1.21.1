package com.more_recipes.even_more_recipes.network.crate;

import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Packs up to {@link CargoCrates#SLOTS} stacks into a Cargo Crate instead of 9 into a package
 * ({@code PackagerBlockEntityCrateMixin} tests for this class). Unpacks packages and crates alike.
 */
public class CargoPackagerBlockEntity extends CompressedPackagerBlockEntity {

    public CargoPackagerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCargoCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<CargoPackagerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inventory);
    }
}
